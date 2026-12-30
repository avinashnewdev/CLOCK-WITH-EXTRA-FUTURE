package com.avinash.chronos.reminders

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.avinash.chronos.data.HydrationSettings
import com.avinash.chronos.data.LocalStore
import com.avinash.chronos.localization.localizeChronosText

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val id = intent?.getLongExtra(ReminderScheduler.EXTRA_ID, 0L) ?: return
        val hydration = intent.getBooleanExtra(ReminderScheduler.EXTRA_HYDRATION, false)
        createChannel(context)

        val title: String
        val message: String
        if (hydration) {
            val settings = LocalStore.hydrationSettings(context)
            if (!settings.enabled) return
            title = localizeChronosText(context, "FITCLOCK · Hydration")
            message = localizeChronosText(context, "Time to drink some water.")
            val next = settings.copy(
                nextAtMs = System.currentTimeMillis() + settings.intervalMinutes.coerceIn(30, 90) * 60_000L
            )
            LocalStore.saveHydrationSettings(context, next)
            ReminderScheduler.scheduleHydration(context, next)
        } else {
            val reminder = LocalStore.reminders(context).firstOrNull { it.id == id && it.enabled } ?: return
            title = localizeChronosText(context, "FITCLOCK reminder")
            message = reminder.text
            ReminderScheduler.scheduleDaily(context, reminder)
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(id.hashCode(), notification)
        } catch (_: SecurityException) { }
    }

    private fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= 26) {
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(CHANNEL_ID, localizeChronosText(context, "Reminders"), NotificationManager.IMPORTANCE_DEFAULT).apply {
                    description = localizeChronosText(context, "FITCLOCK personal and hydration reminders")
                }
            )
        }
    }

    companion object { const val CHANNEL_ID = "fitclock_reminders" }
}
