package com.avinash.chronos.alarm

import android.content.Context
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

/**
 * Deterministic original sound synthesis for FitClock.
 *
 * Each alarm tune is generated locally as mono PCM16 WAV at 44.1 kHz, exactly 10 seconds.
 * No copyrighted melodies, downloaded assets, or third-party samples are used.
 */
object GeneratedAlarmTunes {
    const val SAMPLE_RATE = 44_100
    const val DURATION_SECONDS = 10

    data class TuneSpec(
        val id: String,
        val title: String,
        val notesHz: List<Double>,
        val beatSeconds: Double,
        val character: Character
    )

    enum class Character { BELL, WALK, WAVE, PULSE, DROP, ECHO, BREEZE, STEP, CRYSTAL, SOFT }

    val tunes: List<TuneSpec> = listOf(
        TuneSpec("sunrise_bells", "Sunrise Bells", listOf(523.25, 659.25, 783.99, 1046.50, 783.99, 659.25, 880.00, 1046.50), 1.25, Character.BELL),
        TuneSpec("morning_walk", "Morning Walk", listOf(392.00, 440.00, 523.25, 659.25, 523.25, 440.00, 392.00, 523.25, 659.25, 783.99), 1.0, Character.WALK),
        TuneSpec("calm_waves", "Calm Waves", listOf(220.00, 261.63, 329.63, 261.63, 196.00), 2.0, Character.WAVE),
        TuneSpec("pulse_run", "Pulse Run", listOf(440.00, 523.25, 587.33, 659.25, 587.33, 523.25, 659.25, 783.99, 659.25, 587.33), 1.0, Character.PULSE),
        TuneSpec("glass_drops", "Glass Drops", listOf(659.25, 880.00, 1174.66, 987.77, 783.99, 1174.66, 1318.51, 987.77, 880.00, 1174.66), 1.0, Character.DROP),
        TuneSpec("night_echo", "Night Echo", listOf(196.00, 246.94, 293.66, 369.99, 293.66, 246.94, 220.00, 293.66, 246.94, 196.00), 1.0, Character.ECHO),
        TuneSpec("ocean_breeze", "Ocean Breeze", listOf(174.61, 196.00, 220.00, 261.63, 220.00), 2.0, Character.BREEZE),
        TuneSpec("quick_step", "Quick Step", listOf(440.00, 523.25, 659.25, 523.25, 440.00, 659.25, 783.99, 659.25, 523.25, 440.00), 1.0, Character.STEP),
        TuneSpec("crystal_path", "Crystal Path", listOf(523.25, 659.25, 783.99, 1046.50, 783.99, 987.77, 1174.66, 1046.50, 783.99, 659.25), 1.0, Character.CRYSTAL),
        TuneSpec("soft_landing", "Soft Landing", listOf(392.00, 349.23, 329.63, 293.66, 261.63), 2.0, Character.SOFT)
    )

    private val byId = tunes.associateBy { it.id }
    private const val WAV_HEADER_BYTES = 44
    private const val PCM_BYTES_PER_SAMPLE = 2

    fun isGenerated(id: String): Boolean = byId.containsKey(id)

    fun title(id: String): String = byId[id]?.title ?: id

    /** Generate/cache the selected sound before it is needed by an alarm receiver. */
    fun fileFor(context: Context, id: String): File {
        val spec = byId[id] ?: throw IllegalArgumentException("Unknown generated tune: $id")
        val folder = File(context.filesDir, "fitclock-generated-audio")
        if (!folder.exists() && !folder.mkdirs()) {
            throw IllegalStateException("Could not create generated audio directory.")
        }
        val output = File(folder, id + ".wav")
        val expectedLength = WAV_HEADER_BYTES + SAMPLE_RATE * DURATION_SECONDS * PCM_BYTES_PER_SAMPLE
        synchronized(this) {
            if (!output.isFile || output.length() != expectedLength.toLong()) {
                output.writeBytes(synthesizeWav(spec, DURATION_SECONDS))
            }
        }
        return output
    }

    /** Pre-generates all ten assets away from the UI thread during app startup. */
    fun prepareAll(context: Context) {
        tunes.forEach { fileFor(context, it.id) }
    }

    /** Fixed two-click 1.2-second UI feedback: clicks are 280 ms apart with a soft tail. */
    fun tapClickFile(context: Context): File {
        val folder = File(context.filesDir, "fitclock-generated-audio")
        if (!folder.exists() && !folder.mkdirs()) {
            throw IllegalStateException("Could not create generated audio directory.")
        }
        val output = File(folder, "fitclock_tap_click.wav")
        val expectedLength = WAV_HEADER_BYTES + (SAMPLE_RATE * 12 / 10) * PCM_BYTES_PER_SAMPLE
        synchronized(this) {
            if (!output.isFile || output.length() != expectedLength.toLong()) {
                output.writeBytes(synthesizeTapClickWav())
            }
        }
        return output
    }

    internal fun synthesizeWavForTest(id: String): ByteArray {
        val spec = byId[id] ?: throw IllegalArgumentException("Unknown generated tune: $id")
        return synthesizeWav(spec, DURATION_SECONDS)
    }

    internal fun synthesizeTapClickWavForTest(): ByteArray = synthesizeTapClickWav()

    private fun synthesizeWav(spec: TuneSpec, durationSeconds: Int): ByteArray {
        val frameCount = SAMPLE_RATE * durationSeconds
        val dataSize = frameCount * PCM_BYTES_PER_SAMPLE
        val buffer = wavBuffer(dataSize)
        val beat = spec.beatSeconds
        for (frame in 0 until frameCount) {
            val time = frame.toDouble() / SAMPLE_RATE
            val notePosition = time % beat
            val noteIndex = ((time / beat).toInt()).mod(spec.notesHz.size)
            val frequency = spec.notesHz[noteIndex]
            val phase = 2.0 * PI * frequency * notePosition
            val attack = (notePosition / 0.018).coerceIn(0.0, 1.0)
            val release = ((beat - notePosition) / 0.10).coerceIn(0.0, 1.0)
            val edge = min(attack, release)
            val pulse = 0.5 + 0.5 * sin(2.0 * PI * time / 2.4)

            val raw = when (spec.character) {
                Character.BELL, Character.CRYSTAL -> {
                    val partials = sin(phase) + 0.42 * sin(phase * 2.01) + 0.17 * sin(phase * 3.92)
                    partials * exp(-notePosition * if (spec.character == Character.CRYSTAL) 2.4 else 3.2)
                }
                Character.WALK, Character.STEP -> {
                    sin(phase) * 0.78 + sin(phase * 2.0) * 0.14 + sin(phase * 0.5) * 0.08
                }
                Character.WAVE, Character.BREEZE -> {
                    val swell = 0.45 + 0.55 * pulse
                    (sin(phase) * 0.78 + sin(phase * 0.5) * 0.22) * swell
                }
                Character.PULSE -> {
                    val beatGate = if (notePosition < beat * 0.55) 1.0 else 0.34
                    (sin(phase) + 0.18 * sin(phase * 2.0)) * beatGate
                }
                Character.DROP -> {
                    val dropEnvelope = exp(-notePosition * 5.0)
                    (sin(phase) + 0.30 * sin(phase * 2.7)) * dropEnvelope
                }
                Character.ECHO -> {
                    val echo = sin(2.0 * PI * frequency * (notePosition - 0.11).coerceAtLeast(0.0))
                    0.70 * sin(phase) + 0.30 * echo * exp(-notePosition * 1.4)
                }
                Character.SOFT -> {
                    (sin(phase) * 0.82 + sin(phase * 1.5) * 0.18) * (0.72 + 0.28 * pulse)
                }
            }
            val finalFade = if (time > durationSeconds - 0.12) {
                ((durationSeconds - time) / 0.12).coerceIn(0.0, 1.0)
            } else 1.0
            val sample = (raw * edge * finalFade * 0.34).coerceIn(-0.92, 0.92)
            buffer.putShort((sample * Short.MAX_VALUE).toInt().toShort())
        }
        return buffer.array()
    }

    private fun synthesizeTapClickWav(): ByteArray {
        val durationFrames = SAMPLE_RATE * 12 / 10
        val buffer = wavBuffer(durationFrames * PCM_BYTES_PER_SAMPLE)
        val clickTimes = doubleArrayOf(0.0, 0.28)
        for (frame in 0 until durationFrames) {
            val time = frame.toDouble() / SAMPLE_RATE
            var sample = 0.0
            clickTimes.forEach { clickAt ->
                val age = time - clickAt
                if (age >= 0.0 && age < 0.42) {
                    val transient = exp(-age * 24.0)
                    val resonance = exp(-age * 5.2)
                    sample += transient * (sin(2.0 * PI * 1850.0 * age) + 0.38 * sin(2.0 * PI * 2750.0 * age))
                    sample += resonance * 0.10 * sin(2.0 * PI * 310.0 * age)
                }
            }
            buffer.putShort((sample.coerceIn(-0.88, 0.88) * Short.MAX_VALUE).toInt().toShort())
        }
        return buffer.array()
    }

    private fun wavBuffer(dataSize: Int): ByteBuffer {
        return ByteBuffer.allocate(WAV_HEADER_BYTES + dataSize).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(36 + dataSize)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16)
            putShort(1.toShort())
            putShort(1.toShort())
            putInt(SAMPLE_RATE)
            putInt(SAMPLE_RATE * PCM_BYTES_PER_SAMPLE)
            putShort(PCM_BYTES_PER_SAMPLE.toShort())
            putShort(16.toShort())
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(dataSize)
        }
    }
}
