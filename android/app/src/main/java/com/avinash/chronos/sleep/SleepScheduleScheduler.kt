package com.avinash.chronos.sleep

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import com.avinash.chronos.data.SleepScheduleSettings
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

object SleepScheduleScheduler {
    private const val REQUEST_CODE = 62031
    private fun pendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, BedtimeReminderReceiver::class.java).apply {
            action = ACTION_BEDTIME
            data = Uri.parse("fitclock://sleep/bedtime")
        }
        return PendingIntent.getBroadcast(
            context, REQUEST_CODE, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun schedule(context: Context, settings: SleepScheduleSettings): Boolean {
        cancel(context)
        if (settings.reminderLeadMinutes <= 0) return false
        val bed = runCatching { LocalTime.parse(settings.bedtime) }.getOrNull() ?: return false
        val zone = ZoneId.systemDefault()
        val now = System.currentTimeMillis()
        val today = LocalDate.now(zone)
        var trigger = today.atTime(bed).atZone(zone).minusMinutes(settings.reminderLeadMinutes.toLong()).toInstant().toEpochMilli()
        if (trigger <= now) {
            trigger = today.plusDays(1).atTime(bed).atZone(zone)
                .minusMinutes(settings.reminderLeadMinutes.toLong()).toInstant().toEpochMilli()
        }
        val manager = context.getSystemService(AlarmManager::class.java) ?: return false
        val pi = pendingIntent(context)
        return try {
            if (Build.VERSION.SDK_INT >= 31 && manager.canScheduleExactAlarms()) {
                manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi)
            } else {
                manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi)
            }
            true
        } catch (_: SecurityException) {
            runCatching { manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi) }.isSuccess
        }
    }

    fun rescheduleNextDay(context: Context) {
        val settings = com.avinash.chronos.data.LocalStore.sleepSchedule(context)
        schedule(context, settings)
    }

    fun cancel(context: Context) {
        val pi = pendingIntent(context)
        context.getSystemService(AlarmManager::class.java)?.cancel(pi)
        pi.cancel()
    }

    const val ACTION_BEDTIME = "com.avinash.chronos.SLEEP_BEDTIME_REMINDER"
}
