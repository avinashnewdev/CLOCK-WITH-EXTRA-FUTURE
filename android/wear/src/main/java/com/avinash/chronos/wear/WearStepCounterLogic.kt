package com.avinash.chronos.wear

/** Persistable snapshot of the watch sensor and its current UTC-minute bucket. */
data class WearStepSnapshot(
    val date: String,
    val rawCounter: Long,
    val dailySteps: Long,
    val minuteEpoch: Long,
    val minuteSteps: Int,
    val lastSampleAtMs: Long
)

data class WearStepUpdate(
    val snapshot: WearStepSnapshot,
    val addedSteps: Long
)

/** Pure counter rules so resets, midnight, and stale sensor callbacks are unit-testable. */
object WearStepCounterLogic {
    const val MAX_MINUTE_STEPS = 4_000
    const val MAX_SAMPLE_GAP_MS = 120_000L

    fun fromCounter(
        previous: WearStepSnapshot?,
        date: String,
        rawCounter: Long,
        minuteEpoch: Long,
        nowMs: Long
    ): WearStepUpdate {
        require(rawCounter >= 0L && minuteEpoch > 0L && nowMs > 0L)
        val sameDay = previous?.date == date
        val previousSampleAtMs = previous?.lastSampleAtMs ?: 0L
        val sampleFresh = sameDay && nowMs >= previousSampleAtMs &&
            nowMs - previousSampleAtMs <= MAX_SAMPLE_GAP_MS
        val rawMonotonic = sameDay && previous != null && rawCounter >= previous.rawCounter
        val delta = if (sampleFresh && rawMonotonic) rawCounter - previous!!.rawCounter else 0L
        val dailyBase = if (sameDay) previous!!.dailySteps else 0L
        val previousMinuteSteps = if (sameDay && previous!!.minuteEpoch == minuteEpoch) previous.minuteSteps else 0
        val bucketSteps = (previousMinuteSteps.toLong() + delta).coerceAtMost(MAX_MINUTE_STEPS.toLong()).toInt()
        val snapshot = WearStepSnapshot(
            date = date,
            rawCounter = rawCounter,
            dailySteps = dailyBase + delta,
            minuteEpoch = minuteEpoch,
            minuteSteps = bucketSteps,
            lastSampleAtMs = nowMs
        )
        return WearStepUpdate(snapshot, delta)
    }

    fun addDetectorStep(
        previous: WearStepSnapshot?,
        date: String,
        minuteEpoch: Long,
        nowMs: Long
    ): WearStepUpdate {
        require(minuteEpoch > 0L && nowMs > 0L)
        val sameDay = previous?.date == date
        val dailyBase = if (sameDay) previous!!.dailySteps else 0L
        val previousMinuteSteps = if (sameDay && previous!!.minuteEpoch == minuteEpoch) previous.minuteSteps else 0
        val snapshot = WearStepSnapshot(
            date = date,
            rawCounter = previous?.rawCounter ?: 0L,
            dailySteps = dailyBase + 1L,
            minuteEpoch = minuteEpoch,
            minuteSteps = (previousMinuteSteps + 1).coerceAtMost(MAX_MINUTE_STEPS),
            lastSampleAtMs = nowMs
        )
        return WearStepUpdate(snapshot, 1L)
    }
}
