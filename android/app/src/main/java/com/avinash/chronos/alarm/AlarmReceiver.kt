package com.avinash.chronos.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.content.ContextCompat
import com.avinash.chronos.alarm.TimerCountdownNotifications
import com.avinash.chronos.data.CoreLogic
import com.avinash.chronos.data.LocalStore

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val id = intent?.getLongExtra(AlarmScheduler.EXTRA_ID, -1L) ?: -1L
        if (id < 0L) return
        val alarm = LocalStore.alarm(context, id)
        // Timer completions and snoozes also use exact AlarmManager delivery.
        // They do not have an Alarm row, but must still notify/ring.
        if (alarm == null) {
            val timer = LocalStore.timer(context, id)
            if (timer != null) {
                val nextTimer = CoreLogic.completeTimer(timer, System.currentTimeMillis())
                val shouldRepeat = nextTimer.running
                LocalStore.saveTimer(context, nextTimer)
                TimerCountdownNotifications.sync(context, LocalStore.timers(context))
                if (shouldRepeat) {
                    AlarmScheduler.scheduleAt(context, id, nextTimer.endAtMs, nextTimer.label)
                }
            }
            val service = Intent(context, AlarmRingService::class.java).apply {
                putExtra(AlarmScheduler.EXTRA_ID, id)
                val ringLabel = when {
                    timer?.focusMode == true && timer.focusPhase == "work" -> "Work complete · take a 5-minute break"
                    timer?.focusMode == true && timer.focusPhase == "break" -> "Break complete · start working"
                    else -> timer?.label ?: intent?.getStringExtra(AlarmScheduler.EXTRA_LABEL) ?: "FITCLOCK timer"
                }
                putExtra(AlarmScheduler.EXTRA_LABEL, ringLabel)
                putExtra("snooze", 5)
                if (timer != null) {
                    putExtra("timer_tone", timer.tone)
                    putExtra("timer_custom_audio", timer.customAudioUri)
                    putExtra("timer_vibration", when (timer.vibrationMode) {
                        "on" -> true
                        "off" -> false
                        else -> LocalStore.getBoolean(context, "defaultTimerVibration", true)
                    })
                    putExtra("timer_volume", timer.volume.coerceIn(10, 100))
                    putExtra("timer_sound_duration", if (timer.soundDurationSeconds < 0)
                        LocalStore.getInt(context, "defaultTimerDuration", 30) else timer.soundDurationSeconds)
                }
            }
            try { ContextCompat.startForegroundService(context, service) } catch (_: Exception) { }
            return
        }
        if (!alarm.enabled) return
        val now = System.currentTimeMillis()
        val logicalAt = intent?.getLongExtra(AlarmScheduler.EXTRA_LOGICAL_TRIGGER_AT, now)
            ?.takeIf { it > 0L } ?: now

        if (alarm.smartWakeMinutes > 0 && !CoreLogic.shouldSmartWakeFire(
                nowMs = now,
                scheduledAtMs = logicalAt,
                lastMotionAtMs = LocalStore.getLong(context, "lastStepAtMs", 0L),
                windowMinutes = alarm.smartWakeMinutes
            )
        ) {
            val nextCheck = minOf(now + 30_000L, logicalAt)
            AlarmScheduler.scheduleAt(context, id, nextCheck, alarm.label, logicalAt)
            return
        }

        if (alarm.skipNext) {
            val updated = alarm.copy(skipNext = false)
            LocalStore.recordAlarmHistory(context, alarm, "Skipped")
            if (alarm.repeat == "once" || alarm.repeat == "date") {
                LocalStore.saveAlarm(context, alarm.copy(enabled = false, skipNext = false))
            } else {
                LocalStore.saveAlarm(context, updated)
                AlarmScheduler.scheduleNextOccurrence(context, updated, logicalAt)
            }
            return
        }

        if (alarm.repeat == "once" || alarm.repeat == "date") {
            LocalStore.saveAlarm(context, alarm.copy(enabled = false))
        } else {
            AlarmScheduler.scheduleNextOccurrence(context, alarm, logicalAt)
        }

        val service = Intent(context, AlarmRingService::class.java).apply {
            putExtra(AlarmScheduler.EXTRA_ID, id)
            putExtra(AlarmScheduler.EXTRA_LABEL, alarm.label)
            putExtra("snooze", alarm.snoozeMinutes)
            putExtra("alarm_tone", alarm.tone)
            putExtra("alarm_custom_audio", alarm.customAudioUri)
            putExtra("alarm_volume", alarm.toneVolume)
            putExtra("alarm_fade", alarm.fadeInSeconds)
            putExtra("alarm_vibration", alarm.vibration)
            putExtra("alarm_vibration_pattern", alarm.vibrationPattern)
            putExtra("alarm_auto_stop", alarm.autoStopMinutes)
            putExtra("alarm_challenge", alarm.challenge)
            putExtra("emergency_message", LocalStore.getString(context, "emergencyMessage", ""))
            putExtra("emergency_contact", LocalStore.getString(context, "emergencyContact", ""))
        }
        try {
            if (Build.VERSION.SDK_INT >= 26) ContextCompat.startForegroundService(context, service)
            else context.startService(service)
        } catch (_: Exception) { }
    }
}
