package com.avinash.chronos.weather

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WeatherRepositoryTest {
    @Test fun freshCacheIsReusedForThirtyMinutes() {
        val now = 1_000_000L
        assertTrue(WeatherRepository.isCacheFresh(now, now))
        assertTrue(WeatherRepository.isCacheFresh(now, now + 30L * 60L * 1000L))
        assertFalse(WeatherRepository.isCacheFresh(now, now + 30L * 60L * 1000L + 1L))
    }

    @Test fun staleCacheIsAvailableOfflineForUpToTwentyFourHours() {
        val now = 2_000_000L
        assertTrue(WeatherRepository.isCacheUsableOffline(now, now + 24L * 60L * 60L * 1000L))
        assertFalse(WeatherRepository.isCacheUsableOffline(now, now + 24L * 60L * 60L * 1000L + 1L))
        assertFalse(WeatherRepository.isCacheUsableOffline(now + 1L, now))
    }

    @Test fun weatherCodesCoverClearRainSnowAndThunderstorm() {
        assertEquals("Clear sky", WeatherRepository.describeCode(0))
        assertEquals("Rain", WeatherRepository.describeCode(63))
        assertEquals("Snow", WeatherRepository.describeCode(75))
        assertEquals("Thunderstorm", WeatherRepository.describeCode(95))
        assertEquals("Weather unavailable", WeatherRepository.describeCode(-1))
    }
}
