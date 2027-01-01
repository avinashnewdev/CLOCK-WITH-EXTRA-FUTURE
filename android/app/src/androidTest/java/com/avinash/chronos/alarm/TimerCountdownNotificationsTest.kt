package com.avinash.chronos.alarm

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.SystemClock
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.avinash.chronos.data.TimerItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Verifies that the real Android notification manager receives and removes timer notifications. */
@RunWith(AndroidJUnit4::class)
class TimerCountdownNotificationsTest {
    @Test
    fun syncPostsActionableNotificationAndCancelRemovesIt() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        grantNotificationPermissionWhenRequired(context)
        val notificationManager = context.getSystemService(NotificationManager::class.java)
        val label = "FITCLOCK notification test ${System.nanoTime()}"
        val timerId = (System.nanoTime().coerceAtLeast(1L) and Long.MAX_VALUE)
        val now = System.currentTimeMillis()
        val timer = TimerItem(
            id = timerId,
            label = label,
            durationMs = 120_000L,
            endAtMs = now + 120_000L,
            remainingMs = 120_000L,
            running = true
        )

        try {
            TimerCountdownNotifications.sync(context, listOf(timer))

            fun findPostedNotification(): Notification? =
                notificationManager.activeNotifications.firstOrNull { active ->
                    active.notification.channelId == TimerCountdownNotifications.CHANNEL_ID &&
                        active.notification.extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()
                            ?.contains(label) == true
                }?.notification

            // notify() crosses a Binder boundary; activeNotifications may briefly return
            // the previous snapshot immediately after sync() returns on a busy emulator.
            val postingDeadline = SystemClock.uptimeMillis() + 5_000L
            var postedNotification = findPostedNotification()
            while (postedNotification == null && SystemClock.uptimeMillis() < postingDeadline) {
                SystemClock.sleep(50L)
                postedNotification = findPostedNotification()
            }
            val notification = requireNotNull(postedNotification) {
                "Timer countdown notification should be posted within 5 seconds " +
                    "(notificationsEnabled=${androidx.core.app.NotificationManagerCompat.from(context).areNotificationsEnabled()}, " +
                    "channelImportance=${notificationManager.getNotificationChannel(TimerCountdownNotifications.CHANNEL_ID)?.importance})"
            }
            assertEquals("The running timer notification must expose Pause, Reset and +1 min.", 3, notification.actions.size)
            assertTrue("Running countdown must remain ongoing.", (notification.flags and Notification.FLAG_ONGOING_EVENT) != 0)
            assertEquals(
                NotificationManager.IMPORTANCE_LOW,
                notificationManager.getNotificationChannel(TimerCountdownNotifications.CHANNEL_ID)?.importance
            )
        } finally {
            TimerCountdownNotifications.cancel(context, timerId)
        }

        fun hasPostedTimerNotification(): Boolean =
            notificationManager.activeNotifications.any { active ->
                active.notification.channelId == TimerCountdownNotifications.CHANNEL_ID &&
                    active.notification.extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()
                        ?.contains(label) == true
            }

        // NotificationManager updates can cross a Binder boundary; allow its active-list
        // snapshot to observe the cancellation before asserting on the platform state.
        val cancellationDeadline = SystemClock.uptimeMillis() + 2_000L
        while (hasPostedTimerNotification() && SystemClock.uptimeMillis() < cancellationDeadline) {
            SystemClock.sleep(50L)
        }
        assertFalse("Cancel must remove the timer's posted notification.", hasPostedTimerNotification())
    }

    private fun grantNotificationPermissionWhenRequired(context: Context) {
        if (Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            InstrumentationRegistry.getInstrumentation().uiAutomation.grantRuntimePermission(
                context.packageName,
                Manifest.permission.POST_NOTIFICATIONS
            )
        }
    }
}
