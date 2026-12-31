package com.avinash.chronos.alarm

import android.Manifest
import android.app.NotificationManager
import android.media.AudioManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import com.avinash.chronos.localization.ChronosLanguageProvider
import com.avinash.chronos.localization.ChronosText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.avinash.chronos.data.LocalStore
import com.avinash.chronos.data.CoreLogic

class RingingActivity : ComponentActivity(), SensorEventListener {
    private var snoozeMinutes: Int = 5
    private var alarmId: Long = 0L
    private var challenge: String = "none"
    private var mathAnswer: Int = 0
    private var shakeCount by mutableIntStateOf(0)
    private var walkSteps by mutableIntStateOf(0)
    private var challengeDone by mutableStateOf(true)
    private var sensorMessage by mutableStateOf("")
    private var lastShakeAt = 0L
    private lateinit var sensorManager: SensorManager

    private val activityPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) registerChallengeSensor()
        else sensorMessage = "Activity recognition permission is required for the 20-step challenge."
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        alarmId = intent.getLongExtra(AlarmScheduler.EXTRA_ID, 0L)
        snoozeMinutes = intent.getIntExtra("snooze", 5)
        val label = intent.getStringExtra(AlarmScheduler.EXTRA_LABEL) ?: "Alarm"
        val emergencyMessage = intent.getStringExtra("emergency_message").orEmpty()
        val emergencyContact = intent.getStringExtra("emergency_contact").orEmpty()
        val isTimer = intent.getBooleanExtra("timer", false)
        val audibilityWarning = if (isTimer) "" else currentAlarmAudibilityWarning()
        challenge = if (isTimer) "none" else intent.getStringExtra("challenge") ?: "none"
        val a = (alarmId % 9L).toInt() + 2
        val b = ((alarmId / 9L) % 8L).toInt() + 1
        mathAnswer = a + b
        challengeDone = challenge == "none"
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager

        if (challenge == "walk" && Build.VERSION.SDK_INT >= 29 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED
        ) {
            activityPermission.launch(Manifest.permission.ACTIVITY_RECOGNITION)
        }
        setContent {
            ChronosLanguageProvider(language = LocalStore.getString(this, "language", "hi")) {
                RingingScreen(
                label = label,
                emergencyMessage = emergencyMessage,
                audibilityWarning = audibilityWarning,
                emergencyContact = emergencyContact,
                onCallEmergency = { number ->
                    runCatching {
                        this@RingingActivity.startActivity(
                            Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", number, null))
                        )
                    }.onFailure {
                        Toast.makeText(this@RingingActivity, "Could not open the phone dialer.", Toast.LENGTH_LONG).show()
                    }
                },
                showSnooze = !isTimer,
                challenge = challenge,
                challengeDone = challengeDone,
                challengePrompt = when (challenge) {
                    "math" -> "Solve: $a + $b = ?"
                    "shake" -> "Shake your phone 4 times"
                    "walk" -> "Walk 20 steps"
                    else -> ""
                },
                challengeProgress = when (challenge) {
                    "shake" -> shakeCount
                    "walk" -> walkSteps
                    else -> 0
                },
                sensorMessage = sensorMessage,
                onAnswer = { answer ->
                    if (answer.trim().toIntOrNull() == mathAnswer) challengeDone = true
                },
                onDismiss = ::dismiss,
                onSnooze = ::snooze
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::sensorManager.isInitialized && (challenge == "shake" || challenge == "walk")) registerChallengeSensor()
    }

    override fun onPause() {
        if (::sensorManager.isInitialized) sensorManager.unregisterListener(this)
        super.onPause()
    }

    private fun currentAlarmAudibilityWarning(): String {
        val audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val ringerMayMute = audioManager?.ringerMode?.let { it != AudioManager.RINGER_MODE_NORMAL } ?: false
        val interruptionFilter = runCatching {
            getSystemService(NotificationManager::class.java)?.currentInterruptionFilter
                ?: NotificationManager.INTERRUPTION_FILTER_UNKNOWN
        }.getOrDefault(NotificationManager.INTERRUPTION_FILTER_UNKNOWN)
        val dndMayMute = interruptionFilter == NotificationManager.INTERRUPTION_FILTER_NONE ||
            interruptionFilter == NotificationManager.INTERRUPTION_FILTER_PRIORITY
        return if (ringerMayMute || dndMayMute) {
            "Silent mode or Do Not Disturb may mute the alarm. Check volume and DND settings."
        } else ""
    }

    private fun registerChallengeSensor() {
        if (!::sensorManager.isInitialized) return
        sensorManager.unregisterListener(this)
        when (challenge) {
            "shake" -> {
                val sensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
                if (sensor == null) sensorMessage = "Accelerometer sensor is not available on this device."
                else sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME)
            }
            "walk" -> {
                if (Build.VERSION.SDK_INT >= 29 &&
                    ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED
                ) return
                val sensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
                if (sensor == null) sensorMessage = "Step detector sensor is not available on this device."
                else sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL)
            }
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (challengeDone) return
        when (event.sensor.type) {
            Sensor.TYPE_STEP_DETECTOR -> {
                walkSteps = (walkSteps + 1).coerceAtMost(20)
                if (walkSteps >= 20) challengeDone = true
            }
            Sensor.TYPE_ACCELEROMETER -> {
                val magnitude = kotlin.math.sqrt(
                    event.values[0] * event.values[0] +
                        event.values[1] * event.values[1] +
                        event.values[2] * event.values[2]
                )
                val now = event.timestamp
                if (magnitude > 19.5f && now - lastShakeAt > 450_000_000L) {
                    lastShakeAt = now
                    shakeCount = (shakeCount + 1).coerceAtMost(4)
                    if (shakeCount >= 4) challengeDone = true
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun dismiss() {
        if (!challengeDone) return
        LocalStore.alarm(this, alarmId)?.let { LocalStore.recordAlarmHistory(this, it, "Dismissed") }
        AlarmRingService.stop(this)
        getSystemService(android.app.NotificationManager::class.java)?.cancel(AlarmRingService.NOTIFICATION_ID)
        finish()
    }

    private fun snooze() {
        AlarmRingService.stop(this)
        getSystemService(android.app.NotificationManager::class.java)?.cancel(AlarmRingService.NOTIFICATION_ID)
        AlarmScheduler.snooze(this, alarmId, snoozeMinutes)
        finish()
    }
}

@Composable
private fun RingingScreen(
    label: String,
    emergencyMessage: String,
    audibilityWarning: String,
    emergencyContact: String,
    onCallEmergency: (String) -> Unit,
    showSnooze: Boolean,
    challenge: String,
    challengeDone: Boolean,
    challengePrompt: String,
    challengeProgress: Int,
    sensorMessage: String,
    onAnswer: (String) -> Unit,
    onDismiss: () -> Unit,
    onSnooze: () -> Unit
) {
    var answer by androidx.compose.runtime.remember { mutableStateOf("") }
    var showEmergencyCallConfirm by androidx.compose.runtime.remember { mutableStateOf(false) }
    val canCallEmergency = CoreLogic.isValidDialNumber(emergencyContact)
    Column(
        Modifier.fillMaxSize().background(Color(0xFF151515)).padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("FITCLOCK", color = Color(0xFFF2601F), fontSize = 14.sp)
        Spacer(Modifier.height(26.dp))
        Text(label, color = Color.White, fontSize = 26.sp)
        if (audibilityWarning.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(audibilityWarning, color = Color(0xFFFFB38A), fontSize = 12.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
        if (emergencyMessage.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(emergencyMessage, color = Color(0xFFFFB38A), fontSize = 14.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
        if (canCallEmergency) {
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = { showEmergencyCallConfirm = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8F3434))
            ) { Text("Call emergency contact", color = Color.White) }
        }
        if (challenge != "none") {
            Spacer(Modifier.height(28.dp))
            Text(challengePrompt, color = Color.White, fontSize = 18.sp)
            if (challenge == "math" && !challengeDone) {
                OutlinedTextField(
                    value = answer,
                    onValueChange = { answer = it.filter(Char::isDigit).take(3) },
                    label = { Text("Answer") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(onClick = { onAnswer(answer) }, modifier = Modifier.fillMaxWidth()) { Text("Check answer") }
            } else if (challenge == "shake") {
                Text("$challengeProgress / 4 shakes", color = Color(0xFFF2601F), fontSize = 15.sp)
            } else if (challenge == "walk") {
                Text("$challengeProgress / 20 steps", color = Color(0xFFF2601F), fontSize = 15.sp)
            }
            if (sensorMessage.isNotBlank()) Text(sensorMessage, color = Color(0xFFFFB38A), fontSize = 12.sp)
            Text(
                if (challengeDone) "Challenge completed" else "Complete the challenge to dismiss",
                color = if (challengeDone) Color(0xFF9AC59B) else Color(0xFFFFB38A),
                fontSize = 12.sp
            )
        }
        Spacer(Modifier.height(42.dp))
        if (showSnooze) {
            Button(onClick = onSnooze, shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF33332F))) {
                Text("Snooze", color = Color.White)
            }
            Spacer(Modifier.height(14.dp))
        }
        Button(
            onClick = onDismiss,
            enabled = challengeDone,
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF2601F))
        ) {
            Text(if (showSnooze) "Stop alarm" else "Dismiss timer", color = Color.White)
        }
        if (showEmergencyCallConfirm) {
            AlertDialog(
                onDismissRequest = { showEmergencyCallConfirm = false },
                title = { Text("Call emergency contact?") },
                text = { Text("This opens the dialer. The call will not start until you press Call.") },
                confirmButton = {
                    TextButton(onClick = {
                        showEmergencyCallConfirm = false
                        onCallEmergency(CoreLogic.normalizeDialNumber(emergencyContact))
                    }) { Text("Open dialer") }
                },
                dismissButton = {
                    TextButton(onClick = { showEmergencyCallConfirm = false }) { Text("Cancel") }
                }
            )
        }
    }
}
