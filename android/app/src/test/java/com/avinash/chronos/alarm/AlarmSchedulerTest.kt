package com.avinash.chronos.alarm

import com.avinash.chronos.data.AlarmItem
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

class AlarmSchedulerTest {
    private val originalTimeZone = TimeZone.getDefault()
    private val originalLocale = Locale.getDefault()

    @org.junit.Before
    fun useUtcForDeterministicAlarmDates() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        Locale.setDefault(Locale.US)
    }

    @After
    fun restoreDefaults() {
        TimeZone.setDefault(originalTimeZone)
        Locale.setDefault(originalLocale)
    }

    @Test
    fun dailyAlarmUsesTodayWhenFutureAndTomorrowWhenPast() {
        val now = millis(2027, Calendar.JANUARY, 1, 8, 0)
        val alarm = AlarmItem(hour = 9, minute = 15, repeat = "daily")
        assertEquals(millis(2027, Calendar.JANUARY, 1, 9, 15), AlarmScheduler.nextTriggerMillis(alarm, now))
        assertEquals(
            millis(2027, Calendar.JANUARY, 2, 9, 15),
            AlarmScheduler.nextTriggerMillis(alarm, millis(2027, Calendar.JANUARY, 1, 10, 0))
        )
    }

    @Test
    fun weekdayAlarmSkipsSaturdayAndSunday() {
        // 1 January 2027 is Friday; the 06:00 target on that day has already passed.
        val now = millis(2027, Calendar.JANUARY, 1, 8, 0)
        val alarm = AlarmItem(hour = 6, minute = 0, repeat = "weekdays")
        assertEquals(
            millis(2027, Calendar.JANUARY, 4, 6, 0),
            AlarmScheduler.nextTriggerMillis(alarm, now)
        )
    }

    @Test
    fun customDaysMaskUsesCalendarDayBits() {
        val now = millis(2027, Calendar.JANUARY, 1, 8, 0)
        val days = (1 shl Calendar.MONDAY) or (1 shl Calendar.WEDNESDAY)
        val alarm = AlarmItem(hour = 7, minute = 30, repeat = "custom", daysMask = days)
        assertEquals(
            millis(2027, Calendar.JANUARY, 4, 7, 30),
            AlarmScheduler.nextTriggerMillis(alarm, now)
        )
    }

    @Test
    fun dateAlarmOnlySchedulesAnUpcomingDate() {
        val alarm = AlarmItem(hour = 7, minute = 0, repeat = "date", date = "2027-01-03")
        assertEquals(
            millis(2027, Calendar.JANUARY, 3, 7, 0),
            AlarmScheduler.nextTriggerMillis(alarm, millis(2027, Calendar.JANUARY, 1, 8, 0))
        )
        assertEquals(
            null,
            AlarmScheduler.nextTriggerMillis(alarm, millis(2027, Calendar.JANUARY, 3, 8, 0))
        )
    }

    private fun millis(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long =
        Calendar.getInstance(TimeZone.getTimeZone("UTC"), Locale.US).apply {
            clear()
            set(year, month, day, hour, minute, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
}
