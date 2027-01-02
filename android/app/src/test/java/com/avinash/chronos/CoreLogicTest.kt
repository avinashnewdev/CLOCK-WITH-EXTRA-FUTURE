package com.avinash.chronos

import com.avinash.chronos.data.CalendarEventItem
import com.avinash.chronos.data.AccelerometerStepDetector
import com.avinash.chronos.data.CoreLogic
import com.avinash.chronos.data.TimerItem
import com.avinash.chronos.data.WalkRoutePoint
import com.avinash.chronos.data.SleepItem
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

class CoreLogicTest {
    @Test fun overlappingPhoneAndWatchStepsAreNotAddedTwice() {
        val phone = mapOf("10:00" to 60, "10:01" to 0)
        val watch = mapOf("10:00" to 58, "10:01" to 45)
        assertEquals(105, CoreLogic.mergeMinuteSteps(phone, watch))
    }

    @Test fun watchAndPhoneMinuteBucketsMergeByMaximumNotSum() {
        val phone = mapOf("300" to 60, "301" to 0, "302" to 20)
        val watch = mapOf("300" to 55, "301" to 45, "303" to 12)
        assertEquals(137, CoreLogic.mergeMinuteSteps(phone, watch))
    }

    @Test fun wearStepMinuteValidationRejectsStaleFutureAndImpossibleBuckets() {
        val nowMinute = 30_000L
        assertEquals(true, CoreLogic.isValidWearStepMinute(nowMinute, 120, nowMinute))
        assertEquals(false, CoreLogic.isValidWearStepMinute(nowMinute - 35L * 24L * 60L - 1L, 10, nowMinute))
        assertEquals(false, CoreLogic.isValidWearStepMinute(nowMinute + 3L, 10, nowMinute))
        assertEquals(false, CoreLogic.isValidWearStepMinute(nowMinute, 0, nowMinute))
        assertEquals(false, CoreLogic.isValidWearStepMinute(nowMinute, 4_001, nowMinute))
    }

    @Test fun missingSourceUsesAvailableMinuteBucket() {
        assertEquals(72, CoreLogic.mergeMinuteSteps(mapOf("10:00" to 72), emptyMap()))
    }

    @Test fun strideDistanceUsesHeightBasedEstimate() {
        assertEquals(705.5, CoreLogic.estimatedDistanceMeters(1000, 170.0), 0.001)
    }
    
    @Test fun breathingPhaseFollowsFourFourFourCycleAndClampsNegativeTime() {
        assertEquals(0, CoreLogic.breathingPhaseIndex(0L))
        assertEquals(0, CoreLogic.breathingPhaseIndex(3L))
        assertEquals(1, CoreLogic.breathingPhaseIndex(4L))
        assertEquals(1, CoreLogic.breathingPhaseIndex(7L))
        assertEquals(2, CoreLogic.breathingPhaseIndex(8L))
        assertEquals(2, CoreLogic.breathingPhaseIndex(11L))
        assertEquals(0, CoreLogic.breathingPhaseIndex(12L))
        assertEquals(0, CoreLogic.breathingPhaseIndex(-1L))
    }

    @Test fun sleepSummaryUsesOnlyValidCompletedNightsInLastSevenDays() {
        val now = java.time.Instant.parse("2026-12-31T12:00:00Z")
        fun session(start: String, end: String) = SleepItem(
            startAtMs = java.time.Instant.parse(start).toEpochMilli(),
            endAtMs = java.time.Instant.parse(end).toEpochMilli(),
            durationMinutes = 0L
        )
        val summary = CoreLogic.sleepSummary(
            listOf(
                session("2026-12-30T23:00:00Z", "2026-12-31T07:00:00Z"),
                session("2026-12-29T23:00:00Z", "2026-12-30T06:00:00Z"),
                session("2026-12-23T20:00:00Z", "2026-12-24T05:00:00Z"),
                session("2026-12-31T13:00:00Z", "2026-12-31T14:00:00Z"),
                SleepItem(startAtMs = 0L, endAtMs = now.toEpochMilli(), durationMinutes = 0L)
            ),
            now = now,
            zoneId = java.time.ZoneOffset.UTC,
            goalHours = 8
        )
        assertEquals(2, summary.nightsRecorded)
        assertEquals(450L, summary.averageMinutesPerNight)
        assertEquals(1, summary.goalNights)
        assertEquals(480L, summary.latestNightMinutes)
    }

    @Test fun sleepSummaryGroupsSameWakeDateAndReturnsNullWhenNoValidLogs() {
        val now = java.time.Instant.parse("2026-12-31T12:00:00Z")
        fun session(start: String, end: String) = SleepItem(
            startAtMs = java.time.Instant.parse(start).toEpochMilli(),
            endAtMs = java.time.Instant.parse(end).toEpochMilli(),
            durationMinutes = 0L
        )
        val combined = CoreLogic.sleepSummary(
            listOf(
                session("2026-12-30T20:00:00Z", "2026-12-31T00:00:00Z"),
                session("2026-12-31T01:00:00Z", "2026-12-31T05:00:00Z")
            ),
            now = now,
            zoneId = java.time.ZoneOffset.UTC,
            goalHours = 8
        )
        assertEquals(1, combined.nightsRecorded)
        assertEquals(480L, combined.averageMinutesPerNight)
        assertEquals(1, combined.goalNights)

        val empty = CoreLogic.sleepSummary(emptyList(), now, java.time.ZoneOffset.UTC, 8)
        assertEquals(0, empty.nightsRecorded)
        assertEquals(null, empty.averageMinutesPerNight)
        assertEquals(null, empty.latestNightMinutes)
    }

    @Test fun mockGpsFixPolicyRejectsStaleFutureInaccurateAndTeleportSamples() {
        val maxAge = 12_000_000_000L
        assertEquals(true, CoreLogic.isAcceptableWalkLocationFix(true, 1_000_000L, maxAge, 5f))
        assertEquals(false, CoreLogic.isAcceptableWalkLocationFix(true, maxAge + 1L, maxAge, 5f))
        assertEquals(false, CoreLogic.isAcceptableWalkLocationFix(true, -1L, maxAge, 5f))
        assertEquals(false, CoreLogic.isAcceptableWalkLocationFix(true, 1_000_000L, maxAge, 45f))
        assertEquals(false, CoreLogic.isAcceptableWalkLocationFix(true, 1_000_000L, maxAge, Float.NaN))
        assertEquals(false, CoreLogic.isAcceptableWalkLocationFix(true, 1_000_000L, maxAge, 5f, 81f))
        assertEquals(false, CoreLogic.isAcceptableWalkLocationFix(true, 1_000_000L, maxAge, 5f, Float.POSITIVE_INFINITY))
        // Some providers do not set elapsedRealtimeNanos; in that case only the age
        // gate is skipped, while accuracy and jump gates still apply.
        assertEquals(true, CoreLogic.isAcceptableWalkLocationFix(false, -1L, maxAge, 5f, 10f))
        assertEquals(false, CoreLogic.isAcceptableWalkLocationFix(false, -1L, maxAge, 5f, 90f))
    }

    @Test fun mockGpsCoordinatesAccumulateOnlyPlausibleWalkDistances() {
        val shortStep = CoreLogic.acceptedWalkDistanceDelta(
            previousLatitude = 18.5204,
            previousLongitude = 73.8567,
            latitude = 18.5205,
            longitude = 73.8567,
            accuracyMeters = 4f
        )
        assertEquals(true, shortStep in 10.0..12.5)
        assertEquals(0.0, CoreLogic.acceptedWalkDistanceDelta(
            previousLatitude = 18.5204,
            previousLongitude = 73.8567,
            latitude = 18.5220,
            longitude = 73.8567,
            accuracyMeters = 4f
        ), 0.0)
        assertEquals(0.0, CoreLogic.acceptedWalkDistanceDelta(
            previousLatitude = 18.5204,
            previousLongitude = 73.8567,
            latitude = 18.5205,
            longitude = 73.8567,
            accuracyMeters = 80f
        ), 0.0)
    }

    @Test fun savedWalkAverageSpeedRequiresValidDistanceAndDuration() {
        assertEquals(6.0, CoreLogic.averageWalkSpeedKmh(1_000.0, 10 * 60_000L)!!, 0.001)
        assertEquals(null, CoreLogic.averageWalkSpeedKmh(0.0, 600_000L))
        assertEquals(null, CoreLogic.averageWalkSpeedKmh(1_000.0, 0L))
        assertEquals(null, CoreLogic.averageWalkSpeedKmh(Double.NaN, 600_000L))
        assertEquals(null, CoreLogic.averageWalkSpeedKmh(1_000_000.0, 1L))
    }

    @Test fun caloriesAreEstimatedFromMetWeightAndDuration() {
        assertEquals(68.25, CoreLogic.estimatedCalories(3.5, 65.0, 18.0), 0.001)
    }
    
    @Test fun activityRecognitionEnterTransitionsCountAsMotionButExitDoesNot() {
        assertEquals(true, CoreLogic.shouldRecordActivityMotion("walk", true))
        assertEquals(true, CoreLogic.shouldRecordActivityMotion("run", true))
        assertEquals(false, CoreLogic.shouldRecordActivityMotion("walk", false))
        assertEquals(false, CoreLogic.shouldRecordActivityMotion("idle", true))
    }

    @Test fun elapsedActivityTransitionMapsBackToOriginalWallClockTime() {
        assertEquals(9_999_999L, CoreLogic.wallClockMillisForElapsedEvent(10_000_000L, 8_000_000_000L, 7_999_000_000L))
        assertEquals(null, CoreLogic.wallClockMillisForElapsedEvent(10_000_000L, 8_000_000_000L, 8_000_000_001L))
        assertEquals(null, CoreLogic.wallClockMillisForElapsedEvent(10_000_000L, 8_000_000_000L, 0L))
    }

    @Test fun realCadenceOverridesConflictingActivityRecognition() {
        assertEquals("walk", CoreLogic.resolveStepActivity("walk", "run", 100_000L, 110_000L))
        assertEquals("run", CoreLogic.resolveStepActivity("run", "walk", 100_000L, 110_000L))
    }

    @Test fun freshActivityRecognitionIsUsedWhenCadenceIsIdle() {
        assertEquals("walk", CoreLogic.resolveStepActivity("idle", "walk", 100_000L, 150_000L))
        assertEquals("run", CoreLogic.resolveStepActivity("idle", "run", 100_000L, 150_000L))
    }

    @Test fun staleOrInvalidActivityRecognitionFallsBackToIdle() {
        assertEquals("idle", CoreLogic.resolveStepActivity("idle", "walk", 1L, 200_000L))
        assertEquals("idle", CoreLogic.resolveStepActivity("idle", "run", 200_000L, 100_000L))
        assertEquals("idle", CoreLogic.resolveStepActivity("idle", "unknown", 100_000L, 110_000L))
        assertEquals("idle", CoreLogic.resolveStepActivity("idle", "run", 100_000L, 110_000L, 0L))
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

    @Test fun oneRepeatCreatesOneMoreTimerCycle() {
        val timer = TimerItem(id = 7L, label = "01:00", durationMs = 60_000L, repeatRemaining = 1)
        val next = CoreLogic.completeTimer(timer, 1_000_000L)
        assertEquals(true, next.running)
        assertEquals(1_060_000L, next.endAtMs)
        assertEquals(60_000L, next.remainingMs)
        assertEquals(0, next.repeatRemaining)
    }

    @Test fun noRepeatStopsTimerAfterCompletion() {
        val timer = TimerItem(id = 8L, label = "01:00", durationMs = 60_000L)
        val next = CoreLogic.completeTimer(timer, 1_000_000L)
        assertEquals(false, next.running)
        assertEquals(0L, next.endAtMs)
        assertEquals(0L, next.remainingMs)
    }

    @Test fun continuousRepeatKeepsRepeatFlag() {
        val timer = TimerItem(id = 9L, label = "01:00", durationMs = 60_000L, repeatRemaining = -1)
        assertEquals(-1, CoreLogic.completeTimer(timer, 1_000_000L).repeatRemaining)
    }

    @Test fun pomodoroWorkCompletesIntoFiveMinuteBreak() {
        val work = TimerItem(
            id = 10L, label = "Focus · Work", durationMs = 25L * 60_000L,
            repeatRemaining = -1, focusMode = true, focusPhase = "work",
            focusWorkMinutes = 25, focusCycles = 0
        )
        val next = CoreLogic.completeTimer(work, 2_000_000L)
        assertEquals(true, next.running)
        assertEquals("break", next.focusPhase)
        assertEquals("Focus · Break", next.label)
        assertEquals(5L * 60_000L, next.durationMs)
        assertEquals(2_300_000L, next.endAtMs)
        assertEquals(1, next.focusCycles)
    }

    @Test fun pomodoroBreakCompletesIntoSelectedWorkDuration() {
        val pause = TimerItem(
            id = 11L, label = "Focus · Break", durationMs = 5L * 60_000L,
            repeatRemaining = -1, focusMode = true, focusPhase = "break",
            focusWorkMinutes = 50, focusCycles = 2
        )
        val next = CoreLogic.completeTimer(pause, 3_000_000L)
        assertEquals(true, next.running)
        assertEquals("work", next.focusPhase)
        assertEquals("Focus · Work", next.label)
        assertEquals(50L * 60_000L, next.durationMs)
        assertEquals(6_000_000L, next.endAtMs)
        assertEquals(2, next.focusCycles)
    }

    @Test fun calendarDailyAndWeeklyRecurrenceFollowSourceRules() {
        val daily = CalendarEventItem(title = "Daily", date = "2026-12-30", repeat = "daily")
        val weekly = CalendarEventItem(title = "Weekly", date = "2026-12-30", repeat = "weekly")
        assertEquals(true, CoreLogic.eventOccursOn(daily, LocalDate.parse("2027-01-04")))
        assertEquals(true, CoreLogic.eventOccursOn(weekly, LocalDate.parse("2027-01-06")))
        assertEquals(false, CoreLogic.eventOccursOn(weekly, LocalDate.parse("2027-01-05")))
    }

    @Test fun calendarMonthlyAndYearlyRecurrenceMatchDayAndMonth() {
        val monthly = CalendarEventItem(title = "Monthly", date = "2026-12-30", repeat = "monthly")
        val yearly = CalendarEventItem(title = "Yearly", date = "2026-12-30", repeat = "yearly")
        assertEquals(true, CoreLogic.eventOccursOn(monthly, LocalDate.parse("2027-01-30")))
        assertEquals(false, CoreLogic.eventOccursOn(monthly, LocalDate.parse("2027-01-31")))
        assertEquals(true, CoreLogic.eventOccursOn(yearly, LocalDate.parse("2027-12-30")))
        assertEquals(false, CoreLogic.eventOccursOn(yearly, LocalDate.parse("2027-11-30")))
    }

    @Test fun calendarReminderUsesStartTimeMinusLeadMinutes() {
        val event = CalendarEventItem(
            title = "Appointment", date = "2026-12-30", startTime = "10:00",
            reminderMinutes = 15
        )
        val zone = ZoneId.systemDefault()
        val now = LocalDate.parse("2026-12-30").atTime(8, 0).atZone(zone).toInstant().toEpochMilli()
        val expected = LocalDate.parse("2026-12-30").atTime(9, 45).atZone(zone).toInstant().toEpochMilli()
        assertEquals(expected, CoreLogic.nextEventReminderAtMillis(event, now))
    }

    @Test fun allDayCalendarEventsDoNotScheduleTimedReminders() {
        val event = CalendarEventItem(title = "Holiday", date = "2026-12-30", allDay = true)
        val now = LocalDate.parse("2026-12-30").atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        assertEquals(null, CoreLogic.nextEventReminderAtMillis(event, now))
    }

    @Test fun habitReminderSchedulesTodayOnlyWhenStillPending() {
        val zone = ZoneId.of("Asia/Kolkata")
        val today = LocalDate.of(2026, 12, 31)
        val beforeReminder = today.atTime(7, 59).atZone(zone).toInstant().toEpochMilli()
        val atReminder = today.atTime(8, 0).atZone(zone).toInstant().toEpochMilli()
        val afterReminder = atReminder + 1_000L
        val tomorrow = today.plusDays(1).atTime(8, 0).atZone(zone).toInstant().toEpochMilli()

        assertEquals(atReminder, CoreLogic.nextHabitReminderAtMillis("08:00", false, beforeReminder, zone))
        assertEquals(tomorrow, CoreLogic.nextHabitReminderAtMillis("08:00", false, afterReminder, zone))
        assertEquals(tomorrow, CoreLogic.nextHabitReminderAtMillis("08:00", true, beforeReminder, zone))
    }

    @Test fun invalidHabitReminderTimeDoesNotCreateAnAlarm() {
        val now = LocalDate.of(2026, 12, 31).atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli()
        assertEquals(null, CoreLogic.nextHabitReminderAtMillis("", false, now, ZoneId.of("UTC")))
        assertEquals(null, CoreLogic.nextHabitReminderAtMillis("25:61", false, now, ZoneId.of("UTC")))
    }

    @Test fun walkRouteGeoJsonKeepsLongitudeLatitudeOrder() {
        val json = CoreLogic.walkRouteGeoJson(listOf(
            WalkRoutePoint(latitude = 18.5204, longitude = 73.8567, recordedAtMs = 1L),
            WalkRoutePoint(latitude = 18.5205, longitude = 73.8568, recordedAtMs = 2L)
        ))
        assertEquals(true, json?.contains("\"type\":\"LineString\""))
        assertEquals(true, json?.contains("[73.8567,18.5204]"))
        assertEquals(true, json?.contains("[73.8568,18.5205]"))
    }

    @Test fun walkRouteGeoJsonFiltersInvalidCoordinatesAndRequiresTwoPoints() {
        val json = CoreLogic.walkRouteGeoJson(listOf(
            WalkRoutePoint(latitude = 18.5204, longitude = 73.8567),
            WalkRoutePoint(latitude = Double.NaN, longitude = 73.8),
            WalkRoutePoint(latitude = 91.0, longitude = 73.8),
            WalkRoutePoint(latitude = 18.5205, longitude = 73.8568)
        ))
        assertEquals(true, json?.contains("[73.8567,18.5204]"))
        assertEquals(false, json?.contains("NaN"))
        assertEquals(false, json?.contains("91.0"))
        assertEquals(null, CoreLogic.walkRouteGeoJson(listOf(WalkRoutePoint(18.0, 73.0))))
    }

    @Test fun stepGoalNotificationFiresOnceWhenThresholdIsReached() {
        assertEquals(false, CoreLogic.shouldNotifyStepGoal(7_999L, 8_000L, false))
        assertEquals(true, CoreLogic.shouldNotifyStepGoal(8_000L, 8_000L, false))
        assertEquals(true, CoreLogic.shouldNotifyStepGoal(9_500L, 8_000L, false))
        assertEquals(false, CoreLogic.shouldNotifyStepGoal(9_500L, 8_000L, true))
        assertEquals(false, CoreLogic.shouldNotifyStepGoal(9_500L, 0L, false))
    }

    @Test fun alarmChallengeThresholdsMatchHtmlPrototype() {
        assertEquals(false, CoreLogic.isAlarmChallengeComplete("shake", 14))
        assertEquals(true, CoreLogic.isAlarmChallengeComplete("shake", 15))
        assertEquals(false, CoreLogic.isAlarmChallengeComplete("walk", 19))
        assertEquals(true, CoreLogic.isAlarmChallengeComplete("walk", 20))
        assertEquals(false, CoreLogic.isAlarmChallengeComplete("math", 20))
    }

    @Test fun alarmMathAnswerUsesMultiplicationResultAndRejectsWrongInput() {
        assertEquals(true, CoreLogic.isAlarmMathAnswerCorrect(" 170 ", 170))
        assertEquals(false, CoreLogic.isAlarmMathAnswerCorrect("19", 170))
        assertEquals(false, CoreLogic.isAlarmMathAnswerCorrect("", 170))
        assertEquals(false, CoreLogic.isAlarmMathAnswerCorrect("170", 0))
    }

    @Test fun stepTrackingRestoreRequiresAllUserAndPermissionGates() {
        assertEquals(true, CoreLogic.shouldRestoreStepTracking(true, true, true))
        assertEquals(false, CoreLogic.shouldRestoreStepTracking(false, true, true))
        assertEquals(false, CoreLogic.shouldRestoreStepTracking(true, false, true))
        assertEquals(false, CoreLogic.shouldRestoreStepTracking(true, true, false))
    }

    @Test fun inactivityReminderRequiresFreshSensorServiceHeartbeat() {
        assertEquals(true, CoreLogic.isRecentServiceHeartbeat(1_000_000L, 850_000L))
        assertEquals(false, CoreLogic.isRecentServiceHeartbeat(1_000_000L, 800_000L))
        assertEquals(false, CoreLogic.isRecentServiceHeartbeat(1_000_000L, 0L))
        assertEquals(false, CoreLogic.isRecentServiceHeartbeat(1_000_000L, 1_000_001L))
        assertEquals(false, CoreLogic.isRecentServiceHeartbeat(1_000_000L, 999_000L, 0L))
    }

    @Test fun inactivityWindowHonorsNormalWakingHoursAndBoundaries() {
        val wake = LocalTime.of(6, 30); val bedtime = LocalTime.of(23, 0)
        assertEquals(false, CoreLogic.isWithinWakingHours(LocalTime.of(6, 29), wake, bedtime))
        assertEquals(true, CoreLogic.isWithinWakingHours(LocalTime.of(6, 30), wake, bedtime))
        assertEquals(true, CoreLogic.isWithinWakingHours(LocalTime.of(22, 59), wake, bedtime))
        assertEquals(false, CoreLogic.isWithinWakingHours(LocalTime.of(23, 0), wake, bedtime))
    }

    @Test fun inactivityWindowSupportsOvernightWakingSchedule() {
        val wake = LocalTime.of(20, 0); val bedtime = LocalTime.of(8, 0)
        assertEquals(true, CoreLogic.isWithinWakingHours(LocalTime.of(22, 0), wake, bedtime))
        assertEquals(true, CoreLogic.isWithinWakingHours(LocalTime.of(7, 59), wake, bedtime))
        assertEquals(false, CoreLogic.isWithinWakingHours(LocalTime.NOON, wake, bedtime))
    }

    @Test fun equalWakeAndBedtimeMeansAllDayWindow() {
        assertEquals(true, CoreLogic.isWithinWakingHours(LocalTime.NOON, LocalTime.NOON, LocalTime.NOON))
    }

    @Test fun smartWakeRequiresRecentMotionInsideWindow() {
        val target = 1_000_000L
        assertEquals(true, CoreLogic.shouldSmartWakeFire(
            nowMs = target - 10_000L,
            scheduledAtMs = target,
            lastMotionAtMs = target - 40_000L,
            windowMinutes = 20
        ))
        assertEquals(false, CoreLogic.shouldSmartWakeFire(
            nowMs = target - 10_000L,
            scheduledAtMs = target,
            lastMotionAtMs = target - 5L * 60_000L,
            windowMinutes = 20
        ))
    }

    @Test fun smartWakeFallsBackToOriginalAlarmTimeWithoutMotion() {
        val target = 1_000_000L
        assertEquals(false, CoreLogic.shouldSmartWakeFire(
            nowMs = target - 60_000L,
            scheduledAtMs = target,
            lastMotionAtMs = 0L,
            windowMinutes = 30
        ))
        assertEquals(true, CoreLogic.shouldSmartWakeFire(
            nowMs = target,
            scheduledAtMs = target,
            lastMotionAtMs = 0L,
            windowMinutes = 30
        ))
    }

    @Test fun workoutCaloriesUseMetWeightAndExactElapsedMinutes() {
        assertEquals(455, CoreLogic.estimateWorkoutCalories(70.0, 60.0, 6.5))
        assertEquals(228, CoreLogic.estimateWorkoutCalories(70.0, 30.0, 6.5))
    }

    @Test fun workoutCaloriesRejectInvalidProfileAndDuration() {
        assertEquals(0, CoreLogic.estimateWorkoutCalories(0.0, 60.0, 3.5))
        assertEquals(0, CoreLogic.estimateWorkoutCalories(65.0, 0.0, 3.5))
        assertEquals(0, CoreLogic.estimateWorkoutCalories(65.0, 30.0, 0.0))
    }

    @Test fun stepCaloriesMatchHtmlWalkingAndRunningMetEstimates() {
        assertEquals(210.0, CoreLogic.estimateStepCalories(60.0, 3_600L, 0L), 0.001)
        assertEquals(588.0, CoreLogic.estimateStepCalories(60.0, 0L, 3_600L), 0.001)
        assertEquals(798.0, CoreLogic.estimateStepCalories(60.0, 3_600L, 3_600L), 0.001)
    }

    @Test fun stepCaloriesRejectInvalidWeightAndClampInvalidDurations() {
        assertEquals(0.0, CoreLogic.estimateStepCalories(Double.NaN, 3_600L, 3_600L), 0.001)
        assertEquals(0.0, CoreLogic.estimateStepCalories(0.0, 3_600L, 3_600L), 0.001)
        assertEquals(0.0, CoreLogic.estimateStepCalories(60.0, -10L, -1L), 0.001)
        assertEquals(
            19_152.0,
            CoreLogic.estimateStepCalories(60.0, Long.MAX_VALUE, Long.MAX_VALUE),
            0.001
        )
    }

    @Test fun bmiAndHeightBasedStepLengthUseValidProfile() {
        val bmi = CoreLogic.bmiValue(65.0, 170.0)
        assertEquals(22.49, bmi!!, 0.02)
        assertEquals("Normal", CoreLogic.bmiCategory(bmi))
        assertEquals(70.55, CoreLogic.estimatedStepLengthCm(170.0)!!, 0.01)
    }

    @Test fun invalidBodyProfileDoesNotProduceBmiOrStepLength() {
        assertEquals(null, CoreLogic.bmiValue(65.0, 0.0))
        assertEquals(null, CoreLogic.estimatedStepLengthCm(300.0))
    }

    @Test fun emergencyContactNumbersAreNormalizedAndValidated() {
        assertEquals("+919876543210", CoreLogic.normalizeDialNumber("+91 (98765) 43210"))
        assertEquals("9876543210", CoreLogic.normalizeDialNumber("98765-43210"))
        assertEquals(true, CoreLogic.isValidDialNumber("+91 (98765) 43210"))
        assertEquals(false, CoreLogic.isValidDialNumber("12345"))
        assertEquals(false, CoreLogic.isValidDialNumber(""))
        assertEquals(false, CoreLogic.isValidDialNumber("123+4567890"))
    }

    @Test fun stepCadenceMatchesHtmlWalkRunThreshold() {
        assertEquals("idle", CoreLogic.classifyStepCadence(0))
        assertEquals("walk", CoreLogic.classifyStepCadence(12))
        assertEquals("run", CoreLogic.classifyStepCadence(13))
        assertEquals("run", CoreLogic.classifyStepCadence(20))
    }

    @Test fun stepCadenceCanUseAnotherWindowLength() {
        assertEquals("walk", CoreLogic.classifyStepCadence(5, 3))
        assertEquals("run", CoreLogic.classifyStepCadence(8, 3))
        assertEquals("idle", CoreLogic.classifyStepCadence(5, 0))
    }


    @Test fun accelerometerFallbackIgnoresStationaryGravity() {
        val detector = AccelerometerStepDetector()
        repeat(40) { index ->
            assertEquals(false, detector.onSample(0f, 0f, 9.81f, (index + 1L) * 20_000_000L))
        }
    }

    @Test fun accelerometerFallbackDetectsPeaksAndAppliesCooldown() {
        val detector = AccelerometerStepDetector()
        assertEquals(false, detector.onSample(0f, 0f, 9.81f, 20_000_000L))
        assertEquals(true, detector.onSample(0f, 0f, 12.5f, 40_000_000L))
        assertEquals(false, detector.onSample(0f, 0f, 9.81f, 60_000_000L))
        assertEquals(false, detector.onSample(0f, 0f, 12.5f, 140_000_000L))
        assertEquals(false, detector.onSample(0f, 0f, 9.81f, 160_000_000L))
        assertEquals(true, detector.onSample(0f, 0f, 12.5f, 500_000_000L))
    }

    @Test fun accelerometerFallbackRejectsInvalidSamplesAndCanReset() {
        val detector = AccelerometerStepDetector()
        assertEquals(false, detector.onSample(Float.NaN, 0f, 9.81f, 20_000_000L))
        assertEquals(false, detector.onSample(0f, 0f, 9.81f, 40_000_000L))
        assertEquals(true, detector.onSample(0f, 0f, 12.5f, 60_000_000L))
        detector.reset()
        assertEquals(false, detector.onSample(0f, 0f, 12.5f, 80_000_000L))
    }

    @Test fun gpsWalkDistanceRejectsInaccurateLocationFixes() {
        val distance = CoreLogic.acceptedWalkDistanceDelta(
            18.5204, 73.8567, 18.5205, 73.8568, 50f
        )
        assertEquals(0.0, distance, 0.0)
    }

    @Test fun gpsWalkDistanceRejectsTeleportSpikes() {
        val distance = CoreLogic.acceptedWalkDistanceDelta(
            18.5204, 73.8567, 18.5300, 73.8600, 5f
        )
        assertEquals(0.0, distance, 0.0)
    }

    @Test fun gpsWalkDistanceAcceptsNormalWalkingSegments() {
        val distance = CoreLogic.acceptedWalkDistanceDelta(
            18.5204, 73.8567, 18.5205, 73.8568, 5f
        )
        assertEquals(true, distance in 0.5..80.0)
    }

}
