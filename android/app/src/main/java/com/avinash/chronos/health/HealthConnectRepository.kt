package com.avinash.chronos.health

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.time.TimeRangeFilter
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** Read-only Health Connect integration. Health values are never written or fabricated. */
object HealthConnectRepository {
    const val PROVIDER_PACKAGE_NAME = "com.google.android.apps.healthdata"
    const val STEP_READ_PERMISSION = "android.permission.health.READ_STEPS"

    val stepReadPermissions: Set<String> =
        setOf(HealthPermission.getReadPermission(StepsRecord::class))

    fun sdkStatus(context: Context): Int =
        HealthConnectClient.getSdkStatus(context, PROVIDER_PACKAGE_NAME)

    suspend fun hasStepReadPermission(context: Context): Boolean {
        val client = HealthConnectClient.getOrCreate(context)
        return STEP_READ_PERMISSION in client.permissionController.getGrantedPermissions()
    }

    /**
     * Returns Health Connect's aggregated total for today's local calendar day.
     * aggregate() intentionally avoids summing raw source records and their duplicates.
     */
    suspend fun readTodaySteps(
        context: Context,
        now: Instant = Instant.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long {
        check(sdkStatus(context) == HealthConnectClient.SDK_AVAILABLE) {
            "Health Connect is unavailable or needs an update."
        }
        val client = HealthConnectClient.getOrCreate(context)
        check(STEP_READ_PERMISSION in client.permissionController.getGrantedPermissions()) {
            "Health Connect step permission has not been granted."
        }
        val (start, end) = todayRange(now, zoneId)
        val response = client.aggregate(
            AggregateRequest(
                metrics = setOf(StepsRecord.COUNT_TOTAL),
                timeRangeFilter = TimeRangeFilter.between(start, end)
            )
        )
        return (response[StepsRecord.COUNT_TOTAL] ?: 0L).coerceAtLeast(0L)
    }

    internal fun todayRange(now: Instant, zoneId: ZoneId): Pair<Instant, Instant> {
        val start = LocalDate.ofInstant(now, zoneId).atStartOfDay(zoneId).toInstant()
        return start to now
    }
}
