package com.avinash.chronos.reminders

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.avinash.chronos.MainActivity
import com.avinash.chronos.data.HabitItem
import com.avinash.chronos.data.CoreLogic
import com.avinash.chronos.data.LocalStore
import com.avinash.chronos.localization.localizeChronosText

/**
 * Schedules the source prototype's daily habit reminder outside the activity lifecycle.
 * The reminder time is local-only and never starts a background microphone or sensor.
 */
object HabitReminderScheduler {
    private const val ACTION_REMINDER = "com.avinash.chronos.HABIT_REMINDER"

    private fun reminderIntent(context: Context, habitId: Long): Intent =
        Intent(context, HabitReminderReceiver::class.java).apply {
            action = ACTION_REMINDER
            data = Uri.parse("fitclock://habit/reminder/$habitId")
            putExtra(EXTRA_HABIT_ID, habitId)
        }

    fun schedule(context: Context, habit: HabitItem): Boolean {
        cancel(context, habit.id)
        if (habit.archived || habit.reminderTime.isBlank()) return false
        val triggerAt = CoreLogic.nextHabitReminderAtMillis(
            reminderTime = habit.reminderTime,
            completedToday = habit.doneToday,
            nowMillis = System.currentTimeMillis()
        ) ?: return false
        val manager = context.getSystemService(AlarmManager::class.java) ?: return false
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode(habit.id),
            reminderIntent(context, habit.id),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return try {
            if (Build.VERSION.SDK_INT >= 31 && !manager.canScheduleExactAlarms()) {
                manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            } else if (Build.VERSION.SDK_INT >= 23) {
                manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            } else {
                manager.setExact(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            }
            true
        } catch (_: SecurityException) {
            runCatching {
                manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            }.isSuccess
        }
    }

    fun cancel(context: Context, habitId: Long) {
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode(habitId),
            reminderIntent(context, habitId),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        context.getSystemService(AlarmManager::class.java)?.cancel(pending)
        pending.cancel()
    }

    private fun requestCode(id: Long): Int = (id xor (id ushr 32) xor 0x484142L).toInt()

    const val EXTRA_HABIT_ID = "habit_reminder_id"
    const val CHANNEL_ID = "fitclock_habit_reminders"
}

/** Re-arms the next daily reminder before posting, so it survives the app being closed. */
class HabitReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val habitId = intent?.getLongExtra(HabitReminderScheduler.EXTRA_HABIT_ID, 0L) ?: return
        if (habitId <= 0L) return
        val habit = LocalStore.habits(context).firstOrNull { it.id == habitId } ?: return
        if (habit.archived || habit.reminderTime.isBlank()) {
            HabitReminderScheduler.cancel(context, habitId)
            return
        }

        // A completed habit skips today's alert; schedule() then advances to tomorrow.
        HabitReminderScheduler.schedule(context, habit)
        if (habit.doneToday) return

        createChannel(context)
        val notificationId = (habitId.hashCode() xor 0x4842)
        val openHabits = PendingIntent.getActivity(
            context,
            notificationId,
            Intent(context, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                putExtra("widget_tab", "Habits")
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, HabitReminderScheduler.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_my_calendar)
            .setContentTitle(localizeChronosText(context, "Habit reminder"))
            .setContentText(habit.name)
            .setStyle(NotificationCompat.BigTextStyle().bigText(habit.name))
            .setContentIntent(openHabits)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setDefaults(NotificationCompat.DEFAULT_VIBRATE)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (_: SecurityException) {
            // Denied notification permission never blocks the saved habit or its next schedule.
        }
    }

    private fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= 26) {
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(
                    HabitReminderScheduler.CHANNEL_ID,
                    localizeChronosText(context, "Habit reminder"),
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = localizeChronosText(context, "Daily reminders for active habits")
                    enableVibration(true)
                }
            )
        }
    }
}
