package com.avinash.chronos.sleep

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.avinash.chronos.data.LocalStore

class BedtimeReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val settings = LocalStore.sleepSchedule(context)
        if (settings.reminderLeadMinutes <= 0) return
        SleepScheduleScheduler.rescheduleNextDay(context)
        if (Build.VERSION.SDK_INT >= 26) {
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Bedtime reminders", NotificationManager.IMPORTANCE_DEFAULT).apply {
                    description = "FITCLOCK bedtime and sleep schedule reminders"
                }
            )
        }
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("FITCLOCK · Wind down")
            .setContentText("Bedtime is approaching. Your target bedtime is ${settings.bedtime}.")
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        try { NotificationManagerCompat.from(context).notify(62031, notification) } catch (_: SecurityException) { }
    }

    companion object { const val CHANNEL_ID = "fitclock_bedtime" }
}
