package com.avinash.chronos.data

/** The same minute-bucket max merge rule used by the project FRD. */
object CoreLogic {
    fun mergeMinuteSteps(phone: Map<String, Int>, watch: Map<String, Int>): Int =
        (phone.keys + watch.keys).sumOf { minute -> maxOf(phone[minute] ?: 0, watch[minute] ?: 0) }

    fun estimatedDistanceMeters(steps: Int, heightCm: Double): Double =
        steps.coerceAtLeast(0) * heightCm.coerceIn(80.0, 250.0) * 0.415 / 100.0

    fun estimatedCalories(met: Double, weightKg: Double, durationMinutes: Double): Double =
        met.coerceAtLeast(0.0) * weightKg.coerceIn(20.0, 300.0) * (durationMinutes.coerceAtLeast(0.0) / 60.0)
    
    /** Converts cumulative stopwatch lap totals into individual split durations. */
    fun stopwatchLapSplits(cumulativeTotalsMs: List<Long>): List<Long> =
        cumulativeTotalsMs.mapIndexed { index, total ->
            (total - (if (index == 0) 0L else cumulativeTotalsMs[index - 1])).coerceAtLeast(0L)
        }
}
