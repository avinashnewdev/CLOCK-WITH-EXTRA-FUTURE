package com.avinash.chronos

import com.avinash.chronos.data.CoreLogic
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class CoreLogicTest {
    @Test fun overlappingPhoneAndWatchStepsAreNotAddedTwice() {
        val phone = mapOf("10:00" to 60, "10:01" to 0)
        val watch = mapOf("10:00" to 58, "10:01" to 45)
        assertEquals(105, CoreLogic.mergeMinuteSteps(phone, watch))
    }

    @Test fun missingSourceUsesAvailableMinuteBucket() {
        assertEquals(72, CoreLogic.mergeMinuteSteps(mapOf("10:00" to 72), emptyMap()))
    }

    @Test fun strideDistanceUsesHeightBasedEstimate() {
        assertEquals(705.5, CoreLogic.estimatedDistanceMeters(1000, 170.0), 0.001)
    }

    @Test fun caloriesAreEstimatedFromMetWeightAndDuration() {
        assertEquals(68.25, CoreLogic.estimatedCalories(3.5, 65.0, 18.0), 0.001)
    }
    
    @Test fun stopwatchLapTotalsBecomeSplitDurations() {
        assertEquals(listOf(1200L, 950L, 1300L), CoreLogic.stopwatchLapSplits(listOf(1200L, 2150L, 3450L)))
    }

    @Test fun stopwatchEmptyLapHistoryStaysEmpty() {
        assertEquals(emptyList<Long>(), CoreLogic.stopwatchLapSplits(emptyList()))
    }

    
    @Test fun habitStatsMatchCurrentLongestAndThirtyDayRules() {
        val today = LocalDate.parse("2026-12-30")
        val stats = CoreLogic.habitStreakStats(
            setOf("2026-12-27", "2026-12-29", "2026-12-30"),
            LocalDate.parse("2026-12-01"),
            today
        )
        assertEquals(2, stats.currentStreak)
        assertEquals(2, stats.longestStreak)
        assertEquals(10, stats.completionPercent30Days)
        assertEquals(true, stats.completedToday)
    }

    @Test fun habitCurrentStreakContinuesFromYesterdayWhenTodayIsNotDone() {
        val stats = CoreLogic.habitStreakStats(
            setOf("2026-12-28", "2026-12-29"),
            LocalDate.parse("2026-12-01"),
            LocalDate.parse("2026-12-30")
        )
        assertEquals(2, stats.currentStreak)
        assertEquals(false, stats.completedToday)
    }

}
