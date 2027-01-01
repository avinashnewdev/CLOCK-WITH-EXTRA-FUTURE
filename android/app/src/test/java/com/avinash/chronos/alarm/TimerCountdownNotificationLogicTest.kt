package com.avinash.chronos.alarm

import com.avinash.chronos.data.TimerItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TimerCountdownNotificationLogicTest {
    @Test
    fun remainingTimeUsesDeadlineForRunningAndPersistedValueForPausedTimers() {
        val running = TimerItem(label = "Run", durationMs = 60_000L, endAtMs = 95_000L, running = true)
        val paused = TimerItem(label = "Paused", durationMs = 60_000L, remainingMs = 12_345L)
        assertEquals(45_000L, TimerCountdownNotificationLogic.remainingMillis(running, 50_000L))
        assertEquals(0L, TimerCountdownNotificationLogic.remainingMillis(running, 100_000L))
        assertEquals(12_345L, TimerCountdownNotificationLogic.remainingMillis(paused, 50_000L))
    }

    @Test
    fun countdownFormatRoundsUpAndSupportsHours() {
        assertEquals("00:01", TimerCountdownNotificationLogic.formatCountdown(1L))
        assertEquals("01:00", TimerCountdownNotificationLogic.formatCountdown(60_000L))
        assertEquals("1:01:01", TimerCountdownNotificationLogic.formatCountdown(3_660_001L))
        assertEquals("00:00", TimerCountdownNotificationLogic.formatCountdown(-1L))
    }

    @Test
    fun pauseAndResumePreserveRemainingDuration() {
        val running = TimerItem(label = "Run", durationMs = 90_000L, endAtMs = 150_000L, running = true)
        val paused = TimerCountdownNotificationLogic.applyAction(
            running, TimerCountdownNotifications.ACTION_PAUSE, 100_000L
        )!!
        assertEquals(false, paused.running)
        assertEquals(0L, paused.endAtMs)
        assertEquals(50_000L, paused.remainingMs)

        val resumed = TimerCountdownNotificationLogic.applyAction(
            paused, TimerCountdownNotifications.ACTION_RESUME, 200_000L
        )!!
        assertEquals(true, resumed.running)
        assertEquals(250_000L, resumed.endAtMs)
        assertEquals(50_000L, resumed.remainingMs)
    }

    @Test
    fun resetRestoresOriginalDurationAndExtendAddsExactlyOneMinute() {
        val paused = TimerItem(label = "Paused", durationMs = 300_000L, remainingMs = 25_000L)
        val reset = TimerCountdownNotificationLogic.applyAction(
            paused, TimerCountdownNotifications.ACTION_RESET, 10_000L
        )!!
        assertEquals(false, reset.running)
        assertEquals(0L, reset.endAtMs)
        assertEquals(300_000L, reset.remainingMs)

        val extended = TimerCountdownNotificationLogic.applyAction(
            paused, TimerCountdownNotifications.ACTION_EXTEND, 10_000L
        )!!
        assertEquals(85_000L, extended.remainingMs)
    }

    @Test
    fun expiredOrInapplicableNotificationActionsAreIgnored() {
        val expired = TimerItem(label = "Expired", durationMs = 10_000L, endAtMs = 50_000L, running = true)
        assertNull(TimerCountdownNotificationLogic.applyAction(
            expired, TimerCountdownNotifications.ACTION_PAUSE, 50_000L
        ))
        assertNull(TimerCountdownNotificationLogic.applyAction(
            expired, TimerCountdownNotifications.ACTION_RESUME, 50_000L
        ))
        assertNull(TimerCountdownNotificationLogic.applyAction(expired, "unknown", 1L))
    }

    @Test
    fun extendingRunningTimerMovesDeadlineWithoutLosingRunningState() {
        val running = TimerItem(label = "Run", durationMs = 120_000L, endAtMs = 90_000L, running = true)
        val extended = TimerCountdownNotificationLogic.applyAction(
            running, TimerCountdownNotifications.ACTION_EXTEND, 30_000L
        )!!
        assertTrue(extended.running)
        assertEquals(120_000L, extended.remainingMs)
        assertEquals(150_000L, extended.endAtMs)
    }
}
