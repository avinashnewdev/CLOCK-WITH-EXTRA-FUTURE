package com.avinash.chronos.calendar

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import com.avinash.chronos.data.CalendarEventItem
import com.avinash.chronos.data.CoreLogic

object EventScheduler {
    private const val ACTION_REMINDER = "com.avinash.chronos.EVENT_REMINDER"
    private fun reminderIntent(context: Context, eventId: Long): Intent =
        Intent(context, EventReminderReceiver::class.java).apply {
            action = ACTION_REMINDER
            data = Uri.parse("fitclock://calendar/event/$eventId")
        }

    fun schedule(context: Context, event: CalendarEventItem): Boolean {
        cancel(context, event.id)
        val atMillis = CoreLogic.nextEventReminderAtMillis(event, System.currentTimeMillis()) ?: return false
        val manager = context.getSystemService(AlarmManager::class.java) ?: return false
        val intent = reminderIntent(context, event.id).apply {
            putExtra(EXTRA_EVENT_ID, event.id)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode(event.id),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return try {
            if (Build.VERSION.SDK_INT >= 31 && !manager.canScheduleExactAlarms()) {
                manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pending)
            } else if (Build.VERSION.SDK_INT >= 23) {
                manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pending)
            } else {
                manager.setExact(AlarmManager.RTC_WAKEUP, atMillis, pending)
            }
            true
        } catch (_: SecurityException) {
            runCatching {
                manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pending)
            }.isSuccess
        }
    }

    fun cancel(context: Context, eventId: Long) {
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode(eventId),
            reminderIntent(context, eventId),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        context.getSystemService(AlarmManager::class.java)?.cancel(pending)
        pending.cancel()
    }

    private fun requestCode(id: Long): Int = (id xor (id ushr 32)).toInt()
    const val EXTRA_EVENT_ID = "calendar_event_id"
}
