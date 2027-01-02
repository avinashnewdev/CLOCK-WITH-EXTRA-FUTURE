package com.avinash.chronos.wear

import org.junit.Assert.assertEquals
import org.junit.Test

class WearStepCounterLogicTest {
    @Test fun firstCounterSampleEstablishesBaselineWithoutCountingSinceReboot() {
        val update = WearStepCounterLogic.fromCounter(null, "2026-12-31", 42_000L, 30_000L, 1_000_000L)
        assertEquals(0L, update.addedSteps)
        assertEquals(0L, update.snapshot.dailySteps)
        assertEquals(30_000L, update.snapshot.minuteEpoch)
    }

    @Test fun freshCounterDeltaUpdatesDailyAndMinuteTotals() {
        val previous = WearStepSnapshot("2026-12-31", 1_000L, 70L, 30_000L, 12, 1_000_000L)
        val update = WearStepCounterLogic.fromCounter(previous, "2026-12-31", 1_009L, 30_000L, 1_020_000L)
        assertEquals(9L, update.addedSteps)
        assertEquals(79L, update.snapshot.dailySteps)
        assertEquals(21, update.snapshot.minuteSteps)
    }

    @Test fun aNewMinuteStartsASeparateBucket() {
        val previous = WearStepSnapshot("2026-12-31", 1_000L, 70L, 30_000L, 12, 1_000_000L)
        val update = WearStepCounterLogic.fromCounter(previous, "2026-12-31", 1_009L, 30_001L, 1_020_000L)
        assertEquals(9L, update.addedSteps)
        assertEquals(79L, update.snapshot.dailySteps)
        assertEquals(9, update.snapshot.minuteSteps)
    }

    @Test fun rebootedCounterAndStaleCallbackEstablishNewBaseline() {
        val previous = WearStepSnapshot("2026-12-31", 1_000L, 70L, 30_000L, 12, 1_000_000L)
        val reboot = WearStepCounterLogic.fromCounter(previous, "2026-12-31", 5L, 30_001L, 1_020_000L)
        assertEquals(0L, reboot.addedSteps)
        assertEquals(70L, reboot.snapshot.dailySteps)
        val stale = WearStepCounterLogic.fromCounter(previous, "2026-12-31", 1_050L, 30_001L, 1_500_000L)
        assertEquals(0L, stale.addedSteps)
        assertEquals(70L, stale.snapshot.dailySteps)
    }

    @Test fun midnightResetsDailyTotalAndEstablishesNewBaseline() {
        val previous = WearStepSnapshot("2026-12-30", 1_000L, 5_500L, 29_999L, 20, 1_000_000L)
        val update = WearStepCounterLogic.fromCounter(previous, "2026-12-31", 1_020L, 30_000L, 1_020_000L)
        assertEquals(0L, update.addedSteps)
        assertEquals(0L, update.snapshot.dailySteps)
        assertEquals(0, update.snapshot.minuteSteps)
    }

    @Test fun replayingTheSameCounterSampleDoesNotDoubleCountSteps() {
        val previous = WearStepSnapshot("2026-12-31", 1_009L, 79L, 30_000L, 21, 1_020_000L)
        val replay = WearStepCounterLogic.fromCounter(previous, "2026-12-31", 1_009L, 30_000L, 1_030_000L)
        assertEquals(0L, replay.addedSteps)
        assertEquals(79L, replay.snapshot.dailySteps)
        assertEquals(21, replay.snapshot.minuteSteps)
    }

    @Test fun minuteBucketIsCappedWhenCounterDeltaIsImplausiblyLarge() {
        val previous = WearStepSnapshot("2026-12-31", 1_000L, 3_990L, 30_000L, 3_999, 1_000_000L)
        val next = WearStepCounterLogic.fromCounter(previous, "2026-12-31", 1_020L, 30_000L, 1_020_000L)
        assertEquals(20L, next.addedSteps)
        assertEquals(4_000, next.snapshot.minuteSteps)
        assertEquals(4_010L, next.snapshot.dailySteps)
    }

    @Test fun stepDetectorFallbackAddsSingleSteps() {
        val previous = WearStepSnapshot("2026-12-31", 0L, 10L, 30_000L, 4, 1_000_000L)
        val update = WearStepCounterLogic.addDetectorStep(previous, "2026-12-31", 30_000L, 1_010_000L)
        assertEquals(1L, update.addedSteps)
        assertEquals(11L, update.snapshot.dailySteps)
        assertEquals(5, update.snapshot.minuteSteps)
    }

    @Test fun detectorFallbackStartsFreshAtMidnight() {
        val previous = WearStepSnapshot("2026-12-30", 50L, 100L, 29_999L, 4, 1_000_000L)
        val update = WearStepCounterLogic.addDetectorStep(previous, "2026-12-31", 30_000L, 1_010_000L)
        assertEquals(1L, update.addedSteps)
        assertEquals(1L, update.snapshot.dailySteps)
        assertEquals(1, update.snapshot.minuteSteps)
    }
}
