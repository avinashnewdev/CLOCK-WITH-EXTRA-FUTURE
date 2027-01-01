package com.avinash.chronos.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.Ringtone
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import com.avinash.chronos.data.LocalStore
import com.avinash.chronos.localization.localizeChronosText

class AlarmRingService : Service() {
    private var ringtone: Ringtone? = null
    private var generatedPlayer: MediaPlayer? = null
    private var toneGenerator: ToneGenerator? = null
    private var toneRunner: Runnable? = null
    private var fadeRunner: Runnable? = null
    private var soundStopper: Runnable? = null
    private val handler = Handler(Looper.getMainLooper())
    private var vibrator: Vibrator? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        stopFeedback()
        val id = intent?.getLongExtra(AlarmScheduler.EXTRA_ID, 0L) ?: 0L
        val label = intent?.getStringExtra(AlarmScheduler.EXTRA_LABEL) ?: "Alarm"
        val snooze = intent?.getIntExtra("snooze", 5) ?: 5
        val isTimer = intent?.hasExtra("timer_tone") == true
        val isAlarm = intent?.hasExtra("alarm_tone") == true
        val challenge = if (isAlarm) intent?.getStringExtra("alarm_challenge") ?: "none" else "none"
        val emergencyMessage = if (isAlarm) intent?.getStringExtra("emergency_message").orEmpty() else ""
        val emergencyContact = if (isAlarm) intent?.getStringExtra("emergency_contact").orEmpty() else ""
        val notification = buildNotification(
            id, label, snooze, allowSnooze = !isTimer,
            challenge = challenge, emergencyMessage = emergencyMessage, emergencyContact = emergencyContact
        )
        if (Build.VERSION.SDK_INT >= 29) startForeground(
            NOTIFICATION_ID, notification,
            android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
        ) else startForeground(NOTIFICATION_ID, notification)

        if (isTimer) {
            val tone = intent?.getStringExtra("timer_tone")?.let { selected ->
                if (selected == "def") LocalStore.getString(this, "defaultTimerTone", "chime") else selected
            } ?: "chime"
            val customUri = intent?.getStringExtra("timer_custom_audio").orEmpty()
            startAlarmFeedback(
                tone = tone,
                customUri = customUri,
                volume = intent?.getIntExtra("timer_volume", 50) ?: 50,
                fadeSeconds = 0,
                vibrate = intent?.getBooleanExtra("timer_vibration", true) ?: true,
                vibrationPattern = "pulse",
                durationMillis = (intent?.getIntExtra("timer_sound_duration", 30) ?: 30).let {
                    if (it <= 0) 0L else it.coerceIn(1, 3600) * 1000L
                }
            )
        } else if (isAlarm) {
            val tone = intent?.getStringExtra("alarm_tone") ?: "chime"
            val customUri = intent?.getStringExtra("alarm_custom_audio").orEmpty()
            val volume = intent?.getIntExtra("alarm_volume", 40) ?: 40
            val fadeSeconds = intent?.getIntExtra("alarm_fade", 30) ?: 30
            val vibration = intent?.getBooleanExtra("alarm_vibration", true) ?: true
            val vibrationPattern = intent?.getStringExtra("alarm_vibration_pattern") ?: "short"
            val autoStop = intent?.getIntExtra("alarm_auto_stop", 10) ?: 10
            startAlarmFeedback(
                tone, customUri, volume, fadeSeconds, vibration, vibrationPattern,
                autoStop.coerceIn(5, 15) * 60_000L
            )
        } else {
            startAlarmFeedback("system", "", 60, 0, true, "short", 10 * 60_000L)
        }
        return START_NOT_STICKY
    }

    private fun startAlarmFeedback(
        tone: String,
        customUri: String,
        volume: Int,
        fadeSeconds: Int,
        vibrate: Boolean,
        vibrationPattern: String,
        durationMillis: Long
    ) {
        when {
            GeneratedAlarmTunes.isGenerated(tone) -> startGeneratedTune(tone, volume, fadeSeconds)
            tone == "custom" && customUri.isNotBlank() -> startCustomRingtone(Uri.parse(customUri), volume, fadeSeconds)
            tone == "system" -> {
                val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                startCustomRingtone(uri, volume, fadeSeconds)
            }
            else -> startGeneratedFeedback(tone, volume, fadeSeconds)
        }
        if (vibrate) startVibration(vibrationPattern)
        scheduleSoundStop(durationMillis)
    }

    private fun startCustomRingtone(uri: Uri?, volume: Int, fadeSeconds: Int) {
        try {
            val soundUri = uri ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ringtone = RingtoneManager.getRingtone(this, soundUri)
            ringtone?.let { ring ->
                if (Build.VERSION.SDK_INT >= 28) {
                    ring.isLooping = true
                    ring.volume = if (fadeSeconds > 0) 0f else volume.coerceIn(10, 100) / 100f
                }
                ring.play()
                if (fadeSeconds > 0 && Build.VERSION.SDK_INT >= 28) {
                    val startedAt = System.currentTimeMillis()
                    val fade = object : Runnable {
                        override fun run() {
                            val elapsed = System.currentTimeMillis() - startedAt
                            val fraction = (elapsed.toFloat() / (fadeSeconds * 1000L)).coerceIn(0f, 1f)
                            ring.volume = (volume.coerceIn(10, 100) / 100f) * fraction
                            if (fraction < 1f && ring.isPlaying) handler.postDelayed(this, 250L)
                        }
                    }
                    fadeRunner = fade
                    fade.run()
                }
            }
        } catch (_: Exception) {
            startGeneratedFeedback("chime", volume, fadeSeconds)
        }
    }

    private fun startGeneratedFeedback(
        tone: String,
        volume: Int,
        fadeSeconds: Int
    ) {
        ringtone?.stop()
        ringtone = null
        stopToneLoop()
        val patterns = when (tone.lowercase()) {
            "beep" -> listOf(ToneGenerator.TONE_PROP_BEEP)
            "pulse" -> listOf(ToneGenerator.TONE_PROP_PROMPT, ToneGenerator.TONE_PROP_PROMPT)
            "rise" -> listOf(
                ToneGenerator.TONE_DTMF_1, ToneGenerator.TONE_DTMF_3,
                ToneGenerator.TONE_DTMF_5, ToneGenerator.TONE_DTMF_7
            )
            else -> listOf(
                ToneGenerator.TONE_PROP_ACK,
                ToneGenerator.TONE_PROP_BEEP2,
                ToneGenerator.TONE_PROP_ACK
            )
        }
        val startedAt = System.currentTimeMillis()
        var index = 0
        val runner = object : Runnable {
            override fun run() {
                val elapsed = System.currentTimeMillis() - startedAt
                val fraction = if (fadeSeconds <= 0) 1f else
                    (elapsed.toFloat() / (fadeSeconds * 1000L)).coerceIn(0.12f, 1f)
                val currentVolume = (volume.coerceIn(10, 100) * fraction).toInt().coerceIn(1, 100)
                try {
                    toneGenerator?.release()
                    toneGenerator = ToneGenerator(AudioManager.STREAM_ALARM, currentVolume)
                    toneGenerator?.startTone(patterns[index % patterns.size], 360)
                } catch (_: Exception) { }
                index++
                toneRunner = this
                handler.postDelayed(this, 520L)
            }
        }
        toneRunner = runner
        runner.run()
    }

    private fun startGeneratedTune(tuneId: String, volume: Int, fadeSeconds: Int) {
        ringtone?.stop()
        ringtone = null
        stopToneLoop()
        val file = GeneratedAlarmTunes.fileFor(this, tuneId)
        val next = MediaPlayer()
        generatedPlayer = next
        try {
            next.setAudioAttributes(
                android.media.AudioAttributes.Builder()
                    .setUsage(android.media.AudioAttributes.USAGE_ALARM)
                    .setContentType(android.media.AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            next.setDataSource(file.absolutePath)
            next.isLooping = true
            next.setOnPreparedListener { prepared ->
                if (generatedPlayer !== prepared) {
                    runCatching { prepared.release() }
                    return@setOnPreparedListener
                }
                val maximum = volume.coerceIn(10, 100) / 100f
                prepared.setVolume(if (fadeSeconds > 0) 0f else maximum, if (fadeSeconds > 0) 0f else maximum)
                prepared.start()
                if (fadeSeconds > 0) {
                    val startedAt = System.currentTimeMillis()
                    val fade = object : Runnable {
                        override fun run() {
                            if (generatedPlayer !== prepared || !prepared.isPlaying) return
                            val elapsed = System.currentTimeMillis() - startedAt
                            val fraction = (elapsed.toFloat() / (fadeSeconds * 1000L)).coerceIn(0f, 1f)
                            val value = maximum * fraction
                            prepared.setVolume(value, value)
                            if (fraction < 1f) handler.postDelayed(this, 250L)
                        }
                    }
                    fadeRunner = fade
                    fade.run()
                }
            }
            next.setOnErrorListener { failed, _, _ ->
                if (generatedPlayer === failed) {
                    generatedPlayer = null
                    runCatching { failed.release() }
                }
                true
            }
            next.prepareAsync()
        } catch (error: Exception) {
            if (generatedPlayer === next) generatedPlayer = null
            runCatching { next.release() }
            android.util.Log.e("FitClockAudio", "Generated tune could not start: $tuneId", error)
            startGeneratedFeedback("chime", volume, 0)
        }
    }

    private fun startVibration(pattern: String) {
        try {
            val deviceVibrator = if (Build.VERSION.SDK_INT >= 31) {
                getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            vibrator = deviceVibrator
            val timings = when (pattern) {
                "long" -> longArrayOf(0, 900, 250, 900, 600)
                "pulse" -> longArrayOf(0, 120, 100, 120, 500, 120, 100, 120, 600)
                "heart" -> longArrayOf(0, 100, 80, 220, 500, 100, 80, 220, 600)
                else -> longArrayOf(0, 250, 500, 250, 700)
            }
            if (deviceVibrator?.hasVibrator() == true && Build.VERSION.SDK_INT >= 26) {
                deviceVibrator.vibrate(VibrationEffect.createWaveform(timings, 0))
            }
        } catch (_: Exception) { }
    }

    private fun scheduleSoundStop(durationMillis: Long) {
        if (durationMillis <= 0L) return
        val stopper = Runnable { stopFeedback() }
        soundStopper = stopper
        handler.postDelayed(stopper, durationMillis)
    }

    private fun stopToneLoop() {
        toneRunner?.let(handler::removeCallbacks)
        toneRunner = null
        try { toneGenerator?.stopTone() } catch (_: Exception) { }
        try { toneGenerator?.release() } catch (_: Exception) { }
        toneGenerator = null
    }

    private fun stopFeedback() {
        fadeRunner?.let(handler::removeCallbacks)
        fadeRunner = null
        soundStopper?.let(handler::removeCallbacks)
        soundStopper = null
        ringtone?.stop()
        ringtone = null
        val activeGeneratedPlayer = generatedPlayer
        generatedPlayer = null
        if (activeGeneratedPlayer != null) {
            runCatching { if (activeGeneratedPlayer.isPlaying) activeGeneratedPlayer.stop() }
            runCatching { activeGeneratedPlayer.reset() }
            runCatching { activeGeneratedPlayer.release() }
        }
        stopToneLoop()
        try { vibrator?.cancel() } catch (_: Exception) { }
        vibrator = null
    }

    private fun buildNotification(
        id: Long,
        label: String,
        snooze: Int,
        allowSnooze: Boolean,
        challenge: String,
        emergencyMessage: String,
        emergencyContact: String
    ): Notification {
        val screen = PendingIntent.getActivity(
            this, 11,
            Intent(this, RingingActivity::class.java)
                .putExtra(AlarmScheduler.EXTRA_ID, id)
                .putExtra(AlarmScheduler.EXTRA_LABEL, label)
                .putExtra("snooze", snooze)
                .putExtra("timer", !allowSnooze)
                .putExtra("challenge", challenge)
                .putExtra("emergency_message", emergencyMessage)
                .putExtra("emergency_contact", emergencyContact),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stop = PendingIntent.getBroadcast(
            this, 12,
            Intent(this, AlarmActionReceiver::class.java).setAction(AlarmActionReceiver.ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val snoozeIntent = PendingIntent.getBroadcast(
            this, 13,
            Intent(this, AlarmActionReceiver::class.java).setAction(AlarmActionReceiver.ACTION_SNOOZE)
                .putExtra(AlarmScheduler.EXTRA_ID, id).putExtra("snooze", snooze),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("FITCLOCK")
            .setContentText(label)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setOngoing(true)
            .setAutoCancel(false)
            .setFullScreenIntent(screen, true)
            .apply {
                if (allowSnooze) addAction(android.R.drawable.ic_media_pause, localizeChronosText(this@AlarmRingService, "Snooze"), snoozeIntent)
                if (challenge == "none") addAction(android.R.drawable.ic_menu_close_clear_cancel, localizeChronosText(this@AlarmRingService, "Stop"), stop)
            }
            .build()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(CHANNEL_ID, localizeChronosText(this@AlarmRingService, "Alarms"), NotificationManager.IMPORTANCE_HIGH).apply {
                    description = localizeChronosText(this@AlarmRingService, "Scheduled FITCLOCK alarms and timers")
                    setSound(null, null)
                    lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                }
            )
        }
    }

    override fun onDestroy() {
        stopFeedback()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val CHANNEL_ID = "chronos_alarm"
        const val NOTIFICATION_ID = 7101
        fun stop(context: Context) {
            context.stopService(Intent(context, AlarmRingService::class.java))
        }
    }
}
