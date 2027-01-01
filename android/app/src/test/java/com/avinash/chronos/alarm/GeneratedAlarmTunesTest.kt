package com.avinash.chronos.alarm

import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GeneratedAlarmTunesTest {
    @Test
    fun allTenGeneratedTunesAreExactTenSecondPcm16WavFiles() {
        assertEquals(10, GeneratedAlarmTunes.tunes.size)
        GeneratedAlarmTunes.tunes.forEach { tune ->
            val wav = GeneratedAlarmTunes.synthesizeWavForTest(tune.id)
            assertEquals("RIFF", String(wav.copyOfRange(0, 4), Charsets.US_ASCII))
            assertEquals("WAVE", String(wav.copyOfRange(8, 12), Charsets.US_ASCII))
            val header = ByteBuffer.wrap(wav).order(ByteOrder.LITTLE_ENDIAN)
            assertEquals(GeneratedAlarmTunes.SAMPLE_RATE, header.getInt(24))
            assertEquals(16, header.getShort(34).toInt())
            assertEquals(GeneratedAlarmTunes.SAMPLE_RATE * 10 * 2, header.getInt(40))
            assertEquals(44 + GeneratedAlarmTunes.SAMPLE_RATE * 10 * 2, wav.size)
            assertTrue("Audio for ${tune.id} should not be silent", wav.drop(44).any { it.toInt() != 0 })
        }
    }

    @Test
    fun tapClickIsTwoClicksInAnExactTwelveTenthsSecondWav() {
        val wav = GeneratedAlarmTunes.synthesizeTapClickWavForTest()
        val header = ByteBuffer.wrap(wav).order(ByteOrder.LITTLE_ENDIAN)
        assertEquals(44 + GeneratedAlarmTunes.SAMPLE_RATE * 12 / 10 * 2, wav.size)
        assertEquals(GeneratedAlarmTunes.SAMPLE_RATE * 12 / 10 * 2, header.getInt(40))
        assertTrue(wav.drop(44).any { it.toInt() != 0 })
    }
}
