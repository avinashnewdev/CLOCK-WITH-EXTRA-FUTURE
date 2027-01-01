package com.avinash.chronos.alarm

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool

/** Low-latency playback of the fixed original 1.2-second FitClock tap sound. */
object TapClickSound {
    @Volatile private var soundPool: SoundPool? = null
    @Volatile private var soundId: Int = 0
    @Volatile private var loaded: Boolean = false

    @Synchronized
    fun prepare(context: Context) {
        if (soundPool != null) return
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val pool = SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(attributes)
            .build()
        soundPool = pool
        pool.setOnLoadCompleteListener { callbackPool, sample, status ->
            if (callbackPool === soundPool && sample == soundId) {
                loaded = status == 0
            }
        }
        soundId = pool.load(GeneratedAlarmTunes.tapClickFile(context).absolutePath, 1)
    }

    fun play() {
        val pool = soundPool ?: return
        val sample = soundId
        if (loaded && sample != 0) {
            pool.play(sample, 0.48f, 0.48f, 1, 0, 1.0f)
        }
    }

    @Synchronized
    fun release() {
        loaded = false
        soundId = 0
        soundPool?.release()
        soundPool = null
    }
}
