package com.avinash.chronos.wear

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class WearMainActivity : Activity() {
    private lateinit var statusView: TextView
    private lateinit var stepsView: TextView
    private lateinit var syncView: TextView
    private val handler = Handler(Looper.getMainLooper())
    private val refresh = object : Runnable {
        override fun run() {
            refreshStatus()
            handler.postDelayed(this, 1_000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(18, 24, 18, 24)
        }
        val title = TextView(this).apply {
            text = "FITCLOCK"
            textSize = 19f
            gravity = Gravity.CENTER
        }
        stepsView = TextView(this).apply {
            textSize = 30f
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 12)
        }
        statusView = TextView(this).apply {
            textSize = 12f
            gravity = Gravity.CENTER
        }
        syncView = TextView(this).apply {
            textSize = 10f
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 8)
        }
        val start = Button(this).apply {
            text = WearStrings.localize(this@WearMainActivity, "Start tracking")
            setOnClickListener { requestTracking() }
        }
        val stop = Button(this).apply {
            text = WearStrings.localize(this@WearMainActivity, "Stop tracking")
            setOnClickListener {
                stopService(Intent(this@WearMainActivity, WearStepTrackingService::class.java)
                    .setAction(WearStepTrackingService.ACTION_STOP))
                refreshStatus()
            }
        }
        root.addView(title)
        root.addView(stepsView, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        root.addView(statusView)
        root.addView(syncView)
        root.addView(start)
        root.addView(stop)
        setContentView(root)
        refreshStatus()
    }

    override fun onResume() {
        super.onResume()
        handler.post(refresh)
    }

    override fun onPause() {
        handler.removeCallbacks(refresh)
        super.onPause()
    }

    private fun requestTracking() {
        val missing = buildList {
            if (Build.VERSION.SDK_INT >= 29 &&
                checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED
            ) add(Manifest.permission.ACTIVITY_RECOGNITION)
            if (Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) add(Manifest.permission.POST_NOTIFICATIONS)
        }
        if (missing.isNotEmpty()) {
            requestPermissions(missing.toTypedArray(), REQUEST_PERMISSIONS)
        } else {
            startTrackingService()
        }
    }

    @Suppress("DEPRECATION")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_PERMISSIONS) {
            val activityGranted = Build.VERSION.SDK_INT < 29 ||
                checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED
            val notificationsGranted = Build.VERSION.SDK_INT < 33 ||
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            if (activityGranted && notificationsGranted) {
                startTrackingService()
            } else {
                statusView.text = WearStrings.localize(this@WearMainActivity, "Allow Activity recognition and notifications to track.")
            }
        }
    }

    private fun startTrackingService() {
        val intent = Intent(this, WearStepTrackingService::class.java)
            .setAction(WearStepTrackingService.ACTION_START)
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(intent) else startService(intent)
        refreshStatus()
    }

    private fun refreshStatus() {
        val prefs = getSharedPreferences(WearStepTrackingService.PREFS_NAME, MODE_PRIVATE)
        val date = java.time.LocalDate.now().toString()
        val steps = if (prefs.getString("date", "") == date) prefs.getLong("daily_steps", 0L) else 0L
        val active = prefs.getBoolean("tracking", false)
        val sensor = prefs.getString("sensor", "")
        val lastSync = prefs.getLong("last_successful_sync_ms", 0L)
        stepsView.text = steps.toString()
        statusView.text = when {
            !active && sensor == "missing" -> WearStrings.localize(this, "No step sensor on this watch.")
            active -> "${WearStrings.localize(this, "Step tracking active")} · ${if (sensor == "detector") "detector" else "counter"}"
            else -> WearStrings.localize(this, "Step tracking is off.")
        }
        syncView.text = if (lastSync > 0L) {
            WearStrings.localize(this, "Last phone sync:") + " " + java.text.DateFormat.getTimeInstance().format(java.util.Date(lastSync))
        } else {
            WearStrings.localize(this, "Phone sync will appear when connected.")
        }
    }

    companion object {
        private const val REQUEST_PERMISSIONS = 9401
    }
}
