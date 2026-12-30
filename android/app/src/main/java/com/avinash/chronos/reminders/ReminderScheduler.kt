package com.avinash.chronos.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import com.avinash.chronos.data.HydrationSettings
import com.avinash.chronos.data.ReminderItem
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

object ReminderScheduler {
    private const val ACTION_DAILY = "com.avinash.chronos.REMINDER_DAILY"
    private const val ACTION_HYDRATION = "com.avinash.chronos.REMINDER_HYDRATION"
    const val HYDRATION_ID = Long.MIN_VALUE + 41L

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
