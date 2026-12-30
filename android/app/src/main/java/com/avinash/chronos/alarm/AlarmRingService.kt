package com.avinash.chronos.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.Ringtone
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import com.avinash.chronos.R

class AlarmRingService : Service() {
    private var ringtone: Ringtone? = null
    private var toneGenerator: ToneGenerator? = null
    private var timerToneRunner: Runnable? = null
    private var timerSoundStopper: Runnable? = null
    private val feedbackHandler = Handler(Looper.getMainLooper())
    private var vibrator: Vibrator? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val id = intent?.getLongExtra(AlarmScheduler.EXTRA_ID, 0L) ?: 0L
        val label = intent?.getStringExtra(AlarmScheduler.EXTRA_LABEL) ?: "Alarm"
        val snooze = intent?.getIntExtra("snooze", 5) ?: 5
        val isTimer = intent?.hasExtra("timer_tone") == true
        val notification = buildNotification(id, label, snooze, allowSnooze = !isTimer)
        if (Build.VERSION.SDK_INT >= 29) startForeground(NOTIFICATION_ID, notification,
            android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        else startForeground(NOTIFICATION_ID, notification)

        if (intent?.hasExtra("timer_tone") == true) {
            startTimerFeedback(
                tone = intent.getStringExtra("timer_tone")?.let { selected ->
                    if (selected == "def") com.avinash.chronos.data.LocalStore.getString(this, "defaultTimerTone", "chime") else selected
                } ?: "chime",
                volume = intent.getIntExtra("timer_volume", 50),
                vibrate = intent.getBooleanExtra("timer_vibration", true),
                durationSeconds = intent.getIntExtra("timer_sound_duration", 30)
            )
        } else {
            startAlarmRingtone()
        }
        return START_STICKY
    }

    private fun startAlarmRingtone() {
        stopTimerFeedback()
        try {
            if (ringtone == null) {
                val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                ringtone = RingtoneManager.getRingtone(this, uri)
                if (Build.VERSION.SDK_INT >= 28) ringtone?.isLooping = true
                ringtone?.play()
            }
        } catch (_: Exception) { }
    }

    private fun startTimerFeedback(tone: String, volume: Int, vibrate: Boolean, durationSeconds: Int) {
        ringtone?.stop()
        ringtone = null
        stopTimerFeedback()
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_ALARM, volume.coerceIn(0, 100))
            val pattern = when (tone.lowercase()) {
                "beep" -> listOf(ToneGenerator.TONE_PROP_BEEP)
                "pulse" -> listOf(ToneGenerator.TONE_PROP_PROMPT)
                "rise" -> listOf(
                    ToneGenerator.TONE_DTMF_1,
                    ToneGenerator.TONE_DTMF_3,
                    ToneGenerator.TONE_DTMF_5,
                    ToneGenerator.TONE_DTMF_7
                )
                else -> listOf(
                    ToneGenerator.TONE_PROP_ACK,
                    ToneGenerator.TONE_PROP_BEEP2,
                    ToneGenerator.TONE_PROP_ACK
                )
            }
            var step = 0
            val runner = object : Runnable {
                override fun run() {
                    val generator = toneGenerator ?: return
                    generator.startTone(pattern[step % pattern.size], 320)
                    step++
                    timerToneRunner = this
                    feedbackHandler.postDelayed(this, 520L)
                }
            }
            timerToneRunner = runner
            runner.run()
        } catch (_: Exception) {
            startAlarmRingtone()
        }

        if (vibrate) startTimerVibration()
        if (durationSeconds > 0) {
            val stopper = Runnable { stopTimerFeedback() }
            timerSoundStopper = stopper
            feedbackHandler.postDelayed(stopper, durationSeconds.coerceIn(1, 3600) * 1000L)
        }
    }

    private fun startTimerVibration() {
        try {
            val deviceVibrator = if (Build.VERSION.SDK_INT >= 31) {
                getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            vibrator = deviceVibrator
            if (deviceVibrator?.hasVibrator() == true && Build.VERSION.SDK_INT >= 26) {
                deviceVibrator.vibrate(
                    VibrationEffect.createWaveform(longArrayOf(0L, 280L, 180L, 280L, 650L), 0)
                )
            }
        } catch (_: Exception) { }
    }

    private fun stopTimerFeedback() {
        timerToneRunner?.let(feedbackHandler::removeCallbacks)
        timerToneRunner = null
        timerSoundStopper?.let(feedbackHandler::removeCallbacks)
        timerSoundStopper = null
        try { toneGenerator?.stopTone() } catch (_: Exception) { }
        try { toneGenerator?.release() } catch (_: Exception) { }
        toneGenerator = null
        try { vibrator?.cancel() } catch (_: Exception) { }
        vibrator = null
    }

    private fun buildNotification(id: Long, label: String, snooze: Int, allowSnooze: Boolean): Notification {
        val screen = PendingIntent.getActivity(this, 11,
            Intent(this, RingingActivity::class.java).putExtra(AlarmScheduler.EXTRA_ID, id)
                .putExtra(AlarmScheduler.EXTRA_LABEL, label).putExtra("snooze", snooze)
                .putExtra("timer", !allowSnooze),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val stop = PendingIntent.getBroadcast(this, 12,
            Intent(this, AlarmActionReceiver::class.java).setAction(AlarmActionReceiver.ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val snoozeIntent = PendingIntent.getBroadcast(this, 13,
            Intent(this, AlarmActionReceiver::class.java).setAction(AlarmActionReceiver.ACTION_SNOOZE)
                .putExtra(AlarmScheduler.EXTRA_ID, id).putExtra("snooze", snooze),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("FITCLOCK")
            .setContentText(label)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setOngoing(true)
            .setAutoCancel(false)
            .setFullScreenIntent(screen, true)
            .apply { if (allowSnooze) addAction(android.R.drawable.ic_media_pause, "Snooze", snoozeIntent) }
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Stop", stop)
            .build()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(NotificationChannel(CHANNEL_ID, "Alarms", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Scheduled FITCLOCK alarms and timers"
                setSound(null, null)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            })
        }
    }

    override fun onDestroy() {
        ringtone?.stop()
        ringtone = null
        stopTimerFeedback()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val CHANNEL_ID = "chronos_alarm"
        const val NOTIFICATION_ID = 7101
        fun stop(context: Context) { context.stopService(Intent(context, AlarmRingService::class.java)) }
    }
}
