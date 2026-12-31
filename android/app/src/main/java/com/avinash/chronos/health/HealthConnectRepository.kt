package com.avinash.chronos.health

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.HeartRateRecord
import androidx.health.connect.client.records.OxygenSaturationRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** Read-only Health Connect integration. Health values are never written or fabricated. */
object HealthConnectRepository {
    const val PROVIDER_PACKAGE_NAME = "com.google.android.apps.healthdata"
    const val STEP_READ_PERMISSION = "android.permission.health.READ_STEPS"
    const val HEART_RATE_READ_PERMISSION = "android.permission.health.READ_HEART_RATE"
    const val OXYGEN_SATURATION_READ_PERMISSION = "android.permission.health.READ_OXYGEN_SATURATION"

    val stepReadPermissions: Set<String> =
        setOf(HealthPermission.getReadPermission(StepsRecord::class))

    val readPermissions: Set<String> = setOf(
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(HeartRateRecord::class),
        HealthPermission.getReadPermission(OxygenSaturationRecord::class)
    )

    data class TodayVitals(
        val steps: Long?,
        val averageHeartRateBpm: Long?,
        val latestOxygenSaturationPercent: Double?
    )

    fun sdkStatus(context: Context): Int =
        HealthConnectClient.getSdkStatus(context, PROVIDER_PACKAGE_NAME)

    suspend fun grantedReadPermissions(context: Context): Set<String> {
        val client = HealthConnectClient.getOrCreate(context)
        return client.permissionController.getGrantedPermissions().intersect(readPermissions)
    }

    suspend fun hasStepReadPermission(context: Context): Boolean =
        STEP_READ_PERMISSION in grantedReadPermissions(context)

    suspend fun hasAnyReadPermission(context: Context): Boolean =
        grantedReadPermissions(context).isNotEmpty()

    /**
     * Returns only records supplied by Health Connect for today's local calendar day.
     * Steps use the aggregate API to avoid adding duplicate source records. Heart rate is
     * a daily aggregate and oxygen saturation is the latest instantaneous measurement.
     * A metric remains null when no permission or no source record is available.
     */
    suspend fun readTodayVitals(
        context: Context,
        now: Instant = Instant.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): TodayVitals {
        check(sdkStatus(context) == HealthConnectClient.SDK_AVAILABLE) {
            "Health Connect is unavailable or needs an update."
        }
        val client = HealthConnectClient.getOrCreate(context)
        val granted = client.permissionController.getGrantedPermissions()
        val (start, end) = todayRange(now, zoneId)
        val range = TimeRangeFilter.between(start, end)

        val steps = if (STEP_READ_PERMISSION in granted) {
            val response = client.aggregate(
                AggregateRequest(
                    metrics = setOf(StepsRecord.COUNT_TOTAL),
                    timeRangeFilter = range
                )
            )
            (response[StepsRecord.COUNT_TOTAL] ?: 0L).coerceAtLeast(0L)
        } else null

        val averageHeartRate = if (HEART_RATE_READ_PERMISSION in granted) {
            val response = client.aggregate(
                AggregateRequest(
                    metrics = setOf(HeartRateRecord.BPM_AVG),
                    timeRangeFilter = range
                )
            )
            response[HeartRateRecord.BPM_AVG]?.takeIf { it in 1L..300L }
        } else null

        val latestOxygenSaturation = if (OXYGEN_SATURATION_READ_PERMISSION in granted) {
            val response = client.readRecords(
                ReadRecordsRequest(
                    recordType = OxygenSaturationRecord::class,
                    timeRangeFilter = range,
                    ascendingOrder = false,
                    pageSize = 1
                )
            )
            response.records.firstOrNull()?.percentage?.value
                ?.takeIf { it.isFinite() && it in 0.0..100.0 }
        } else null

        return TodayVitals(steps, averageHeartRate, latestOxygenSaturation)
    }

    suspend fun readTodaySteps(
        context: Context,
        now: Instant = Instant.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long {
        return readTodayVitals(context, now, zoneId).steps
            ?: error("Health Connect step permission has not been granted.")
    }

    internal fun todayRange(now: Instant, zoneId: ZoneId): Pair<Instant, Instant> {
        val start = LocalDate.ofInstant(now, zoneId).atStartOfDay(zoneId).toInstant()
        return start to now
    }
}
