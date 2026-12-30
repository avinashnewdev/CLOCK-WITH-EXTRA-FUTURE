package com.avinash.chronos.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.content.ContextCompat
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
                val shouldRepeat = timer.repeatRemaining != 0
                val nextRepeatCount = when {
                    timer.repeatRemaining == -1 -> -1
                    timer.repeatRemaining > 0 -> timer.repeatRemaining - 1
                    else -> 0
                }
                val nextTimer = if (shouldRepeat) {
                    timer.copy(
                        running = true,
                        endAtMs = System.currentTimeMillis() + timer.durationMs,
                        remainingMs = timer.durationMs,
                        repeatRemaining = nextRepeatCount
                    )
                } else {
                    timer.copy(running = false, endAtMs = 0L, remainingMs = 0L)
                }
                LocalStore.saveTimer(context, nextTimer)
                if (shouldRepeat) {
                    AlarmScheduler.scheduleAt(context, id, nextTimer.endAtMs, nextTimer.label)
                }
            }
            val service = Intent(context, AlarmRingService::class.java).apply {
                putExtra(AlarmScheduler.EXTRA_ID, id)
                putExtra(AlarmScheduler.EXTRA_LABEL, timer?.label ?: intent?.getStringExtra(AlarmScheduler.EXTRA_LABEL) ?: "Chronos timer")
                putExtra("snooze", 5)
                if (timer != null) {
                    putExtra("timer_tone", timer.tone)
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

        if (alarm.skipNext) {
            val updated = alarm.copy(skipNext = false)
            LocalStore.saveAlarm(context, updated)
            AlarmScheduler.schedule(context, updated)
            return
        }

        if (alarm.repeat == "once" || alarm.repeat == "date") {
            LocalStore.saveAlarm(context, alarm.copy(enabled = false))
        } else {
            AlarmScheduler.schedule(context, alarm)
        }

        val service = Intent(context, AlarmRingService::class.java).apply {
            putExtra(AlarmScheduler.EXTRA_ID, id)
            putExtra(AlarmScheduler.EXTRA_LABEL, alarm.label)
            putExtra("snooze", alarm.snoozeMinutes)
        }
        try {
            if (Build.VERSION.SDK_INT >= 26) ContextCompat.startForegroundService(context, service)
            else context.startService(service)
        } catch (_: Exception) { }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        LocalStore.alarms(context).filter { it.enabled }.forEach { AlarmScheduler.schedule(context, it) }
        LocalStore.timers(context).filter { it.running && it.endAtMs > System.currentTimeMillis() }.forEach {
            AlarmScheduler.scheduleAt(context, it.id, it.endAtMs, it.label)
        }
    }
}
