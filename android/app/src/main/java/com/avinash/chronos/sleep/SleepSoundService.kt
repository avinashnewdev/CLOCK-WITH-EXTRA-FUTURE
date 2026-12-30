package com.avinash.chronos.sleep

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import com.avinash.chronos.localization.localizeChronosText
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import kotlin.random.Random

class SleepSoundService : Service() {
    private var track: AudioTrack? = null
    private val handler = Handler(Looper.getMainLooper())
    private var stopTask: Runnable? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopPlayback()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }
        stopPlayback()
        val kind = intent?.getStringExtra(EXTRA_KIND) ?: "white"
        val minutes = intent?.getIntExtra(EXTRA_MINUTES, 0) ?: 0
        startForeground(NOTIFICATION_ID, notification(kind))
        try {
            track = createLoop(kind)
            track?.play()
        } catch (_: Exception) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (minutes > 0) {
            val task = Runnable {
                stopPlayback()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
            stopTask = task
            handler.postDelayed(task, minutes.coerceIn(1, 240) * 60_000L)
        }
        return START_NOT_STICKY
    }

    private fun createLoop(kind: String): AudioTrack {
        val sampleRate = 48_000
        val frames = sampleRate * 4
        val samples = ShortArray(frames)
        val random = Random(System.currentTimeMillis())
        var brown = 0.0
        for (i in samples.indices) {
            val white = random.nextDouble(-1.0, 1.0)
            val value = when (kind) {
                "brown" -> {
                    brown = (brown + 0.02 * white) / 1.02
                    brown * 3.5
                }
                "rain" -> {
                    brown = (brown + 0.02 * white) / 1.02
                    val drop = if (random.nextDouble() < 0.002) random.nextDouble(-0.6, 0.6) else 0.0
                    (brown * 2.2 + drop) * 0.55
                }
                else -> white * 0.3
            }
            samples[i] = (value.coerceIn(-0.95, 0.95) * Short.MAX_VALUE * 0.3).toInt().toShort()
        }
        val audioTrack = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(samples.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        audioTrack.write(samples, 0, samples.size)
        audioTrack.setLoopPoints(0, samples.size, -1)
        audioTrack.setVolume(0.3f)
        return audioTrack
    }

    private fun notification(kind: String): Notification {
        val stopIntent = PendingIntent.getService(
            this, 62032,
            Intent(this, SleepSoundService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(localizeChronosText(this@SleepSoundService, "FITCLOCK · Sleep sound"))
            .setContentText(localizeChronosText(this@SleepSoundService, "${kind.replaceFirstChar(Char::uppercase)} noise is playing"))
            .setOngoing(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .addAction(android.R.drawable.ic_media_pause, localizeChronosText(this@SleepSoundService, "Stop"), stopIntent)
            .build()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(CHANNEL_ID, localizeChronosText(this@SleepSoundService, "Sleep sounds"), NotificationManager.IMPORTANCE_LOW).apply {
                    description = localizeChronosText(this@SleepSoundService, "Background sleep sound playback")
                    setSound(null, null)
                }
            )
        }
    }

    private fun stopPlayback() {
        stopTask?.let(handler::removeCallbacks)
        stopTask = null
        try { track?.pause() } catch (_: Exception) { }
        try { track?.flush() } catch (_: Exception) { }
        try { track?.stop() } catch (_: Exception) { }
        try { track?.release() } catch (_: Exception) { }
        track = null
    }

    override fun onDestroy() {
        stopPlayback()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_STOP = "com.avinash.chronos.SLEEP_SOUND_STOP"
        const val EXTRA_KIND = "sleep_sound_kind"
        const val EXTRA_MINUTES = "sleep_sound_minutes"
        const val CHANNEL_ID = "fitclock_sleep_sounds"
        const val NOTIFICATION_ID = 62032

        fun stop(context: Context) {
            context.startService(Intent(context, SleepSoundService::class.java).setAction(ACTION_STOP))
        }
    }
}
