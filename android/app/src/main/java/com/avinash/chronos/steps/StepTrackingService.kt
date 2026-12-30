package com.avinash.chronos.steps

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.avinash.chronos.data.LocalStore
import java.time.LocalDate

/** Runs only after the user enables step tracking and grants Activity Recognition. */
class StepTrackingService : Service(), SensorEventListener {
    private lateinit var sensorManager: SensorManager
    private var counter: Sensor? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
        val notification = NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentTitle("Chronos step tracking is on")
            .setContentText("Your daily steps are counted on this device.")
            .setOngoing(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(NOTIFICATION_ID, notification,
                android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH)
        } else startForeground(NOTIFICATION_ID, notification)

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        counter = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        counter?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL) }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            sensorManager.unregisterListener(this)
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_STEP_COUNTER || event.values.isEmpty()) return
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
        if (previousRaw < 0L || raw > previousRaw) {
            LocalStore.putLong(this, "lastStepAtMs", System.currentTimeMillis())
        }
        LocalStore.putLong(this, KEY_DAILY, daily)
        LocalStore.putLong(this, KEY_RAW, raw)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        if (::sensorManager.isInitialized) sensorManager.unregisterListener(this)
        super.onDestroy()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(CHANNEL, "Step tracking", NotificationManager.IMPORTANCE_LOW)
            )
        }
    }

    companion object {
        const val ACTION_STOP = "com.avinash.chronos.STOP_STEP_TRACKING"
        const val CHANNEL = "chronos_steps"
        const val NOTIFICATION_ID = 7201
        const val KEY_DATE = "step_date"
        const val KEY_RAW = "step_last_raw"
        const val KEY_DAILY = "step_daily_total"
    }
}
