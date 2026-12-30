package com.avinash.chronos.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.avinash.chronos.calendar.EventScheduler
import com.avinash.chronos.data.LocalStore
import com.avinash.chronos.reminders.ReminderScheduler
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
        LocalStore.events(context).forEach { event ->
            EventScheduler.schedule(context, event)
        }
        LocalStore.reminders(context).filter { it.enabled }.forEach { reminder ->
            ReminderScheduler.scheduleDaily(context, reminder)
        }
        val hydration = LocalStore.hydrationSettings(context)
        if (hydration.enabled) ReminderScheduler.scheduleHydration(context, hydration)
        SleepScheduleScheduler.rescheduleNextDay(context)
    }
}
