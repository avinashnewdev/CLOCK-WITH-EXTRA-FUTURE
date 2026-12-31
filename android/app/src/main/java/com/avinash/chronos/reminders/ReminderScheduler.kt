package com.avinash.chronos.reminders

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.avinash.chronos.data.CoreLogic
import com.avinash.chronos.data.LocalStore
import com.avinash.chronos.steps.StepTrackingService
import com.avinash.chronos.localization.localizeChronosText
import com.avinash.chronos.data.HydrationSettings
import com.avinash.chronos.data.ReminderItem
import java.time.LocalDate
import java.util.concurrent.TimeUnit
import java.time.LocalTime
import java.time.ZoneId

object ReminderScheduler {
    private const val ACTION_DAILY = "com.avinash.chronos.REMINDER_DAILY"
    private const val ACTION_HYDRATION = "com.avinash.chronos.REMINDER_HYDRATION"
    const val HYDRATION_ID = Long.MIN_VALUE + 41L
    const val INACTIVITY_WORK_NAME = "fitclock-inactivity-reminder"

    private fun pendingIntent(context: Context, id: Long, hydration: Boolean): PendingIntent {
        val action = if (hydration) ACTION_HYDRATION else ACTION_DAILY
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            this.action = action
            data = Uri.parse("fitclock://reminder/${if (hydration) "hydration" else "daily"}/$id")
            putExtra(EXTRA_ID, id)
            putExtra(EXTRA_HYDRATION, hydration)
        }
        return PendingIntent.getBroadcast(
            context, requestCode(id, hydration), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun scheduleDaily(context: Context, reminder: ReminderItem): Boolean {
        if (!reminder.enabled) return false
        val time = runCatching { LocalTime.parse(reminder.time) }.getOrNull() ?: return false
        val zone = ZoneId.systemDefault()
        val now = System.currentTimeMillis()
        var trigger = LocalDate.now(zone).atTime(time).atZone(zone).toInstant().toEpochMilli()
        if (trigger <= now) trigger = LocalDate.now(zone).plusDays(1).atTime(time).atZone(zone).toInstant().toEpochMilli()
        return scheduleAt(context, reminder.id, trigger, false)
    }

    fun scheduleHydration(context: Context, settings: HydrationSettings): Boolean {
        if (!settings.enabled) return false
        val interval = settings.intervalMinutes.coerceIn(30, 90)
        val trigger = settings.nextAtMs.takeIf { it > System.currentTimeMillis() }
            ?: (System.currentTimeMillis() + interval * 60_000L)
        return scheduleAt(context, HYDRATION_ID, trigger, true)
    }

    fun scheduleInactivity(context: Context) {
        val request = PeriodicWorkRequestBuilder<InactivityReminderWorker>(30, TimeUnit.MINUTES)
            .setInitialDelay(30, TimeUnit.MINUTES).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            INACTIVITY_WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, request
        )
    }

    fun cancelInactivity(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(INACTIVITY_WORK_NAME)
    }

    fun cancelDaily(context: Context, id: Long) = cancel(context, id, false)
    fun cancelHydration(context: Context) = cancel(context, HYDRATION_ID, true)

    private fun scheduleAt(context: Context, id: Long, at: Long, hydration: Boolean): Boolean {
        val manager = context.getSystemService(AlarmManager::class.java) ?: return false
        val pending = pendingIntent(context, id, hydration)
        return try {
            if (Build.VERSION.SDK_INT >= 23) {
                if (Build.VERSION.SDK_INT >= 31 && manager.canScheduleExactAlarms()) {
                    manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
                } else {
                    manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
                }
            } else {
                manager.setExact(AlarmManager.RTC_WAKEUP, at, pending)
            }
            true
        } catch (_: SecurityException) {
            runCatching { manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending) }.isSuccess
        }
    }

    private fun cancel(context: Context, id: Long, hydration: Boolean) {
        val pending = pendingIntent(context, id, hydration)
        context.getSystemService(AlarmManager::class.java)?.cancel(pending)
        pending.cancel()
    }

    private fun requestCode(id: Long, hydration: Boolean): Int {
        val marker = if (hydration) 0x45A1L else 0x12B3L
        return (id xor (id ushr 32) xor marker).toInt()
    }

    const val EXTRA_ID = "reminder_id"
    const val EXTRA_HYDRATION = "reminder_hydration"
}


/** Periodic, local-only movement reminder. The channel never bypasses Android Do Not Disturb. */
class InactivityReminderWorker(context: Context, parameters: WorkerParameters) : Worker(context, parameters) {
    override fun doWork(): Result {
        val context = applicationContext
        if (!LocalStore.getBoolean(context, "tracking", false) ||
            !LocalStore.getBoolean(context, "privacyMotion", true) ||
            !LocalStore.getBoolean(context, "inactivityReminderEnabled", false)
        ) return Result.success()
        if (Build.VERSION.SDK_INT >= 29 && ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED) return Result.success()
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return Result.success()
        val notifications = context.getSystemService(NotificationManager::class.java) ?: return Result.success()
        if (!notifications.areNotificationsEnabled()) return Result.success()
        val hasMotionSource = LocalStore.getBoolean(context, "step_counter_available", false) || LocalStore.getBoolean(context, "step_detector_available", false)
        if (!hasMotionSource) return Result.success()
        val sleep = LocalStore.sleepSchedule(context)
        val wake = runCatching { LocalTime.parse(sleep.wakeTime) }.getOrDefault(LocalTime.of(6, 30))
        val bedtime = runCatching { LocalTime.parse(sleep.bedtime) }.getOrDefault(LocalTime.of(23, 0))
        if (!CoreLogic.isWithinWakingHours(LocalTime.now(), wake, bedtime)) return Result.success()
        val now = System.currentTimeMillis()
        val serviceHeartbeat = LocalStore.getLong(context, StepTrackingService.KEY_SERVICE_HEARTBEAT, 0L)
        if (!CoreLogic.isRecentServiceHeartbeat(now, serviceHeartbeat)) return Result.success()
        val intervalMs = LocalStore.getInt(context, "inactivityReminderMinutes", 60).coerceIn(30, 180) * 60_000L
        val lastActivity = LocalStore.getLong(context, "lastStepAtMs", 0L)
        if (lastActivity <= 0L || now < lastActivity || now - lastActivity < intervalMs) return Result.success()
        val lastReminder = LocalStore.getLong(context, "lastInactivityReminderAtMs", 0L)
        if (lastReminder > 0L && now - lastReminder < intervalMs) return Result.success()
        if (Build.VERSION.SDK_INT >= 26) {
            notifications.createNotificationChannel(NotificationChannel(CHANNEL_ID, localizeChronosText(context, "Movement reminders"), NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = localizeChronosText(context, "Gentle reminders during your configured waking hours.")
                setBypassDnd(false)
            })
        }
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(localizeChronosText(context, "Time to move"))
            .setContentText(localizeChronosText(context, "You have been inactive for a while. Take a short walk or stretch."))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true).build()
        notifications.notify(NOTIFICATION_ID, notification)
        LocalStore.putLong(context, "lastInactivityReminderAtMs", now)
        return Result.success()
    }
    companion object {
        private const val CHANNEL_ID = "fitclock_inactivity"
        private const val NOTIFICATION_ID = 7302
    }
}
