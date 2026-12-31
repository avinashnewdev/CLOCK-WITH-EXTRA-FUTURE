package com.avinash.chronos.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.avinash.chronos.MainActivity
import com.avinash.chronos.data.AlarmItem
import java.util.Calendar

object AlarmScheduler {
    fun canSchedule(context: Context): Boolean = Build.VERSION.SDK_INT < 31 ||
        (context.getSystemService(AlarmManager::class.java)?.canScheduleExactAlarms() == true)

    fun requestPermission(context: Context) {
        if (Build.VERSION.SDK_INT >= 31 && !canSchedule(context)) {
            val intent = Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = android.net.Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun nextTriggerMillis(alarm: AlarmItem, now: Long = System.currentTimeMillis()): Long? {
        val target = Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, alarm.hour)
            set(Calendar.MINUTE, alarm.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        when (alarm.repeat) {
            "date" -> {
                if (alarm.date.isNotBlank()) {
                    val parts = alarm.date.split("-").mapNotNull { it.toIntOrNull() }
                    if (parts.size == 3) target.set(parts[0], parts[1] - 1, parts[2])
                }
                return target.timeInMillis.takeIf { it > now }
            }
            "daily" -> {
                if (target.timeInMillis <= now) target.add(Calendar.DAY_OF_YEAR, 1)
                return target.timeInMillis
            }
            "weekdays" -> {
                val weekdays = setOf(Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY,
                    Calendar.THURSDAY, Calendar.FRIDAY)
                for (offset in 0..7) {
                    val candidate = target.clone() as Calendar
                    candidate.add(Calendar.DAY_OF_YEAR, offset)
                    if (candidate.get(Calendar.DAY_OF_WEEK) in weekdays && candidate.timeInMillis > now)
                        return candidate.timeInMillis
                }
            }
            "custom" -> {
                for (offset in 0..7) {
                    val candidate = target.clone() as Calendar
                    candidate.add(Calendar.DAY_OF_YEAR, offset)
                    val bit = 1 shl candidate.get(Calendar.DAY_OF_WEEK)
                    if ((alarm.daysMask and bit) != 0 && candidate.timeInMillis > now)
                        return candidate.timeInMillis
                }
            }
            else -> {
                if (target.timeInMillis <= now) target.add(Calendar.DAY_OF_YEAR, 1)
                return target.timeInMillis
            }
        }
        return null
    }

    /** Creates a one-shot alarm copy so snooze reuses the original alarm's sound and challenge settings. */
    fun snooze(context: Context, alarmId: Long, minutes: Int): Boolean {
        val source = com.avinash.chronos.data.LocalStore.alarm(context, alarmId) ?: return false
        com.avinash.chronos.data.LocalStore.recordAlarmHistory(context, source, "Snoozed")
        val triggerAt = System.currentTimeMillis() + minutes.coerceIn(1, 60) * 60_000L
        val target = Calendar.getInstance().apply { timeInMillis = triggerAt }
        val snoozeId = alarmId xor 0x40000000L
        val snoozed = source.copy(
            id = snoozeId,
            hour = target.get(Calendar.HOUR_OF_DAY),
            minute = target.get(Calendar.MINUTE),
            label = "Snoozed: ${source.label}",
            repeat = "once",
            daysMask = 0,
            date = "",
            enabled = true,
            skipNext = false
        )
        com.avinash.chronos.data.LocalStore.saveAlarm(context, snoozed)
        return scheduleAt(context, snoozeId, triggerAt, snoozed.label)
    }

    fun schedule(context: Context, alarm: AlarmItem): Boolean {
        if (!alarm.enabled) return false
        val now = System.currentTimeMillis()
        val targetAt = nextTriggerMillis(alarm, now) ?: return false
        val wakeWindowMs = alarm.smartWakeMinutes.coerceIn(0, 45) * 60_000L
        val firstCheckAt = if (wakeWindowMs > 0L && targetAt - wakeWindowMs > now)
            targetAt - wakeWindowMs else targetAt
        return scheduleAt(context, alarm.id, firstCheckAt, alarm.label, targetAt)
    }

    /** Schedule the next recurrence after the logical occurrence that just fired or was skipped. */
    fun scheduleNextOccurrence(context: Context, alarm: AlarmItem, occurrenceAtMillis: Long): Boolean {
        if (!alarm.enabled || alarm.repeat == "once" || alarm.repeat == "date") return false
        val nextAt = nextTriggerMillis(alarm, occurrenceAtMillis + 1_000L) ?: return false
        return scheduleAt(context, alarm.id, nextAt, alarm.label, nextAt)
    }

    fun scheduleAt(
        context: Context,
        id: Long,
        atMillis: Long,
        label: String,
        logicalTriggerAtMillis: Long = atMillis
    ): Boolean {
        val manager = context.getSystemService(AlarmManager::class.java) ?: return false
        val exactAllowed = canSchedule(context)
        val fireIntent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_FIRE
            putExtra(EXTRA_ID, id)
            putExtra(EXTRA_LABEL, label)
            putExtra(EXTRA_LOGICAL_TRIGGER_AT, logicalTriggerAtMillis)
        }
        val firePending = PendingIntent.getBroadcast(context, requestCode(id), fireIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val showPending = PendingIntent.getActivity(context, 0,
            Intent(context, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        return try {
            if (exactAllowed) {
                manager.setAlarmClock(AlarmManager.AlarmClockInfo(atMillis, showPending), firePending)
            } else {
                // Preserve wake-up delivery when the user declines exact-alarm access.
                // Android may defer this fallback, so it is not suitable for precision timing.
                manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, firePending)
            }
            true
        } catch (_: SecurityException) {
            runCatching {
                manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, firePending)
                true
            }.getOrDefault(false)
        }
    }

    fun cancel(context: Context, id: Long) {
        val intent = Intent(context, AlarmReceiver::class.java).apply { action = ACTION_FIRE }
        val pi = PendingIntent.getBroadcast(context, requestCode(id), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        context.getSystemService(AlarmManager::class.java)?.cancel(pi)
        pi.cancel()
    }

    private fun requestCode(id: Long) = (id xor (id ushr 32)).toInt()
    const val ACTION_FIRE = "com.avinash.chronos.ALARM_FIRE"
    const val EXTRA_ID = "alarm_id"
    const val EXTRA_LABEL = "alarm_label"
    const val EXTRA_LOGICAL_TRIGGER_AT = "alarm_logical_trigger_at"
}
