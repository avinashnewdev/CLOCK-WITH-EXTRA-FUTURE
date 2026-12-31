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
import com.avinash.chronos.data.AccelerometerStepDetector
import kotlin.random.Random

class RingingActivity : ComponentActivity(), SensorEventListener {
    private var snoozeMinutes: Int = 5
    private var alarmId: Long = 0L
    private var challenge: String = "none"
    private var mathAnswer: Int = 0
    private var mathQuestion by mutableStateOf("")
    private var mathError by mutableStateOf("")
    private var shakeCount by mutableIntStateOf(0)
    private var walkSteps by mutableIntStateOf(0)
    private var challengeDone by mutableStateOf(true)
    private var sensorMessage by mutableStateOf("")
    private var lastShakeAt = 0L
    private var walkAccelerometerFallbackActive = false
    private val walkFallbackDetector = AccelerometerStepDetector()
    private lateinit var sensorManager: SensorManager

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
        if (challenge == "math") createMathQuestion()
        challengeDone = challenge == "none"
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager

        if (challenge == "walk" && Build.VERSION.SDK_INT >= 29 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.ACTIVITY_RECOGNITION), REQUEST_ACTIVITY_RECOGNITION)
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
                    "math" -> "Solve: $mathQuestion"
                    "shake" -> "Shake your phone 15 times"
                    "walk" -> "Walk 20 steps"
                    else -> ""
                },
                mathError = mathError,
                challengeProgress = when (challenge) {
                    "shake" -> shakeCount
                    "walk" -> walkSteps
                    else -> 0
                },
                sensorMessage = sensorMessage,
                onAnswer = { answer ->
                    if (CoreLogic.isAlarmMathAnswerCorrect(answer, mathAnswer)) {
                        mathError = ""
                        challengeDone = true
                    } else {
                        createMathQuestion()
                        mathError = "Incorrect answer. Try the new question."
                    }
                },
                onDismiss = ::dismiss,
                onSnooze = ::snooze
                )
            }
        }
    }

    @Suppress("DEPRECATION")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_ACTIVITY_RECOGNITION) {
            if (grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) registerChallengeSensor()
            else sensorMessage = "Activity recognition permission is required for the 20-step challenge."
        }
    }

    override fun onResume() {
        super.onResume()
        if (::sensorManager.isInitialized && (challenge == "shake" || challenge == "walk")) registerChallengeSensor()
    }

    override fun onPause() {
        if (::sensorManager.isInitialized) sensorManager.unregisterListener(this)
        walkAccelerometerFallbackActive = false
        walkFallbackDetector.reset()
        super.onPause()
    }

    private fun createMathQuestion() {
        val first = Random.nextInt(10, 50)
        val second = Random.nextInt(2, 10)
        mathAnswer = first * second
        mathQuestion = "$first × $second = ?"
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
                walkAccelerometerFallbackActive = false
                val sensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
                if (sensor == null) sensorMessage = "Accelerometer sensor is not available on this device."
                else sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME)
            }
            "walk" -> {
                if (Build.VERSION.SDK_INT >= 29 &&
                    ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED
                ) return
                val sensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
                if (sensor != null) {
                    walkAccelerometerFallbackActive = false
                    walkFallbackDetector.reset()
                    sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL)
                } else {
                    val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
                    if (accelerometer == null) {
                        walkAccelerometerFallbackActive = false
                        sensorMessage = "Neither step detector nor accelerometer is available on this device."
                    } else {
                        walkFallbackDetector.reset()
                        walkAccelerometerFallbackActive = true
                        sensorMessage = "Step detector unavailable. Accelerometer fallback is active; step count may vary."
                        sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME)
                    }
                }
            }
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (challengeDone) return
        when (event.sensor.type) {
            Sensor.TYPE_STEP_DETECTOR -> {
                walkSteps = (walkSteps + 1).coerceAtMost(20)
                if (CoreLogic.isAlarmChallengeComplete("walk", walkSteps)) challengeDone = true
            }
            Sensor.TYPE_ACCELEROMETER -> {
                if (challenge == "walk" && walkAccelerometerFallbackActive && event.values.size >= 3) {
                    if (walkFallbackDetector.onSample(event.values[0], event.values[1], event.values[2], event.timestamp)) {
                        walkSteps = (walkSteps + 1).coerceAtMost(20)
                        if (CoreLogic.isAlarmChallengeComplete("walk", walkSteps)) challengeDone = true
                    }
                } else if (challenge == "shake" && event.values.size >= 3) {
                    val magnitude = kotlin.math.sqrt(
                        event.values[0] * event.values[0] +
                            event.values[1] * event.values[1] +
                            event.values[2] * event.values[2]
                    )
                    val deviation = kotlin.math.abs(magnitude - SensorManager.GRAVITY_EARTH)
                    val now = event.timestamp
                    if (deviation > 16f && now - lastShakeAt > 400_000_000L) {
                        lastShakeAt = now
                        shakeCount = (shakeCount + 1).coerceAtMost(15)
                        if (CoreLogic.isAlarmChallengeComplete("shake", shakeCount)) challengeDone = true
                    }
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

    companion object {
        private const val REQUEST_ACTIVITY_RECOGNITION = 8401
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
    mathError: String,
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
                if (mathError.isNotBlank()) Text(mathError, color = Color(0xFFFFB38A), fontSize = 12.sp)
                Button(onClick = { onAnswer(answer); answer = "" }, modifier = Modifier.fillMaxWidth()) { Text("Check answer") }
            } else if (challenge == "shake") {
                Text("$challengeProgress / 15 shakes", color = Color(0xFFF2601F), fontSize = 15.sp)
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
