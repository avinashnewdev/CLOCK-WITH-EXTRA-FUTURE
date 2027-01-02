package com.avinash.chronos.calendar

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import com.avinash.chronos.data.CalendarEventItem
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlin.math.abs

/**
 * Read-only view of Android's calendar provider. Instances expands recurring events so each
 * occurrence can be shown in the selected month. FITCLOCK never writes provider data.
 */
object CalendarProviderRepository {
    const val DEVICE_CALENDAR_CATEGORY = "Device calendar"
    private const val MAX_IMPORTED_OCCURRENCES = 500

    fun queryEvents(
        context: Context,
        startDate: LocalDate,
        endDateExclusive: LocalDate
    ): List<CalendarEventItem> {
        require(endDateExclusive > startDate) { "Calendar range must be non-empty." }
        check(
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) ==
                PackageManager.PERMISSION_GRANTED
        ) { "Allow calendar access to sync device events." }

        val zone = ZoneId.systemDefault()
        val beginMillis = startDate.atStartOfDay(zone).toInstant().toEpochMilli()
        val endMillis = endDateExclusive.atStartOfDay(zone).toInstant().toEpochMilli()
        val uri = CalendarContract.Instances.CONTENT_URI.buildUpon()
            .appendPath(beginMillis.toString())
            .appendPath(endMillis.toString())
            .build()
        val projection = arrayOf(
            CalendarContract.Instances.EVENT_ID,
            CalendarContract.Instances.TITLE,
            CalendarContract.Instances.BEGIN,
            CalendarContract.Instances.END,
            CalendarContract.Instances.ALL_DAY
        )
        val output = ArrayList<CalendarEventItem>()
        context.contentResolver.query(uri, projection, null, null, "${CalendarContract.Instances.BEGIN} ASC")
            ?.use { cursor ->
                val idColumn = cursor.getColumnIndexOrThrow(CalendarContract.Instances.EVENT_ID)
                val titleColumn = cursor.getColumnIndexOrThrow(CalendarContract.Instances.TITLE)
                val beginColumn = cursor.getColumnIndexOrThrow(CalendarContract.Instances.BEGIN)
                val endColumn = cursor.getColumnIndexOrThrow(CalendarContract.Instances.END)
                val allDayColumn = cursor.getColumnIndexOrThrow(CalendarContract.Instances.ALL_DAY)
                while (cursor.moveToNext() && output.size < MAX_IMPORTED_OCCURRENCES) {
                    mapInstance(
                        eventId = cursor.getLong(idColumn),
                        title = cursor.getString(titleColumn).orEmpty(),
                        beginMillis = cursor.getLong(beginColumn),
                        endMillis = cursor.getLong(endColumn),
                        allDay = cursor.getInt(allDayColumn) != 0,
                        zone = zone
                    )?.let(output::add)
                }
            }
        return output.distinctBy { it.id }.sortedWith(
            compareBy<CalendarEventItem> { it.date }.thenBy { it.startTime }.thenBy { it.title }
        )
    }

    /** Pure mapping helper shared with unit tests; negative IDs keep provider rows read-only in the UI. */
    internal fun mapInstance(
        eventId: Long,
        title: String,
        beginMillis: Long,
        endMillis: Long,
        allDay: Boolean,
        zone: ZoneId
    ): CalendarEventItem? {
        if (eventId <= 0L || beginMillis <= 0L || endMillis < beginMillis) return null
        val start = if (allDay) {
            Instant.ofEpochMilli(beginMillis).atZone(ZoneOffset.UTC)
        } else {
            Instant.ofEpochMilli(beginMillis).atZone(zone)
        }
        val end = if (allDay) {
            Instant.ofEpochMilli(endMillis).atZone(ZoneOffset.UTC)
        } else {
            Instant.ofEpochMilli(endMillis).atZone(zone)
        }
        val hash = abs("${eventId}@${beginMillis}".hashCode().toLong()).coerceAtLeast(1L)
        return CalendarEventItem(
            id = -hash,
            title = title.trim().ifBlank { "Untitled event" }.take(180),
            date = start.toLocalDate().toString(),
            category = DEVICE_CALENDAR_CATEGORY,
            description = "Read-only event from the device calendar.",
            startTime = if (allDay) "00:00" else start.toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm")),
            endTime = if (allDay) "23:59" else end.toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm")),
            repeat = "none",
            reminderMinutes = 0,
            allDay = allDay,
            important = false,
            color = "#64748B"
        )
    }
}
