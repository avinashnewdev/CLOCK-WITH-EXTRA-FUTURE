package com.avinash.chronos.calendar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.ZoneId

class CalendarProviderRepositoryTest {
    @Test fun mapsTimedCalendarOccurrenceIntoDeviceLocalTime() {
        val zone = ZoneId.of("Asia/Kolkata")
        val begin = Instant.parse("2026-12-31T04:30:00Z").toEpochMilli()
        val end = Instant.parse("2026-12-31T05:45:00Z").toEpochMilli()
        val event = CalendarProviderRepository.mapInstance(
            eventId = 45L, title = "Doctor appointment", beginMillis = begin,
            endMillis = end, allDay = false, zone = zone
        )!!
        assertEquals("2026-12-31", event.date)
        assertEquals("10:00", event.startTime)
        assertEquals("11:15", event.endTime)
        assertEquals(false, event.allDay)
        assertEquals(CalendarProviderRepository.DEVICE_CALENDAR_CATEGORY, event.category)
        assertTrue(event.id < 0L)
    }

    @Test fun mapsAllDayEventsUsingUtcDateToAvoidTimezoneShift() {
        val begin = Instant.parse("2026-12-31T00:00:00Z").toEpochMilli()
        val end = Instant.parse("2027-01-01T00:00:00Z").toEpochMilli()
        val event = CalendarProviderRepository.mapInstance(
            eventId = 46L, title = "New Year's Eve", beginMillis = begin,
            endMillis = end, allDay = true, zone = ZoneId.of("Asia/Kolkata")
        )!!
        assertEquals("2026-12-31", event.date)
        assertEquals("00:00", event.startTime)
        assertEquals("23:59", event.endTime)
        assertEquals(true, event.allDay)
    }

    @Test fun recurringOccurrencesReceiveStableDistinctReadOnlyIds() {
        val zone = ZoneId.of("UTC")
        val first = Instant.parse("2026-12-31T09:00:00Z").toEpochMilli()
        val second = Instant.parse("2027-01-01T09:00:00Z").toEpochMilli()
        val a = CalendarProviderRepository.mapInstance(47L, "Daily meeting", first, first + 3_600_000L, false, zone)!!
        val b = CalendarProviderRepository.mapInstance(47L, "Daily meeting", second, second + 3_600_000L, false, zone)!!
        assertNotEquals(a.id, b.id)
        assertTrue(a.id < 0L && b.id < 0L)
    }

    @Test fun rejectsInvalidProviderRows() {
        assertNull(CalendarProviderRepository.mapInstance(
            eventId = 0L, title = "Invalid", beginMillis = 1L, endMillis = 2L,
            allDay = false, zone = ZoneId.of("UTC")
        ))
        assertNull(CalendarProviderRepository.mapInstance(
            eventId = 10L, title = "Invalid", beginMillis = 4L, endMillis = 3L,
            allDay = false, zone = ZoneId.of("UTC")
        ))
    }
}
