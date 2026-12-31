package com.avinash.chronos.steps

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.location.ActivityRecognition
import com.google.android.gms.location.ActivityTransition
import com.google.android.gms.location.ActivityTransitionRequest
import com.google.android.gms.location.DetectedActivity
import com.avinash.chronos.data.CoreLogic
import com.avinash.chronos.data.LocalStore
import com.avinash.chronos.localization.localizeChronosText
import java.time.LocalDate
import java.util.ArrayDeque

/** Runs only after the user enables step tracking and grants Activity Recognition. */
class StepTrackingService : Service(), SensorEventListener {
    private lateinit var sensorManager: SensorManager
    private var counter: Sensor? = null
    private var stepDetector: Sensor? = null
    private var accelerometer: Sensor? = null
    private var accelerometerRegistered = false
    private var lastServiceHeartbeatAtMs = 0L
    private var activityRecognitionPendingIntent: PendingIntent? = null
    private val fallbackStepDetector = com.avinash.chronos.data.AccelerometerStepDetector()
    private val recentStepEvents = ArrayDeque<Long>()
    private val cadenceHandler = Handler(Looper.getMainLooper())
    private var cadenceTicker: Runnable? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
        val notification = NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentTitle(localizeChronosText(this@StepTrackingService, "FITCLOCK step tracking is on"))
            .setContentText(localizeChronosText(this@StepTrackingService, "Daily steps and walking/running time use real phone sensors."))
            .setOngoing(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(NOTIFICATION_ID, notification,
                android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH)
        } else startForeground(NOTIFICATION_ID, notification)

        lastServiceHeartbeatAtMs = System.currentTimeMillis()
        LocalStore.putLong(this, KEY_SERVICE_HEARTBEAT, lastServiceHeartbeatAtMs)
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        counter = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        counter?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL) }

        stepDetector = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
        val motionAllowed = LocalStore.getBoolean(this, "privacyMotion", true)
        val detectorRegistered = motionAllowed && stepDetector?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        } == true
        if (motionAllowed && !detectorRegistered) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            accelerometerRegistered = accelerometer?.let {
                sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
            } == true
        }
        LocalStore.putBoolean(this, "step_detector_available", detectorRegistered || accelerometerRegistered)
        LocalStore.putBoolean(this, "step_fallback_active", !detectorRegistered && accelerometerRegistered)
        LocalStore.putBoolean(this, "step_counter_available", counter != null)
        LocalStore.putBoolean(this, "activity_recognition_available", false)
        LocalStore.putString(this, "activity_recognition_state", "idle")
        LocalStore.putBoolean(this, "activity_recognition_walk_active", false)
        LocalStore.putBoolean(this, "activity_recognition_run_active", false)
        if (motionAllowed) registerActivityRecognition()

        val ticker = object : Runnable {
            override fun run() {
                val now = SystemClock.elapsedRealtime()
                val wallNow = System.currentTimeMillis()
                if (wallNow - lastServiceHeartbeatAtMs >= SERVICE_HEARTBEAT_INTERVAL_MS) {
                    lastServiceHeartbeatAtMs = wallNow
                    LocalStore.putLong(this@StepTrackingService, KEY_SERVICE_HEARTBEAT, wallNow)
                }
                while (recentStepEvents.peekFirst()?.let { now - it > 10_000L } == true) {
                    recentStepEvents.removeFirst()
                }
                val recentCount = recentStepEvents.count { now - it <= 5_000L }
                val tracking = LocalStore.getBoolean(this@StepTrackingService, "tracking", false)
                val privacyOn = LocalStore.getBoolean(this@StepTrackingService, "privacyMotion", true)
                val cadenceActivity = CoreLogic.classifyStepCadence(recentCount)
                val recognizedActivity = LocalStore.getString(this@StepTrackingService, "activity_recognition_state", "idle")
                var recognizedAt = LocalStore.getLong(this@StepTrackingService, "activity_recognition_at_ms", 0L)
                if (recognizedActivity in setOf("walk", "run") && LocalStore.getBoolean(this@StepTrackingService, "activity_recognition_available", false) && wallNow - recognizedAt >= ACTIVITY_STATE_REFRESH_MS) {
                    recognizedAt = wallNow
                    LocalStore.putLong(this@StepTrackingService, "activity_recognition_at_ms", recognizedAt)
                    LocalStore.putLong(this@StepTrackingService, "lastStepAtMs", wallNow)
                }
                val activity = if (tracking && privacyOn) CoreLogic.resolveStepActivity(cadenceActivity, recognizedActivity, recognizedAt, wallNow) else "idle"
                LocalStore.putString(this@StepTrackingService, "step_activity_state", activity)
                if (activity == "walk" || activity == "run") {
                    LocalStore.recordStepActivitySecond(this@StepTrackingService, activity)
                }
                cadenceTicker = this
                cadenceHandler.postDelayed(this, 1_000L)
            }
        }
        cadenceTicker = ticker
        cadenceHandler.postDelayed(ticker, 1_000L)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            cadenceTicker?.let(cadenceHandler::removeCallbacks)
            cadenceTicker = null
            if (::sensorManager.isInitialized) sensorManager.unregisterListener(this)
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (!LocalStore.getBoolean(this, "tracking", false) ||
            !LocalStore.getBoolean(this, "privacyMotion", true)
        ) return
        when (event.sensor.type) {
            Sensor.TYPE_STEP_DETECTOR -> {
                if (event.values.isNotEmpty() && event.values[0] > 0f) recordStepEvent(countDailyWhenNoCounter = counter == null)
                return
            }
            Sensor.TYPE_ACCELEROMETER -> {
                if (event.values.size >= 3 && fallbackStepDetector.onSample(
                    event.values[0], event.values[1], event.values[2], event.timestamp
                )) recordStepEvent(countDailyWhenNoCounter = counter == null)
                return
            }
            Sensor.TYPE_STEP_COUNTER -> Unit
            else -> return
        }
        if (event.values.isEmpty()) return

        val raw = event.values[0].toLong().coerceAtLeast(0L)
        val today = LocalDate.now().toString()
        LocalStore.archiveStepDayIfNeeded(this, today)
        val storedDate = LocalStore.getString(this, KEY_DATE)
        val previousRaw = LocalStore.getLong(this, KEY_RAW, -1L)
        var daily = LocalStore.getLong(this, KEY_DAILY, 0L)
        val needsBaseline = LocalStore.getBoolean(this, "step_needs_baseline", false)

        if (storedDate != today) {
            daily = 0L
            LocalStore.putString(this, KEY_DATE, today)
        } else if (!needsBaseline && previousRaw >= 0L && raw >= previousRaw) {
            daily += raw - previousRaw
        } else if (previousRaw >= 0L && raw < previousRaw) {
            // The device rebooted and the cumulative hardware counter restarted.
            // Keep today's accumulated count and establish a fresh sensor baseline.
        }
        if (needsBaseline) LocalStore.putBoolean(this, "step_needs_baseline", false)
        if (previousRaw >= 0L && raw > previousRaw) {
            LocalStore.putLong(this, "lastStepAtMs", System.currentTimeMillis())
        }
        LocalStore.putLong(this, KEY_DAILY, daily)
        LocalStore.putLong(this, KEY_RAW, raw)
        checkStepGoalReached(daily)
    }

    private fun recordStepEvent(countDailyWhenNoCounter: Boolean) {
        recentStepEvents.addLast(SystemClock.elapsedRealtime())
        LocalStore.putLong(this, "lastStepAtMs", System.currentTimeMillis())
        if (countDailyWhenNoCounter) {
            LocalStore.archiveStepDayIfNeeded(this, LocalDate.now().toString())
            val daily = LocalStore.getLong(this, KEY_DAILY, 0L) + 1L
            LocalStore.putLong(this, KEY_DAILY, daily)
            LocalStore.putBoolean(this, "step_needs_baseline", false)
            checkStepGoalReached(daily)
        }
    }

    private fun checkStepGoalReached(todaySteps: Long) {
        val goal = LocalStore.getString(this, "goal", "8000").toLongOrNull()?.coerceAtLeast(1L) ?: 8_000L
        val today = LocalDate.now().toString()
        val alreadyNotified = LocalStore.getString(this, "step_goal_notified_date", "") == today
        if (!CoreLogic.shouldNotifyStepGoal(todaySteps, goal, alreadyNotified)) return
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) return
        val notifications = getSystemService(NotificationManager::class.java) ?: return
        if (!notifications.areNotificationsEnabled()) return
        if (Build.VERSION.SDK_INT >= 26) {
            notifications.createNotificationChannel(
                NotificationChannel(GOAL_CHANNEL, localizeChronosText(this, "Daily step goal"), NotificationManager.IMPORTANCE_DEFAULT).apply {
                    description = localizeChronosText(this@StepTrackingService, "A reminder when your daily step goal is reached.")
                    enableVibration(true)
                    vibrationPattern = longArrayOf(0L, 250L, 120L, 250L)
                    setBypassDnd(false)
                }
            )
        }
        val notification = NotificationCompat.Builder(this, GOAL_CHANNEL)
            .setSmallIcon(android.R.drawable.ic_menu_myplaces)
            .setContentTitle(localizeChronosText(this, "Step goal reached"))
            .setContentText(localizeChronosText(this, "You completed your daily step goal."))
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        notifications.notify(GOAL_NOTIFICATION_ID, notification)
        LocalStore.putString(this, "step_goal_notified_date", today)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        unregisterActivityRecognition()
        cadenceTicker?.let(cadenceHandler::removeCallbacks)
        cadenceTicker = null
        recentStepEvents.clear()
        if (::sensorManager.isInitialized) sensorManager.unregisterListener(this)
        LocalStore.putString(this, "step_activity_state", "idle")
        LocalStore.putBoolean(this, "step_detector_available", false)
        LocalStore.putBoolean(this, "step_fallback_active", false)
        LocalStore.putBoolean(this, "step_counter_available", false)
        LocalStore.putLong(this, KEY_SERVICE_HEARTBEAT, 0L)
        LocalStore.putString(this, "activity_recognition_state", "idle")
        LocalStore.putLong(this, "activity_recognition_at_ms", 0L)
        LocalStore.putBoolean(this, "activity_recognition_walk_active", false)
        LocalStore.putBoolean(this, "activity_recognition_run_active", false)
        super.onDestroy()
    }

    private fun registerActivityRecognition() {
        LocalStore.putBoolean(this, "activity_recognition_available", false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED) return
        if (GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(this) != ConnectionResult.SUCCESS) return
        val transitions = listOf(
            ActivityTransition.Builder().setActivityType(DetectedActivity.WALKING).setActivityTransition(ActivityTransition.ACTIVITY_TRANSITION_ENTER).build(),
            ActivityTransition.Builder().setActivityType(DetectedActivity.WALKING).setActivityTransition(ActivityTransition.ACTIVITY_TRANSITION_EXIT).build(),
            ActivityTransition.Builder().setActivityType(DetectedActivity.RUNNING).setActivityTransition(ActivityTransition.ACTIVITY_TRANSITION_ENTER).build(),
            ActivityTransition.Builder().setActivityType(DetectedActivity.RUNNING).setActivityTransition(ActivityTransition.ACTIVITY_TRANSITION_EXIT).build()
        )
        val callback = activityRecognitionPendingIntent()
        runCatching {
            ActivityRecognition.getClient(this).requestActivityTransitionUpdates(ActivityTransitionRequest(transitions), callback)
                .addOnSuccessListener { LocalStore.putBoolean(this, "activity_recognition_available", true) }
                .addOnFailureListener { LocalStore.putBoolean(this, "activity_recognition_available", false) }
        }.onFailure { LocalStore.putBoolean(this, "activity_recognition_available", false) }
    }

    private fun unregisterActivityRecognition() {
        val callback = activityRecognitionPendingIntent ?: return
        runCatching {
            ActivityRecognition.getClient(this).removeActivityTransitionUpdates(callback)
                .addOnCompleteListener { LocalStore.putBoolean(this, "activity_recognition_available", false) }
        }.onFailure { LocalStore.putBoolean(this, "activity_recognition_available", false) }
        activityRecognitionPendingIntent = null
    }

    private fun activityRecognitionPendingIntent(): PendingIntent {
        activityRecognitionPendingIntent?.let { return it }
        val intent = Intent(this, ActivityRecognitionReceiver::class.java).apply { action = ACTION_ACTIVITY_RECOGNITION }
        val mutableFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
        return PendingIntent.getBroadcast(this, ACTIVITY_RECOGNITION_REQUEST_CODE, intent, PendingIntent.FLAG_UPDATE_CURRENT or mutableFlag)
            .also { activityRecognitionPendingIntent = it }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(CHANNEL, localizeChronosText(this@StepTrackingService, "Step tracking"), NotificationManager.IMPORTANCE_LOW)
            )
        }
    }

    companion object {
        const val ACTION_STOP = "com.avinash.chronos.STOP_STEP_TRACKING"
        const val CHANNEL = "chronos_steps"
        const val NOTIFICATION_ID = 7201
        const val KEY_SERVICE_HEARTBEAT = "step_service_heartbeat_at_ms"
        const val ACTION_ACTIVITY_RECOGNITION = "com.avinash.chronos.ACTIVITY_RECOGNITION_UPDATE"
        private const val ACTIVITY_RECOGNITION_REQUEST_CODE = 7303
        private const val ACTIVITY_STATE_REFRESH_MS = 60_000L
        private const val SERVICE_HEARTBEAT_INTERVAL_MS = 60_000L
        private const val GOAL_CHANNEL = "chronos_step_goal"
        private const val GOAL_NOTIFICATION_ID = 7202
        const val KEY_DATE = "step_date"
        const val KEY_RAW = "step_last_raw"
        const val KEY_DAILY = "step_daily_total"
    }
}
