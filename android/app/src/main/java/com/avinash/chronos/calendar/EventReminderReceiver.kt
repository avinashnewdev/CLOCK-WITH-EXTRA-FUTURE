package com.avinash.chronos.calendar

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.avinash.chronos.MainActivity
import com.avinash.chronos.data.CalendarEventItem
import com.avinash.chronos.data.LocalStore
import com.avinash.chronos.localization.localizeChronosText

class EventReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val eventId = intent?.getLongExtra(EventScheduler.EXTRA_EVENT_ID, 0L) ?: return
        val event = LocalStore.events(context).firstOrNull { it.id == eventId } ?: return

        // Schedule the next occurrence first so recurrence survives app closure.
        EventScheduler.schedule(context, event)
        createChannel(context)

        val reminderText = localizeChronosText(
            context,
            if (event.reminderMinutes == 0) "Starting now" else "Starts in ${event.reminderMinutes} min"
        )
        val openApp = android.app.PendingIntent.getActivity(
            context, event.id.hashCode(),
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_my_calendar)
            .setContentTitle(localizeChronosText(context, if (event.important) "Important · ${event.title}" else event.title))
            .setContentText(reminderText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(
                buildString {
                    append(reminderText)
                    if (event.description.isNotBlank()) append("\n").append(event.description)
                }
            ))
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_EVENT)
            .setPriority(if (event.important) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
            .setColor(runCatching { Color.parseColor(event.color) }.getOrDefault(Color.rgb(242, 96, 31)))
            .setDefaults(NotificationCompat.DEFAULT_VIBRATE)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(event.id.hashCode(), notification)
        } catch (_: SecurityException) {
            // Notification permission may be denied; the scheduled event remains stored.
        }
    }

    private fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= 26) {
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, localizeChronosText(context, "Calendar reminders"), NotificationManager.IMPORTANCE_HIGH).apply {
                    description = localizeChronosText(context, "Scheduled reminders for FITCLOCK calendar events")
                    enableVibration(true)
                }
            )
        }
    }

    companion object { const val CHANNEL_ID = "fitclock_calendar" }
}
