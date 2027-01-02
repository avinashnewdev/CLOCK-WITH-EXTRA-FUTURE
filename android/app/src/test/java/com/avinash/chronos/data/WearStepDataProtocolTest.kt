package com.avinash.chronos.data

import org.junit.Assert.assertEquals
import org.junit.Test

class WearStepDataProtocolTest {
    @Test
    fun acceptsOnlyMatchingPathSchemaAndPlausibleMinuteBucket() {
        val minute = 30_000L
        val validPath = WearStepDataProtocol.pathForMinute(minute)
        assertEquals(true, WearStepDataProtocol.acceptsMinute(
            validPath, WearStepDataProtocol.SCHEMA_VERSION, minute, 120, minute
        ))
        assertEquals(false, WearStepDataProtocol.acceptsMinute(
            "/fitclock/steps/30001", WearStepDataProtocol.SCHEMA_VERSION, minute, 120, minute
        ))
        assertEquals(false, WearStepDataProtocol.acceptsMinute(
            validPath, WearStepDataProtocol.SCHEMA_VERSION + 1, minute, 120, minute
        ))
        assertEquals(false, WearStepDataProtocol.acceptsMinute(
            validPath, WearStepDataProtocol.SCHEMA_VERSION, minute, 0, minute
        ))
        assertEquals(false, WearStepDataProtocol.acceptsMinute(
            validPath, WearStepDataProtocol.SCHEMA_VERSION, minute, 4_001, minute
        ))
    }

    @Test
    fun rejectsStaleFutureAndZeroUpdatedAtTimestamps() {
        val now = 1_800_000L
        assertEquals(true, WearStepDataProtocol.isRecentUpdateTimestamp(now - 60_000L, now))
        assertEquals(true, WearStepDataProtocol.isRecentUpdateTimestamp(now, now))
        assertEquals(false, WearStepDataProtocol.isRecentUpdateTimestamp(now - 180_001L, now))
        assertEquals(false, WearStepDataProtocol.isRecentUpdateTimestamp(now + 1L, now))
        assertEquals(false, WearStepDataProtocol.isRecentUpdateTimestamp(0L, now))
    }
}
