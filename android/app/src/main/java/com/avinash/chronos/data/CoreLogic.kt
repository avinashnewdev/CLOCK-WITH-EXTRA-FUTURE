package com.avinash.chronos.data

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.Instant
import kotlin.math.sqrt

/** Low-power fallback when Android does not expose TYPE_STEP_DETECTOR. */
class AccelerometerStepDetector(
    private val thresholdMetersPerSecondSquared: Float = 1.5f,
    private val minimumStepIntervalNanos: Long = 300_000_000L,
    private val gravitySmoothing: Float = 0.8f
) {
    private var initialized = false
    private var gravityX = 0f
    private var gravityY = 0f
    private var gravityZ = 0f
    private var aboveThreshold = false
    private var lastStepNanos = Long.MIN_VALUE

    init {
        require(thresholdMetersPerSecondSquared > 0f)
        require(minimumStepIntervalNanos >= 0L)
        require(gravitySmoothing in 0f..0.99f)
    }

    /** Returns true only for a filtered acceleration peak outside the step cooldown. */
    fun onSample(x: Float, y: Float, z: Float, timestampNanos: Long): Boolean {
        if (!x.isFinite() || !y.isFinite() || !z.isFinite() || timestampNanos <= 0L) return false
        if (!initialized) {
            gravityX = x; gravityY = y; gravityZ = z
            initialized = true
            return false
        }
        gravityX = gravitySmoothing * gravityX + (1f - gravitySmoothing) * x
        gravityY = gravitySmoothing * gravityY + (1f - gravitySmoothing) * y
        gravityZ = gravitySmoothing * gravityZ + (1f - gravitySmoothing) * z
        val dx = x - gravityX
        val dy = y - gravityY
        val dz = z - gravityZ
        val magnitude = sqrt(dx * dx + dy * dy + dz * dz)
        if (!aboveThreshold && magnitude >= thresholdMetersPerSecondSquared) {
            aboveThreshold = true
            val outsideCooldown = lastStepNanos == Long.MIN_VALUE ||
                (timestampNanos >= lastStepNanos && timestampNanos - lastStepNanos >= minimumStepIntervalNanos)
            if (outsideCooldown) {
                lastStepNanos = timestampNanos
                return true
            }
        } else if (aboveThreshold && magnitude < thresholdMetersPerSecondSquared * 0.6f) {
            aboveThreshold = false
        }
        return false
    }

    fun reset() {
        initialized = false
        gravityX = 0f; gravityY = 0f; gravityZ = 0f
        aboveThreshold = false
        lastStepNanos = Long.MIN_VALUE
    }
}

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

    fun isValidWearStepMinute(minuteEpoch: Long, steps: Int, nowMinuteEpoch: Long): Boolean =
        minuteEpoch > 0L && nowMinuteEpoch > 0L &&
            minuteEpoch in (nowMinuteEpoch - 35L * 24L * 60L)..(nowMinuteEpoch + 2L) && steps in 1..4_000

    fun estimatedDistanceMeters(steps: Int, heightCm: Double): Double =
        steps.coerceAtLeast(0) * heightCm.coerceIn(80.0, 250.0) * 0.415 / 100.0
    
    /** Average walking-session speed in km/h; invalid or unfinished sessions have no speed. */
    /** 12-second breathing cycle: 4 seconds inhale, 4 hold, 4 exhale. */
    fun breathingPhaseIndex(elapsedSeconds: Long): Int =
        ((elapsedSeconds.coerceAtLeast(0L) % 12L) / 4L).toInt()

    data class SleepSummary(
        val nightsRecorded: Int,
        val averageMinutesPerNight: Long?,
        val goalNights: Int,
        val latestNightMinutes: Long?
    )

    /**
     * Summarizes only valid, completed local sleep logs ending in the last seven calendar days.
     * Each wake date counts once; multiple sessions on a date are capped at 24 hours.
     */
    fun sleepSummary(
        history: List<SleepItem>,
        now: Instant = Instant.now(),
        zoneId: ZoneId = ZoneId.systemDefault(),
        goalHours: Int
    ): SleepSummary {
        val today = now.atZone(zoneId).toLocalDate()
        val firstDate = today.minusDays(6)
        val nowMs = now.toEpochMilli()
        val minutesByWakeDate = history.mapNotNull { item ->
            if (item.startAtMs <= 0L || item.endAtMs <= item.startAtMs || item.endAtMs > nowMs) {
                return@mapNotNull null
            }
            val minutes = (item.endAtMs - item.startAtMs) / 60_000L
            if (minutes !in 1L..1_440L) return@mapNotNull null
            val wakeDate = Instant.ofEpochMilli(item.endAtMs).atZone(zoneId).toLocalDate()
            if (wakeDate !in firstDate..today) null else wakeDate to minutes
        }.groupBy({ it.first }, { it.second })
            .mapValues { (_, sessions) -> sessions.sum().coerceAtMost(1_440L) }

        val nights = minutesByWakeDate.values
        val latestDate = minutesByWakeDate.keys.maxOrNull()
        val totalMinutes = nights.sum()
        val average = if (nights.isEmpty()) null else totalMinutes / nights.size
        return SleepSummary(
            nightsRecorded = nights.size,
            averageMinutesPerNight = average,
            goalNights = nights.count { it >= goalHours.coerceIn(4, 12) * 60L },
            latestNightMinutes = latestDate?.let(minutesByWakeDate::get)
        )
    }

    fun averageWalkSpeedKmh(distanceMeters: Double, elapsedMs: Long): Double? {
        if (!distanceMeters.isFinite() || distanceMeters <= 0.0 || elapsedMs <= 0L) return null
        val speed = distanceMeters / 1_000.0 / (elapsedMs / 3_600_000.0)
        return speed.takeIf { it.isFinite() && it in 0.05..60.0 }
    }

    fun estimatedCalories(met: Double, weightKg: Double, durationMinutes: Double): Double =
        met.coerceAtLeast(0.0) * weightKg.coerceIn(20.0, 300.0) * (durationMinutes.coerceAtLeast(0.0) / 60.0)
    
    /** Converts cumulative stopwatch lap totals into individual split durations. */
    fun stopwatchLapSplits(cumulativeTotalsMs: List<Long>): List<Long> =
        cumulativeTotalsMs.mapIndexed { index, total ->
            (total - (if (index == 0) 0L else cumulativeTotalsMs[index - 1])).coerceAtLeast(0L)
        }
    
    /** HTML-compatible MET calorie estimate: MET × body weight (kg) × duration (hours). */
    fun estimateWorkoutCalories(weightKg: Double, durationMinutes: Double, met: Double): Int {
        val safeWeight = weightKg.takeIf { it.isFinite() && it in 20.0..350.0 } ?: return 0
        val safeMinutes = durationMinutes.takeIf { it.isFinite() && it > 0.0 } ?: return 0
        val safeMet = met.takeIf { it.isFinite() && it in 1.0..20.0 } ?: return 0
        return kotlin.math.round(safeMet * safeWeight * safeMinutes / 60.0).toInt().coerceAtLeast(0)
    }

    /**
     * Matches the HTML step-calorie estimate: 3.5 MET walking and 9.8 MET running.
     * Invalid weights contribute zero; duration values are bounded to one day each.
     */
    fun estimateStepCalories(weightKg: Double, walkingSeconds: Long, runningSeconds: Long): Double {
        val weight = weightKg.takeIf { it.isFinite() && it in 20.0..350.0 } ?: return 0.0
        val walk = walkingSeconds.coerceIn(0L, 86_400L)
        val run = runningSeconds.coerceIn(0L, 86_400L)
        return ((3.5 * weight * walk + 9.8 * weight * run) / 3_600.0).coerceAtLeast(0.0)
    }

    fun bmiValue(weightKg: Double, heightCm: Double): Double? {
        if (!weightKg.isFinite() || !heightCm.isFinite() ||
            weightKg !in 20.0..350.0 || heightCm !in 80.0..250.0
        ) return null
        val heightMeters = heightCm / 100.0
        return weightKg / (heightMeters * heightMeters)
    }

    fun bmiCategory(bmi: Double): String = when {
        !bmi.isFinite() || bmi <= 0.0 -> "Unavailable"
        bmi < 18.5 -> "Underweight"
        bmi < 25.0 -> "Normal"
        bmi < 30.0 -> "Overweight"
        else -> "Obese"
    }

    fun estimatedStepLengthCm(heightCm: Double): Double? =
        if (heightCm.isFinite() && heightCm in 80.0..250.0) heightCm * 0.415 else null

    /** Real step cadence wins; a recent Activity Recognition transition is only a fallback. */
    fun resolveStepActivity(cadenceActivity: String, recognizedActivity: String, recognizedAtMs: Long, nowMs: Long, maxAgeMs: Long = 180_000L): String {
        if (cadenceActivity == "walk" || cadenceActivity == "run") return cadenceActivity
        if (recognizedAtMs <= 0L || maxAgeMs <= 0L || nowMs < recognizedAtMs || nowMs - recognizedAtMs > maxAgeMs) return "idle"
        return recognizedActivity.takeIf { it == "walk" || it == "run" } ?: "idle"
    }

    /** Mirrors the HTML cadence rule using real step timestamps from the hardware detector. */
    fun classifyStepCadence(recentSteps: Int, windowSeconds: Int = 5): String {
        if (recentSteps <= 0 || windowSeconds <= 0) return "idle"
        return if (recentSteps.toDouble() / windowSeconds < 2.6) "walk" else "run"
    }

    /** Haversine distance for GPS walk samples; ignores inaccurate fixes and teleport spikes. */
    /**
     * Pure gate for GPS fixes. Mock-location tests can exercise stale timestamps,
     * poor accuracy and teleport spikes without a live location provider.
     */
    fun isAcceptableWalkLocationFix(
        hasElapsedRealtimeTimestamp: Boolean,
        fixAgeNanos: Long,
        maxFixAgeNanos: Long,
        accuracyMeters: Float,
        distanceFromPreviousMeters: Float? = null
    ): Boolean {
        if (hasElapsedRealtimeTimestamp &&
            (fixAgeNanos < 0L || maxFixAgeNanos <= 0L || fixAgeNanos > maxFixAgeNanos)
        ) return false
        if (!accuracyMeters.isFinite() || accuracyMeters < 0f || accuracyMeters > 35f) return false
        if (distanceFromPreviousMeters != null &&
            (!distanceFromPreviousMeters.isFinite() ||
                distanceFromPreviousMeters < 0f ||
                distanceFromPreviousMeters > 80f)
        ) return false
        return true
    }

    fun acceptedWalkDistanceDelta(
        previousLatitude: Double,
        previousLongitude: Double,
        latitude: Double,
        longitude: Double,
        accuracyMeters: Float
    ): Double {
        if (!accuracyMeters.isFinite() || accuracyMeters > 35f) return 0.0
        val earthRadius = 6_371_000.0
        val lat1 = Math.toRadians(previousLatitude)
        val lat2 = Math.toRadians(latitude)
        val deltaLat = Math.toRadians(latitude - previousLatitude)
        val deltaLon = Math.toRadians(longitude - previousLongitude)
        val a = kotlin.math.sin(deltaLat / 2) * kotlin.math.sin(deltaLat / 2) +
            kotlin.math.cos(lat1) * kotlin.math.cos(lat2) *
            kotlin.math.sin(deltaLon / 2) * kotlin.math.sin(deltaLon / 2)
        val distance = 2 * earthRadius * kotlin.math.asin(kotlin.math.sqrt(a.coerceIn(0.0, 1.0)))
        return if (distance in 0.5..80.0) distance else 0.0
    }

    /** Converts an Activity Recognition elapsed-realtime timestamp to wall time without treating delayed events as current. */
    fun wallClockMillisForElapsedEvent(wallNowMs: Long, elapsedNowNanos: Long, eventElapsedNanos: Long): Long? {
        if (wallNowMs <= 0L || elapsedNowNanos <= 0L || eventElapsedNanos <= 0L || eventElapsedNanos > elapsedNowNanos) return null
        val ageMs = (elapsedNowNanos - eventElapsedNanos) / 1_000_000L
        return (wallNowMs - ageMs).takeIf { it > 0L && it <= wallNowMs }
    }

    fun shouldRecordActivityMotion(activity: String, entering: Boolean): Boolean =
        entering && (activity == "walk" || activity == "run")

    /** HTML prototype challenge thresholds: 15 shakes and 20 walking steps. */
    fun isAlarmChallengeComplete(challenge: String, completedCount: Int): Boolean = when (challenge) {
        "shake" -> completedCount >= 15
        "walk" -> completedCount >= 20
        else -> false
    }

    fun isAlarmMathAnswerCorrect(entered: String, expectedAnswer: Int): Boolean =
        expectedAnswer > 0 && entered.trim().toIntOrNull() == expectedAnswer

    /** Normalize manually entered emergency numbers without changing the country-code prefix. */
    fun normalizeDialNumber(raw: String): String {
        val trimmed = raw.trim()
        val digits = trimmed.filter { it in '0'..'9' }
        return (if (trimmed.startsWith('+')) "+" else "") + digits
    }

    fun isValidDialNumber(raw: String): Boolean {
        val trimmed = raw.trim()
        val allowed = trimmed.all { it in '0'..'9' || it in "+ -()" }
        val plusCount = trimmed.count { it == '+' }
        val normalized = normalizeDialNumber(trimmed)
        val digitCount = normalized.count { it in '0'..'9' }
        return allowed && plusCount <= 1 && (plusCount == 0 || trimmed.startsWith('+')) && digitCount in 7..15
    }

    /** Serializes validated local walk coordinates for a native map line. No route data is uploaded by this helper. */
    fun walkRouteGeoJson(points: List<WalkRoutePoint>): String? {
        val valid = points.filter { point ->
            point.latitude.isFinite() && point.latitude in -90.0..90.0 &&
                point.longitude.isFinite() && point.longitude in -180.0..180.0
        }
        if (valid.size < 2) return null
        val coordinates = valid.joinToString(",") { point ->
            "[${point.longitude},${point.latitude}]"
        }
        return """{"type":"Feature","properties":{"kind":"fitclock-walk-route"},"geometry":{"type":"LineString","coordinates":[$coordinates]}}"""
    }

    /** One-time daily goal notification gate; never fires for invalid goals or duplicate notifications. */
    fun shouldNotifyStepGoal(todaySteps: Long, goal: Long, alreadyNotifiedToday: Boolean): Boolean =
        goal > 0L && todaySteps >= goal && !alreadyNotifiedToday

    /** Restore sensor tracking only when the saved toggle, privacy gate and runtime permission allow it. */
    fun shouldRestoreStepTracking(trackingEnabled: Boolean, motionPrivacyEnabled: Boolean, activityRecognitionGranted: Boolean): Boolean =
        trackingEnabled && motionPrivacyEnabled && activityRecognitionGranted

    /** A reminder must not infer inactivity from a stale service left behind by reboot or process death. */
    fun isRecentServiceHeartbeat(nowMs: Long, lastHeartbeatMs: Long, maxAgeMs: Long = 180_000L): Boolean =
        maxAgeMs > 0L && lastHeartbeatMs > 0L && nowMs >= lastHeartbeatMs &&
            nowMs - lastHeartbeatMs <= maxAgeMs

    /** True only inside the user's configured waking interval; also supports overnight sleep schedules. */
    fun isWithinWakingHours(current: LocalTime, wake: LocalTime, bedtime: LocalTime): Boolean {
        if (wake == bedtime) return true
        return if (wake < bedtime) !current.isBefore(wake) && current.isBefore(bedtime)
        else !current.isBefore(wake) || current.isBefore(bedtime)
    }

    /** Smart wake only fires early when real step activity is recent and inside the configured window. */
    fun shouldSmartWakeFire(
        nowMs: Long,
        scheduledAtMs: Long,
        lastMotionAtMs: Long,
        windowMinutes: Int,
        recentMotionMillis: Long = 120_000L
    ): Boolean {
        if (nowMs >= scheduledAtMs) return true
        if (windowMinutes <= 0 || lastMotionAtMs <= 0L) return false
        val windowStart = scheduledAtMs - windowMinutes.coerceIn(0, 45) * 60_000L
        return lastMotionAtMs in windowStart..nowMs &&
            nowMs - lastMotionAtMs <= recentMotionMillis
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
    
    /** Matches the HTML calendar recurrence rules (daily, weekday, day-of-month, yearly date). */
    fun eventOccursOn(event: CalendarEventItem, date: LocalDate): Boolean {
        val base = runCatching { LocalDate.parse(event.date) }.getOrNull() ?: return false
        if (date < base) return false
        return when (event.repeat) {
            "daily" -> true
            "weekly" -> date.dayOfWeek == base.dayOfWeek
            "monthly" -> date.dayOfMonth == base.dayOfMonth
            "yearly" -> date.dayOfMonth == base.dayOfMonth && date.month == base.month
            else -> date == base
        }
    }

    /** Next event reminder instant, using the device's local time zone. All-day events are excluded like the HTML app. */
    fun nextEventReminderAtMillis(event: CalendarEventItem, nowMillis: Long): Long? {
        if (event.allDay || event.startTime.isBlank()) return null
        val base = runCatching { LocalDate.parse(event.date) }.getOrNull() ?: return null
        val start = runCatching { LocalTime.parse(event.startTime) }.getOrNull() ?: return null
        val reminder = event.reminderMinutes.coerceIn(0, 1440)
        // The HTML reminder loop skips a reminder that would fall on the previous date.
        if (start.hour * 60 + start.minute < reminder) return null
        val zone = ZoneId.systemDefault()
        val today = Instant.ofEpochMilli(nowMillis).atZone(zone).toLocalDate()
        var candidate = if (today < base) base else today
        repeat(3660) {
            if (eventOccursOn(event, candidate)) {
                val trigger = candidate.atTime(start).atZone(zone).minusMinutes(reminder.toLong()).toInstant().toEpochMilli()
                if (trigger > nowMillis) return trigger
            }
            candidate = candidate.plusDays(1)
        }
        return null
    }

    /**
     * Returns the next daily habit reminder. Like the source prototype, a reminder is
     * skipped for today once the habit is complete or its reminder time has passed.
     */
    fun nextHabitReminderAtMillis(
        reminderTime: String,
        completedToday: Boolean,
        nowMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long? {
        val time = runCatching { LocalTime.parse(reminderTime) }.getOrNull() ?: return null
        val now = Instant.ofEpochMilli(nowMillis).atZone(zoneId)
        var date = now.toLocalDate()
        var trigger = date.atTime(time).atZone(zoneId).toInstant().toEpochMilli()
        if (completedToday || trigger <= nowMillis) {
            date = date.plusDays(1)
            trigger = date.atTime(time).atZone(zoneId).toInstant().toEpochMilli()
        }
        return trigger.takeIf { it > nowMillis }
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
