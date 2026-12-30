package com.avinash.chronos.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.avinash.chronos.data.LocalStore

class AlarmActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        when (intent?.action) {
            ACTION_STOP -> {
                AlarmRingService.stop(context)
                context.getSystemService(android.app.NotificationManager::class.java)?.cancel(AlarmRingService.NOTIFICATION_ID)
            }
            ACTION_SNOOZE -> {
                val id = intent.getLongExtra(AlarmScheduler.EXTRA_ID, 0L)
                val minutes = intent.getIntExtra("snooze", 5).coerceIn(1, 60)
                val alarm = LocalStore.alarm(context, id)
                AlarmRingService.stop(context)
                context.getSystemService(android.app.NotificationManager::class.java)?.cancel(AlarmRingService.NOTIFICATION_ID)
                if (alarm != null) AlarmScheduler.scheduleAt(context, id xor 0x40000000L,
                    System.currentTimeMillis() + minutes * 60_000L, "Snoozed: ${alarm.label}")
            }
        }
    }
    companion object {
        const val ACTION_STOP = "com.avinash.chronos.ALARM_STOP"
        const val ACTION_SNOOZE = "com.avinash.chronos.ALARM_SNOOZE"
    }
}
