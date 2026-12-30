package com.avinash.chronos.data

import java.time.LocalDate

/** The same minute-bucket max merge rule used by the project FRD. */
data class HabitStreakStats(
    val currentStreak: Int,
    val longestStreak: Int,
    val completionPercent30Days: Int,
    val completedToday: Boolean
)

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
    
    /** Computes the next persisted timer state when its deadline is delivered. */
    fun completeTimer(timer: TimerItem, nowMs: Long): TimerItem {
        if (timer.focusMode) {
            val nextPhase = if (timer.focusPhase == "work") "break" else "work"
            val nextCycles = if (timer.focusPhase == "work") timer.focusCycles + 1 else timer.focusCycles
            val nextDuration = if (nextPhase == "break") 5L * 60_000L else timer.focusWorkMinutes.coerceIn(25, 50) * 60_000L
            return timer.copy(
                label = if (nextPhase == "break") "Focus · Break" else "Focus · Work",
                durationMs = nextDuration,
                endAtMs = nowMs + nextDuration,
                remainingMs = nextDuration,
                running = true,
                repeatRemaining = -1,
                tone = "rise",
                vibrationMode = "on",
                volume = 50,
                soundDurationSeconds = 120,
                focusPhase = nextPhase,
                focusCycles = nextCycles
            )
        }
        val repeatsAgain = timer.repeatRemaining != 0
        val repeatsLeft = when {
            timer.repeatRemaining == -1 -> -1
            timer.repeatRemaining > 0 -> timer.repeatRemaining - 1
            else -> 0
        }
        return if (repeatsAgain) {
            timer.copy(
                running = true,
                endAtMs = nowMs + timer.durationMs,
                remainingMs = timer.durationMs,
                repeatRemaining = repeatsLeft
            )
        } else {
            timer.copy(running = false, endAtMs = 0L, remainingMs = 0L)
        }
    }
    
    /** Mirrors the HTML habit streak and rolling 30-day completion calculation. */
    fun habitStreakStats(
        completedDays: Set<String>,
        startDate: LocalDate,
        today: LocalDate = LocalDate.now()
    ): HabitStreakStats {
        val validDays = completedDays.mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }.toSet()
        val completedToday = today in validDays
        var cursor: LocalDate? = when {
            completedToday -> today
            today.minusDays(1) in validDays -> today.minusDays(1)
            else -> null
        }
        var current = 0
        while (cursor != null && cursor in validDays) {
            current++
            cursor = cursor.minusDays(1)
        }

        var longest = 0
        var run = 0
        var previous: LocalDate? = null
        validDays.sorted().forEach { day ->
            run = if (previous != null && previous!!.plusDays(1) == day) run + 1 else 1
            if (run > longest) longest = run
            previous = day
        }

        var daysInWindow = 0
        var doneInWindow = 0
        for (offset in 0 until 30) {
            val day = today.minusDays(offset.toLong())
            if (day < startDate) break
            daysInWindow++
            if (day in validDays) doneInWindow++
        }
        val percent = if (daysInWindow == 0) 0 else kotlin.math.round(doneInWindow * 100.0 / daysInWindow).toInt()
        return HabitStreakStats(current, longest, percent, completedToday)
    }
}
