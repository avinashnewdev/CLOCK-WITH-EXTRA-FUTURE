package com.avinash.chronos.health

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class HealthConnectRepositoryTest {
    @Test fun todayRangeUsesLocalMidnightAndCurrentInstant() {
        val zone = ZoneId.of("Asia/Kolkata")
        val now = Instant.parse("2026-12-30T12:00:00Z")
        val (start, end) = HealthConnectRepository.todayRange(now, zone)
        assertEquals(LocalDate.of(2026, 12, 30).atStartOfDay(zone).toInstant(), start)
        assertEquals(now, end)
    }

    @Test fun todayRangeRespectsDaylightSavingTimeZoneRules() {
        val zone = ZoneId.of("America/New_York")
        val now = Instant.parse("2026-03-08T16:00:00Z")
        val (start, end) = HealthConnectRepository.todayRange(now, zone)
        assertEquals(LocalDate.of(2026, 3, 8).atStartOfDay(zone).toInstant(), start)
        assertEquals(now, end)
    }

    @Test fun declaresOnlyReadPermissionsForStepsAndVitals() {
        assertEquals(setOf("android.permission.health.READ_STEPS"), HealthConnectRepository.stepReadPermissions)
        assertEquals(
            setOf(
                "android.permission.health.READ_STEPS",
                "android.permission.health.READ_HEART_RATE",
                "android.permission.health.READ_OXYGEN_SATURATION"
            ),
            HealthConnectRepository.readPermissions
        )
        assertEquals(emptySet<String>(), HealthConnectRepository.readPermissions.filter { it.startsWith("android.permission.health.WRITE_") }.toSet())
    }

    @Test fun todayVitalsKeepsMissingHealthRecordsNull() {
        val empty = HealthConnectRepository.TodayVitals(
            steps = null,
            averageHeartRateBpm = null,
            latestOxygenSaturationPercent = null
        )
        assertEquals(null, empty.steps)
        assertEquals(null, empty.averageHeartRateBpm)
        assertEquals(null, empty.latestOxygenSaturationPercent)
    }
}
