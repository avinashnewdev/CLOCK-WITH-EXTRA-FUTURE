package com.avinash.chronos.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.avinash.chronos.calendar.EventScheduler
import com.avinash.chronos.alarm.TimerCountdownNotifications
import com.avinash.chronos.data.LocalStore
import com.avinash.chronos.data.CoreLogic
import com.avinash.chronos.steps.StepTrackingService
import com.avinash.chronos.reminders.ReminderScheduler
import com.avinash.chronos.reminders.HabitReminderScheduler
import com.avinash.chronos.sleep.SleepScheduleScheduler

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val now = System.currentTimeMillis()
        LocalStore.alarms(context).filter { it.enabled }.forEach { alarm ->
            AlarmScheduler.schedule(context, alarm)
        }
        LocalStore.timers(context).filter { it.running && it.endAtMs > 0L }.forEach { timer ->
            AlarmScheduler.scheduleAt(context, timer.id, maxOf(timer.endAtMs, now + 1_000L), timer.label)
        }
        TimerCountdownNotifications.sync(context, LocalStore.timers(context))
        LocalStore.events(context).forEach { event ->
            EventScheduler.schedule(context, event)
        }
        LocalStore.habits(context).forEach { habit ->
            HabitReminderScheduler.schedule(context, habit)
        }
        LocalStore.reminders(context).filter { it.enabled }.forEach { reminder ->
            ReminderScheduler.scheduleDaily(context, reminder)
        }
        val hydration = LocalStore.hydrationSettings(context)
        if (hydration.enabled) ReminderScheduler.scheduleHydration(context, hydration)
        SleepScheduleScheduler.rescheduleNextDay(context)

        val trackingEnabled = LocalStore.getBoolean(context, "tracking", false)
        val motionPrivacyEnabled = LocalStore.getBoolean(context, "privacyMotion", true)
        val recognitionGranted = Build.VERSION.SDK_INT < 29 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED
        if (CoreLogic.shouldRestoreStepTracking(trackingEnabled, motionPrivacyEnabled, recognitionGranted)) {
            runCatching {
                ContextCompat.startForegroundService(context, Intent(context, StepTrackingService::class.java))
            }.onFailure {
                LocalStore.putLong(context, StepTrackingService.KEY_SERVICE_HEARTBEAT, 0L)
            }
        }
    }
}
