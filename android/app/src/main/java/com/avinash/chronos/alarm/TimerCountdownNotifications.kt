package com.avinash.chronos.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.avinash.chronos.MainActivity
import com.avinash.chronos.data.LocalStore
import com.avinash.chronos.data.TimerItem
import com.avinash.chronos.localization.localizeChronosText

/** Posts one low-interruption countdown notification per active or paused timer. */
object TimerCountdownNotifications {
    const val CHANNEL_ID = "chronos_timer_countdowns"
    const val EXTRA_TIMER_ID = "timer_countdown_id"
    const val EXTRA_ACTION = "timer_countdown_action"
    const val ACTION_PAUSE = "pause"
    const val ACTION_RESUME = "resume"
    const val ACTION_RESET = "reset"
    const val ACTION_EXTEND = "extend"

    fun sync(context: Context, timers: List<TimerItem>) {
        createChannel(context)
        timers.forEach { timer ->
            val remaining = if (timer.running) {
                (timer.endAtMs - System.currentTimeMillis()).coerceAtLeast(0L)
            } else timer.remainingMs.coerceAtLeast(0L)
            if (remaining <= 0L) {
                cancel(context, timer.id)
                return@forEach
            }
            val running = timer.running
            val title = localizeChronosText(context, if (running) "Timer running" else "Timer paused")
            val body = buildString {
                append(timer.label)
                append(" · ")
                append(formatCountdown(remaining))
                append(if (running) " remaining" else " left")
            }
            val openIntent = Intent(context, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                putExtra("widget_tab", "Clock")
                putExtra("widget_page", "Timer")
                data = Uri.parse("fitclock://timer/countdown/open/${timer.id}")
            }
            val openPending = PendingIntent.getActivity(
                context, requestCode(timer.id, "open"), openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val builder = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setContentIntent(openPending)
                .setCategory(NotificationCompat.CATEGORY_PROGRESS)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setOnlyAlertOnce(true)
                .setOngoing(running)
                .setAutoCancel(!running)
            if (running && Build.VERSION.SDK_INT >= 24) {
                builder.setWhen(timer.endAtMs)
                    .setShowWhen(true)
                    .setUsesChronometer(true)
                    .setChronometerCountDown(true)
            } else {
                builder.setShowWhen(false)
            }
            val action = if (running) ACTION_PAUSE else ACTION_RESUME
            val actionLabel = localizeChronosText(context, if (running) "Pause" else "Resume")
            builder.addAction(
                if (running) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
                actionLabel, actionPending(context, timer.id, action)
            )
            builder.addAction(
                android.R.drawable.ic_menu_revert,
                localizeChronosText(context, "Reset"),
                actionPending(context, timer.id, ACTION_RESET)
            )
            builder.addAction(
                android.R.drawable.ic_input_add,
                localizeChronosText(context, "+1 min"),
                actionPending(context, timer.id, ACTION_EXTEND)
            )
            try {
                NotificationManagerCompat.from(context).notify(notificationId(timer.id), builder.build())
            } catch (_: SecurityException) {
                // The timer continues using AlarmManager even when notifications are denied.
            }
        }
    }

    fun cancel(context: Context, timerId: Long) {
        NotificationManagerCompat.from(context).cancel(notificationId(timerId))
    }

    private fun actionPending(context: Context, timerId: Long, action: String): PendingIntent {
        val intent = Intent(context, TimerCountdownActionReceiver::class.java).apply {
            this.action = "com.avinash.chronos.TIMER_COUNTDOWN_ACTION"
            data = Uri.parse("fitclock://timer/countdown/$action/$timerId")
            putExtra(EXTRA_TIMER_ID, timerId)
            putExtra(EXTRA_ACTION, action)
        }
        return PendingIntent.getBroadcast(
            context, requestCode(timerId, action), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun notificationId(id: Long): Int = (id xor (id ushr 32) xor 0x54494D45L).toInt()
    private fun requestCode(id: Long, action: String): Int =
        (id xor (id ushr 32) xor action.hashCode().toLong() xor 0x54494D45L).toInt()

    private fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= 26) {
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    localizeChronosText(context, "Timer countdowns"),
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = localizeChronosText(context, "Ongoing countdown timers and their controls")
                    setShowBadge(false)
                }
            )
        }
    }

    private fun formatCountdown(ms: Long): String {
        val totalSeconds = (ms.coerceAtLeast(0L) + 999L) / 1000L
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return if (hours > 0L) "%d:%02d:%02d".format(hours, minutes, seconds)
        else "%02d:%02d".format(minutes, seconds)
    }
}

/** Notification actions are explicit, app-internal broadcasts and operate on persisted timer state. */
class TimerCountdownActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val id = intent?.getLongExtra(TimerCountdownNotifications.EXTRA_TIMER_ID, 0L) ?: 0L
        if (id <= 0L) return
        val action = intent?.getStringExtra(TimerCountdownNotifications.EXTRA_ACTION).orEmpty()
        val current = LocalStore.timers(context)
        val timer = current.firstOrNull { it.id == id } ?: run {
            TimerCountdownNotifications.cancel(context, id)
            return
        }
        val now = System.currentTimeMillis()
        val updated = when (action) {
            TimerCountdownNotifications.ACTION_PAUSE -> {
                if (!timer.running) return
                val remaining = (timer.endAtMs - now).coerceAtLeast(0L)
                if (remaining <= 0L) return
                AlarmScheduler.cancel(context, id)
                timer.copy(running = false, endAtMs = 0L, remainingMs = remaining)
            }
            TimerCountdownNotifications.ACTION_RESUME -> {
                if (timer.running || timer.remainingMs <= 0L) return
                timer.copy(running = true, endAtMs = now + timer.remainingMs)
            }
            TimerCountdownNotifications.ACTION_RESET -> {
                AlarmScheduler.cancel(context, id)
                timer.copy(running = false, endAtMs = 0L, remainingMs = timer.durationMs)
            }
            TimerCountdownNotifications.ACTION_EXTEND -> {
                if (timer.running) {
                    val remaining = (timer.endAtMs - now).coerceAtLeast(0L) + 60_000L
                    timer.copy(endAtMs = now + remaining, remainingMs = remaining)
                } else {
                    timer.copy(remainingMs = timer.remainingMs + 60_000L)
                }
            }
            else -> return
        }
        val next = current.map { if (it.id == id) updated else it }
        LocalStore.saveTimers(context, next)
        if (updated.running) {
            AlarmScheduler.scheduleAt(context, id, updated.endAtMs, updated.label)
        }
        TimerCountdownNotifications.sync(context, next)
    }
}
