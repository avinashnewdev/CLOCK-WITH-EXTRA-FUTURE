package com.avinash.chronos.alarm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class RingingActivity : ComponentActivity() {
    private var snoozeMinutes: Int = 5
    private var alarmId: Long = 0L
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        alarmId = intent.getLongExtra(AlarmScheduler.EXTRA_ID, 0L)
        snoozeMinutes = intent.getIntExtra("snooze", 5)
        val label = intent.getStringExtra(AlarmScheduler.EXTRA_LABEL) ?: "Alarm"
        val isTimer = intent.getBooleanExtra("timer", false)
        setContent { RingingScreen(label, showSnooze = !isTimer, onDismiss = ::dismiss, onSnooze = ::snooze) }
    }
    private fun dismiss() {
        AlarmRingService.stop(this)
        getSystemService(android.app.NotificationManager::class.java)?.cancel(AlarmRingService.NOTIFICATION_ID)
        finish()
    }
    private fun snooze() {
        AlarmRingService.stop(this)
        getSystemService(android.app.NotificationManager::class.java)?.cancel(AlarmRingService.NOTIFICATION_ID)
        AlarmScheduler.scheduleAt(this, alarmId xor 0x40000000L,
            System.currentTimeMillis() + snoozeMinutes * 60_000L, "Snoozed alarm")
        finish()
    }
}

@Composable
private fun RingingScreen(label: String, showSnooze: Boolean, onDismiss: () -> Unit, onSnooze: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Color(0xFF151515)).padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("FITCLOCK", color = Color(0xFFF2601F), fontSize = 14.sp)
        Spacer(Modifier.height(26.dp))
        Text(label, color = Color.White, fontSize = 26.sp)
        Spacer(Modifier.height(52.dp))
        if (showSnooze) {
            Button(onClick = onSnooze, shape = RoundedCornerShape(18.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF33332F))) {
                Text("Snooze", color = Color.White)
            }
            Spacer(Modifier.height(14.dp))
        }
        Button(onClick = onDismiss, shape = RoundedCornerShape(18.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF2601F))) {
            Text(if (showSnooze) "Stop alarm" else "Dismiss timer", color = Color.White)
        }
    }
}
