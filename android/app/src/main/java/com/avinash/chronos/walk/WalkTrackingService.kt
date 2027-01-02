package com.avinash.chronos.walk

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.avinash.chronos.MainActivity
import com.avinash.chronos.data.CoreLogic
import com.avinash.chronos.data.AccelerometerStepDetector
import com.avinash.chronos.data.LocalStore
import com.avinash.chronos.data.WalkHistoryItem
import com.avinash.chronos.data.WalkRoutePoint
import com.avinash.chronos.data.WalkSessionSnapshot

class WalkTrackingService : Service(), LocationListener, SensorEventListener {
    private lateinit var locationManager: LocationManager
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var sensorManager: SensorManager
    private val fusedLocationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            result.locations.sortedBy { it.elapsedRealtimeNanos }.forEach { onLocationChanged(it) }
        }
    }
    private var previousLocation: Location? = null
    private var currentDistance = 0.0
    private var currentSteps = 0L
    private var segmentStartElapsed = 0L
    private var accumulatedElapsed = 0L
    private var startedAtMs = 0L
    private val routePoints = mutableListOf<WalkRoutePoint>()
    private val accelerometerStepDetector = AccelerometerStepDetector()
    private var accelerometerFallbackActive = false
    private var lastRoutePointElapsedMs = 0L

    override fun onCreate() {
        super.onCreate()
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> startSession()
            ACTION_PAUSE -> pauseSession()
            ACTION_RESUME -> resumeSession()
            ACTION_FINISH -> finishSession()
            else -> {
                if (LocalStore.walkSnapshot(this).active) resumeSession()
                else stopSelf()
            }
        }
        return START_STICKY
    }

    private fun startSession() {
        val notification = buildNotification("GPS walking session is active")
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(NOTIFICATION_ID, notification,
                android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION)
        } else startForeground(NOTIFICATION_ID, notification)

        val nowElapsed = android.os.SystemClock.elapsedRealtime()
        startedAtMs = System.currentTimeMillis()
        segmentStartElapsed = nowElapsed
        accumulatedElapsed = 0L
        currentDistance = 0.0
        currentSteps = 0L
        previousLocation = null
        routePoints.clear()
        accelerometerStepDetector.reset()
        accelerometerFallbackActive = false
        lastRoutePointElapsedMs = 0L
        LocalStore.saveWalkRoute(this, emptyList())
        LocalStore.saveWalkSnapshot(
            this,
            WalkSessionSnapshot(true, false, startedAtMs, 0L, 0.0, 0L),
            segmentStartElapsed
        )
        startSensors()
        requestGps()
    }

    private fun pauseSession() {
        val snapshot = LocalStore.walkSnapshot(this)
        if (!snapshot.active || snapshot.paused) return
        accumulatedElapsed = snapshot.elapsedMs
        segmentStartElapsed = 0L
        stopSensors()
        previousLocation = null
        LocalStore.saveWalkSnapshot(
            this,
            snapshot.copy(paused = true, elapsedMs = accumulatedElapsed),
            0L
        )
        updateNotification("Walking paused · GPS stopped")
    }

    private fun resumeSession() {
        val snapshot = LocalStore.walkSnapshot(this)
        if (!snapshot.active) {
            stopSelf()
            return
        }
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(NOTIFICATION_ID, buildNotification("GPS walking session is active"),
                android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION)
        } else startForeground(NOTIFICATION_ID, buildNotification("GPS walking session is active"))
        startedAtMs = snapshot.startedAtMs
        accumulatedElapsed = snapshot.elapsedMs
        currentDistance = snapshot.distanceMeters
        currentSteps = snapshot.steps
        routePoints.clear()
        routePoints.addAll(snapshot.routePoints)
        lastRoutePointElapsedMs = android.os.SystemClock.elapsedRealtime()
        segmentStartElapsed = android.os.SystemClock.elapsedRealtime()
        LocalStore.saveWalkSnapshot(this, snapshot.copy(paused = false), segmentStartElapsed)
        startSensors()
        requestGps()
    }

    private fun requestGps() {
        if (!LocalStore.getBoolean(this, "privacyGps", true)) {
            updateNotification("GPS route is disabled in Privacy settings")
            return
        }
        val fine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!fine && !coarse) {
            updateNotification("Location permission is missing")
            return
        }
        if (GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(this) == ConnectionResult.SUCCESS) {
            try {
                val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2_000L)
                    .setMinUpdateIntervalMillis(1_000L)
                    .setMinUpdateDistanceMeters(2f)
                    .setWaitForAccurateLocation(false)
                    .build()
                fusedLocationClient.requestLocationUpdates(request, fusedLocationCallback, Looper.getMainLooper())
                    .addOnFailureListener {
                        if (isSessionActivelyRecording()) requestPlatformLocation(fine)
                    }
                return
            } catch (_: Exception) {
                // Continue with LocationManager on devices without a working fused provider.
            }
        }
        requestPlatformLocation(fine)
    }

    private fun isSessionActivelyRecording(): Boolean {
        val snapshot = LocalStore.walkSnapshot(this)
        return snapshot.active && !snapshot.paused
    }

    /** Legacy GPS/network provider fallback for devices without working Google Play services. */
    private fun requestPlatformLocation(fine: Boolean) {
        try {
            val fineGranted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            val coarseGranted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            if (fine && fineGranted &&
                locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
            ) {
                if (ContextCompat.checkSelfPermission(
                        this, Manifest.permission.ACCESS_FINE_LOCATION
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    updateNotification("Fine location permission is missing")
                    return
                }
                locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER, 2_000L, 2f, this
                )
            } else {
                if (!coarseGranted && !fineGranted) {
                    updateNotification("Location permission is missing")
                    return
                }
                if (ContextCompat.checkSelfPermission(
                        this, Manifest.permission.ACCESS_COARSE_LOCATION
                    ) != PackageManager.PERMISSION_GRANTED &&
                    ContextCompat.checkSelfPermission(
                        this, Manifest.permission.ACCESS_FINE_LOCATION
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    updateNotification("Location permission was revoked")
                    return
                }
                locationManager.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER, 2_000L, 2f, this
                )
            }
        } catch (_: SecurityException) {
            updateNotification("Location permission was revoked")
        } catch (_: IllegalArgumentException) {
            updateNotification("GPS unavailable · Check location settings")
        }
    }

    private fun startSensors() {
        if (!LocalStore.getBoolean(this, "privacyMotion", true)) return
        if (Build.VERSION.SDK_INT >= 29 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED
        ) return
        val detector = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
        val detectorRegistered = detector?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        } == true
        if (!detectorRegistered) {
            val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            accelerometerFallbackActive = accelerometer?.let {
                sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
            } == true
        } else {
            accelerometerFallbackActive = false
        }
    }

    private fun stopSensors() {
        try { fusedLocationClient.removeLocationUpdates(fusedLocationCallback) } catch (_: Exception) { }
        try { locationManager.removeUpdates(this) } catch (_: Exception) { }
        try { sensorManager.unregisterListener(this) } catch (_: Exception) { }
    }

    override fun onLocationChanged(location: Location) {
        val hasElapsedRealtimeTimestamp = location.elapsedRealtimeNanos > 0L
        val fixAgeNanos = android.os.SystemClock.elapsedRealtimeNanos() - location.elapsedRealtimeNanos
        if (!CoreLogic.isAcceptableWalkLocationFix(
                hasElapsedRealtimeTimestamp,
                fixAgeNanos,
                MAX_LOCATION_FIX_AGE_NANOS,
                location.accuracy
            )
        ) return
        run {
            val previous = previousLocation
            if (previous == null) {
                appendRoutePoint(location)
                previousLocation = location
            } else {
                // Keep the last trusted fix when a GPS jump exceeds the service's 80 m spike limit.
                val rawDistance = previous.distanceTo(location)
                if (CoreLogic.isAcceptableWalkLocationFix(
                        hasElapsedRealtimeTimestamp = false,
                        fixAgeNanos = 0L,
                        maxFixAgeNanos = MAX_LOCATION_FIX_AGE_NANOS,
                        accuracyMeters = location.accuracy,
                        distanceFromPreviousMeters = rawDistance
                    )
                ) {
                    val acceptedDelta = CoreLogic.acceptedWalkDistanceDelta(
                        previous.latitude, previous.longitude,
                        location.latitude, location.longitude,
                        location.accuracy
                    )
                    if (acceptedDelta > 0.0) {
                        currentDistance += acceptedDelta
                        val elapsed = android.os.SystemClock.elapsedRealtime()
                        if (acceptedDelta >= 2.5 || elapsed - lastRoutePointElapsedMs >= ROUTE_SAMPLE_INTERVAL_MS) {
                            appendRoutePoint(location)
                        }
                    }
                    previousLocation = location
                }
            }
        }
        persistSnapshot()
        updateNotification(
            "${"%.2f".format(currentDistance / 1000.0)} km · $currentSteps steps · ${routePoints.size} route points"
        )
    }

    private fun appendRoutePoint(location: Location) {
        if (routePoints.size >= MAX_ROUTE_POINTS) {
            val compacted = routePoints.filterIndexed { index, _ -> index == 0 || index % 2 == 0 || index == routePoints.lastIndex }
            routePoints.clear()
            routePoints.addAll(compacted)
        }
        routePoints.add(
            WalkRoutePoint(
                latitude = location.latitude,
                longitude = location.longitude,
                recordedAtMs = if (location.time > 0L) location.time else System.currentTimeMillis()
            )
        )
        lastRoutePointElapsedMs = android.os.SystemClock.elapsedRealtime()
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (!LocalStore.getBoolean(this, "privacyMotion", true)) return
        val detected = when (event.sensor.type) {
            Sensor.TYPE_STEP_DETECTOR -> event.values.isNotEmpty() && event.values[0] > 0f
            Sensor.TYPE_ACCELEROMETER -> accelerometerFallbackActive && event.values.size >= 3 &&
                accelerometerStepDetector.onSample(event.values[0], event.values[1], event.values[2], event.timestamp)
            else -> false
        }
        if (detected) {
            currentSteps += 1L
            persistSnapshot()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
    override fun onProviderEnabled(provider: String) { }
    override fun onProviderDisabled(provider: String) {
        updateNotification("Location provider disabled")
    }
    @Deprecated("Deprecated by Android location callback API")
    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit

    private fun persistSnapshot() {
        val elapsed = if (segmentStartElapsed > 0L) {
            accumulatedElapsed + (android.os.SystemClock.elapsedRealtime() - segmentStartElapsed).coerceAtLeast(0L)
        } else accumulatedElapsed
        LocalStore.saveWalkSnapshot(
            this,
            WalkSessionSnapshot(true, false, startedAtMs, elapsed, currentDistance, currentSteps, routePoints.toList()),
            segmentStartElapsed
        )
    }

    private fun finishSession() {
        val snapshot = LocalStore.walkSnapshot(this)
        if (snapshot.active) {
            val now = System.currentTimeMillis()
            val item = WalkHistoryItem(
                startedAtMs = snapshot.startedAtMs,
                finishedAtMs = now,
                elapsedMs = snapshot.elapsedMs,
                distanceMeters = snapshot.distanceMeters,
                steps = snapshot.steps,
                calories = snapshot.steps * 0.04,
                routePoints = snapshot.routePoints
            )
            LocalStore.saveWalkHistory(this, listOf(item) + LocalStore.walkHistory(this))
        }
        stopSensors()
        LocalStore.saveWalkSnapshot(this, WalkSessionSnapshot())
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun buildNotification(text: String): Notification {
        val open = PendingIntent.getActivity(
            this, 7401, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val finish = PendingIntent.getService(
            this, 7402,
            Intent(this, WalkTrackingService::class.java).setAction(ACTION_FINISH),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_directions)
            .setContentTitle("FITCLOCK · Walking")
            .setContentText(text)
            .setContentIntent(open)
            .setOngoing(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Finish", finish)
            .build()
    }

    private fun updateNotification(text: String) {
        getSystemService(NotificationManager::class.java)?.notify(NOTIFICATION_ID, buildNotification(text))
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Walking session", NotificationManager.IMPORTANCE_LOW).apply {
                    description = "Background GPS walking session tracking"
                    setSound(null, null)
                }
            )
        }
    }

    override fun onDestroy() {
        stopSensors()
        accelerometerStepDetector.reset()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_START = "com.avinash.chronos.walk.START"
        const val ACTION_PAUSE = "com.avinash.chronos.walk.PAUSE"
        const val ACTION_RESUME = "com.avinash.chronos.walk.RESUME"
        const val ACTION_FINISH = "com.avinash.chronos.walk.FINISH"
        const val CHANNEL_ID = "fitclock_walk"
        const val NOTIFICATION_ID = 7400
        private const val MAX_ROUTE_POINTS = 500
        private const val ROUTE_SAMPLE_INTERVAL_MS = 8_000L
        private const val MAX_LOCATION_FIX_AGE_NANOS = 15_000_000_000L
    }
}
