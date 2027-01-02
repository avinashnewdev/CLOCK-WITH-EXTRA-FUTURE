package com.avinash.chronos.wear

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import java.time.LocalDate

class WearStepTrackingService : Service(), SensorEventListener {
    private lateinit var sensorManager: SensorManager
    private var selectedSensor: Sensor? = null
    private var usingCounter = true
    private var foregroundStarted = false
    private val prefs by lazy { getSharedPreferences(PREFS_NAME, MODE_PRIVATE) }

    override fun onCreate() {
        super.onCreate()
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopTracking()
            return START_NOT_STICKY
        }
        if (Build.VERSION.SDK_INT >= 29 && ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACTIVITY_RECOGNITION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            prefs.edit().putBoolean("tracking", false).putString("status", "permission").apply()
            stopSelf()
            return START_NOT_STICKY
        }
        startAsForeground()
        if (selectedSensor != null) return START_STICKY

        val counter = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        val detector = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
        selectedSensor = counter ?: detector
        usingCounter = counter != null
        if (selectedSensor == null) {
            prefs.edit().putBoolean("tracking", false).putString("sensor", "missing").apply()
            stopTracking()
            return START_NOT_STICKY
        }
        val registered = sensorManager.registerListener(this, selectedSensor, SensorManager.SENSOR_DELAY_NORMAL)
        if (!registered) {
            prefs.edit().putBoolean("tracking", false).putString("sensor", "missing").apply()
            stopTracking()
            return START_NOT_STICKY
        }
        prefs.edit()
            .putBoolean("tracking", true)
            .putString("sensor", if (usingCounter) "counter" else "detector")
            .apply()
        return START_STICKY
    }

    private fun startAsForeground() {
        if (foregroundStarted) return
        val manager = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, WearStrings.localize(this, "FITCLOCK Watch tracking"), NotificationManager.IMPORTANCE_LOW)
            )
        }
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setContentTitle(WearStrings.localize(this, "FITCLOCK Watch"))
            .setContentText(WearStrings.localize(this, "Counting steps and syncing minute totals to your phone."))
            .setOngoing(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
        foregroundStarted = true
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.values.isEmpty()) return
        val now = System.currentTimeMillis()
        val minuteEpoch = now / 60_000L
        val date = LocalDate.now().toString()
        val previous = loadSnapshot()
        val update = if (usingCounter && event.sensor.type == Sensor.TYPE_STEP_COUNTER) {
            WearStepCounterLogic.fromCounter(
                previous,
                date,
                event.values[0].toLong().coerceAtLeast(0L),
                minuteEpoch,
                now
            )
        } else if (!usingCounter && event.sensor.type == Sensor.TYPE_STEP_DETECTOR && event.values[0] > 0f) {
            WearStepCounterLogic.addDetectorStep(previous, date, minuteEpoch, now)
        } else {
            return
        }
        persist(update.snapshot)
        if (update.addedSteps > 0L && update.snapshot.minuteSteps > 0) {
            sendMinute(update.snapshot, now)
        }
    }

    private fun loadSnapshot(): WearStepSnapshot? {
        val date = prefs.getString("date", "") ?: ""
        if (date.isBlank()) return null
        return WearStepSnapshot(
            date = date,
            rawCounter = prefs.getLong("raw_counter", 0L),
            dailySteps = prefs.getLong("daily_steps", 0L),
            minuteEpoch = prefs.getLong("minute_epoch", 0L),
            minuteSteps = prefs.getInt("minute_steps", 0),
            lastSampleAtMs = prefs.getLong("last_sample_at_ms", 0L)
        )
    }

    private fun persist(snapshot: WearStepSnapshot) {
        prefs.edit()
            .putString("date", snapshot.date)
            .putLong("raw_counter", snapshot.rawCounter)
            .putLong("daily_steps", snapshot.dailySteps)
            .putLong("minute_epoch", snapshot.minuteEpoch)
            .putInt("minute_steps", snapshot.minuteSteps)
            .putLong("last_sample_at_ms", snapshot.lastSampleAtMs)
            .apply()
    }

    private fun sendMinute(snapshot: WearStepSnapshot, nowMs: Long) {
        try {
            val request = PutDataMapRequest.create(WearStepDataProtocol.pathForMinute(snapshot.minuteEpoch)).apply {
                dataMap.putLong(WearStepDataProtocol.KEY_MINUTE_EPOCH, snapshot.minuteEpoch)
                dataMap.putInt(WearStepDataProtocol.KEY_STEPS, snapshot.minuteSteps)
                dataMap.putLong(WearStepDataProtocol.KEY_UPDATED_AT, nowMs)
                dataMap.putInt(WearStepDataProtocol.KEY_SCHEMA, WearStepDataProtocol.SCHEMA_VERSION)
            }.asPutDataRequest().setUrgent()
            Wearable.getDataClient(this).putDataItem(request)
                .addOnSuccessListener {
                    prefs.edit().putLong("last_successful_sync_ms", System.currentTimeMillis()).apply()
                }
                .addOnFailureListener {
                    prefs.edit().putString("sync_status", "pending").apply()
                }
        } catch (_: Exception) {
            prefs.edit().putString("sync_status", "unavailable").apply()
        }
    }

    private fun stopTracking() {
        if (::sensorManager.isInitialized) sensorManager.unregisterListener(this)
        selectedSensor = null
        foregroundStarted = false
        prefs.edit().putBoolean("tracking", false).apply()
        if (Build.VERSION.SDK_INT >= 24) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
        stopSelf()
    }

    override fun onDestroy() {
        if (::sensorManager.isInitialized) sensorManager.unregisterListener(this)
        prefs.edit().putBoolean("tracking", false).apply()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    companion object {
        const val PREFS_NAME = "fitclock_wear_steps"
        const val ACTION_START = "com.avinash.chronos.wear.START_STEP_TRACKING"
        const val ACTION_STOP = "com.avinash.chronos.wear.STOP_STEP_TRACKING"
        private const val CHANNEL_ID = "fitclock_watch_tracking"
        private const val NOTIFICATION_ID = 9301
    }
}
