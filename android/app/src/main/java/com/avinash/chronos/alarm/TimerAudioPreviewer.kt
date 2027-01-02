package com.avinash.chronos.alarm

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Handler
import android.os.Looper
import java.io.File

/** Foreground-only preview for user-selected audio and original generated FitClock tunes. */
object TimerAudioPreviewer {
    private val handler = Handler(Looper.getMainLooper())
    private var player: MediaPlayer? = null
    private var stopTask: Runnable? = null

    fun play(context: Context, uriValue: String, volume: Int, onError: () -> Unit = {}) {
        stop()
        if (uriValue.isBlank()) {
            onError()
            return
        }
        playSource(
            context = context,
            volume = volume,
            looping = false,
            onError = onError
        ) { next -> next.setDataSource(context, Uri.parse(uriValue)) }
    }

    /** The ten-second generated tune loops for a full twenty-second preview. */
    fun playGenerated(context: Context, tuneId: String, volume: Int, onError: () -> Unit = {}) {
        stop()
        val file = runCatching { GeneratedAlarmTunes.fileFor(context, tuneId) }.getOrElse {
            onError()
            return
        }
        playSource(
            context = context,
            volume = volume,
            looping = true,
            onError = onError
        ) { next -> next.setDataSource(file.absolutePath) }
    }

    private fun playSource(
        context: Context,
        volume: Int,
        looping: Boolean,
        onError: () -> Unit,
        setDataSource: (MediaPlayer) -> Unit
    ) {
        val next = MediaPlayer()
        player = next
        try {
            next.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            setDataSource(next)
            next.isLooping = looping
            val safeVolume = volume.coerceIn(10, 100) / 100f
            next.setOnPreparedListener { prepared ->
                if (player !== prepared) {
                    runCatching { prepared.release() }
                    return@setOnPreparedListener
                }
                prepared.setVolume(safeVolume, safeVolume)
                prepared.start()
                val timeout = Runnable { stop() }
                stopTask = timeout
                handler.postDelayed(timeout, PREVIEW_DURATION_MS)
            }
            next.setOnCompletionListener { completed ->
                if (player === completed) stop()
            }
            next.setOnErrorListener { failed, _, _ ->
                if (player === failed) stop()
                onError()
                true
            }
            next.prepareAsync()
        } catch (_: Exception) {
            if (player === next) stop() else runCatching { next.release() }
            onError()
        }
    }

    fun stop() {
        stopTask?.let(handler::removeCallbacks)
        stopTask = null
        val old = player
        player = null
        if (old != null) {
            runCatching { if (old.isPlaying) old.stop() }
            runCatching { old.reset() }
            runCatching { old.release() }
        }
    }

    private const val PREVIEW_DURATION_MS = 20_000L
}
