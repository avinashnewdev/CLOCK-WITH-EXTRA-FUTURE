package com.avinash.chronos.steps

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.avinash.chronos.data.CoreLogic
import com.avinash.chronos.data.LocalStore
import com.avinash.chronos.localization.localizeChronosText
import java.time.LocalDate

/** Shared daily-goal notification gate for phone sensor and watch-delivered totals. */
object StepGoalNotifier {
    private const val GOAL_CHANNEL = "chronos_step_goal"
    private const val GOAL_NOTIFICATION_ID = 7202

    fun check(context: Context, todaySteps: Long) {
        val goal = LocalStore.getString(context, "goal", "8000").toLongOrNull()?.coerceAtLeast(1L) ?: 8_000L
        val today = LocalDate.now().toString()
        val alreadyNotified = LocalStore.getString(context, "step_goal_notified_date", "") == today
        if (!CoreLogic.shouldNotifyStepGoal(todaySteps, goal, alreadyNotified)) return
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) return
        val notifications = context.getSystemService(NotificationManager::class.java) ?: return
        if (!notifications.areNotificationsEnabled()) return
        if (Build.VERSION.SDK_INT >= 26) {
            notifications.createNotificationChannel(
                NotificationChannel(GOAL_CHANNEL, localizeChronosText(context, "Daily step goal"), NotificationManager.IMPORTANCE_DEFAULT).apply {
                    description = localizeChronosText(context, "A reminder when your daily step goal is reached.")
                    enableVibration(true)
                    vibrationPattern = longArrayOf(0L, 250L, 120L, 250L)
                    setBypassDnd(false)
                }
            )
        }
        val notification = NotificationCompat.Builder(context, GOAL_CHANNEL)
            .setSmallIcon(android.R.drawable.ic_menu_myplaces)
            .setContentTitle(localizeChronosText(context, "Step goal reached"))
            .setContentText(localizeChronosText(context, "You completed your daily step goal."))
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        notifications.notify(GOAL_NOTIFICATION_ID, notification)
        LocalStore.putString(context, "step_goal_notified_date", today)
    }
}
