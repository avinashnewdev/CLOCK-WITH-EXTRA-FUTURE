package com.avinash.chronos.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.ZoneId

/** Persistent, on-device application records. No account or cloud sync is used. */
data class AlarmItem(
    val id: Long = System.currentTimeMillis(),
    val hour: Int,
    val minute: Int,
    val label: String = "Alarm",
    val repeat: String = "once", // once, daily, weekdays, custom
    val daysMask: Int = 0,
    val date: String = "",
    val tone: String = "system",
    val enabled: Boolean = true,
    val snoozeMinutes: Int = 5,
    val vibration: Boolean = true,
    val skipNext: Boolean = false,
    val toneVolume: Int = 40,
    val fadeInSeconds: Int = 30,
    val vibrationPattern: String = "short",
    val autoStopMinutes: Int = 10,
    val smartWakeMinutes: Int = 0,
    val challenge: String = "none",
    val customAudioUri: String = ""
)

data class ReminderItem(
    val id: Long = System.currentTimeMillis(),
    val time: String,
    val text: String,
    val enabled: Boolean = true
)

data class HydrationSettings(
    val enabled: Boolean = false,
    val intervalMinutes: Int = 60,
    val nextAtMs: Long = 0L
)

data class AlarmHistoryItem(
    val id: Long = System.currentTimeMillis(),
    val alarmId: Long,
    val label: String,
    val time: String,
    val status: String,
    val recordedAtMs: Long = System.currentTimeMillis()
)

data class HabitItem(
    val id: Long = System.currentTimeMillis(),
    val name: String,
    val category: String = "Personal",
    val priority: String = "Medium",
    val archived: Boolean = false,
    val completedDays: Set<String> = emptySet(),
    val startDate: String = LocalDate.now().toString(),
    val frequency: String = "daily",
    val reminderTime: String = "",
    val color: String = "#F2601F"
) {
    val doneToday: Boolean get() = LocalDate.now().toString() in completedDays
    fun toggledToday(): HabitItem {
        val key = LocalDate.now().toString()
        return copy(completedDays = if (key in completedDays) completedDays - key else completedDays + key)
    }
}

data class CalendarEventItem(
    val id: Long = System.currentTimeMillis(),
    val title: String,
    val date: String = LocalDate.now().toString(),
    val category: String = "Personal",
    val description: String = "",
    val startTime: String = "09:00",
    val endTime: String = "10:00",
    val repeat: String = "none",
    val reminderMinutes: Int = 15,
    val allDay: Boolean = false,
    val important: Boolean = false,
    val color: String = "#F2601F"
)

data class TimerItem(
    val id: Long = System.currentTimeMillis(),
    val label: String,
    val durationMs: Long,
    val endAtMs: Long = 0L,
    val remainingMs: Long = durationMs,
    val running: Boolean = false,
    /** 0 = no repeat, positive = remaining repeats, -1 = repeat forever. */
    val repeatRemaining: Int = 0,
    val tone: String = "def",
    /** def inherits the app default; otherwise on/off. */
    val vibrationMode: String = "def",
    val volume: Int = 50,
    /** -1 inherits app default, 0 means until stopped, otherwise auto-stop seconds. */
    val soundDurationSeconds: Int = -1,
    val focusMode: Boolean = false,
    val focusPhase: String = "work",
    val focusWorkMinutes: Int = 25,
    val focusCycles: Int = 0,
    /** Persisted document URI for this timer's optional custom alarm audio. */
    val customAudioUri: String = ""
)

data class WorkoutItem(
    val id: Long = System.currentTimeMillis(),
    val type: String,
    val durationMinutes: Long,
    val calories: Int,
    val date: String = LocalDate.now().toString(),
    val label: String = type,
    val startedAtMs: Long = 0L,
    val durationMs: Long = durationMinutes * 60_000L
)

data class WorkoutSession(
    val type: String,
    val label: String,
    val met: Double,
    val startedAtMs: Long
)

data class StopwatchResult(
    val id: Long = System.currentTimeMillis(),
    val elapsedMs: Long,
    val lapSplitsMs: List<Long> = emptyList(),
    val savedAtMs: Long = System.currentTimeMillis()
) {
    val bestLapMs: Long? get() = lapSplitsMs.takeIf { it.size > 1 }?.minOrNull()
    val worstLapMs: Long? get() = lapSplitsMs.takeIf { it.size > 1 }?.maxOrNull()
}

data class WidgetDesignItem(
    val id: Long = System.currentTimeMillis(),
    val type: String = "digital",
    val size: String = "M",
    val design: String = "digital",
    val background: String = "#FFFFFF",
    val backgroundImageUri: String = "",
    val backgroundAlpha: Int = 90,
    val textColor: String = "#161616",
    val font: String = "Manrope",
    val fontSize: Int = 48,
    val fontWeight: Int = 300,
    val radius: Int = 24,
    val borderColor: String = "#000000",
    val borderWidth: Int = 0,
    val shadow: Boolean = true,
    val showDate: Boolean = true,
    val showSeconds: Boolean = true,
    val format24Hour: Boolean = true,
    val showWeather: Boolean = true,
    val showSteps: Boolean = true,
    val layout: String = "stack",
    val tapAction: String = "none",
    val refresh: String = "sec"
)

data class StepDayRecord(
    val date: String,
    val steps: Long,
    val walkingSeconds: Long = 0L,
    val runningSeconds: Long = 0L
)

data class WalkRoutePoint(
    val latitude: Double,
    val longitude: Double,
    val recordedAtMs: Long = System.currentTimeMillis()
)

data class WalkSessionSnapshot(
    val active: Boolean = false,
    val paused: Boolean = false,
    val startedAtMs: Long = 0L,
    val elapsedMs: Long = 0L,
    val distanceMeters: Double = 0.0,
    val steps: Long = 0L,
    val routePoints: List<WalkRoutePoint> = emptyList()
)

data class WalkHistoryItem(
    val id: Long = System.currentTimeMillis(),
    val startedAtMs: Long,
    val finishedAtMs: Long,
    val elapsedMs: Long,
    val distanceMeters: Double,
    val steps: Long,
    val calories: Double,
    val routePoints: List<WalkRoutePoint> = emptyList()
)

data class SleepScheduleSettings(
    val bedtime: String = "23:00",
    val wakeTime: String = "06:30",
    val reminderLeadMinutes: Int = 30,
    val sleepGoalHours: Int = 8
)

data class SleepItem(
    val id: Long = System.currentTimeMillis(),
    val startAtMs: Long,
    val endAtMs: Long,
    val durationMinutes: Long
)

object LocalStore {
    private const val PREFS = "chronos_native_v1"
    private const val MAX_WALK_ROUTE_POINTS = 500
    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun getString(context: Context, key: String, default: String = "") = prefs(context).getString(key, default) ?: default
    fun putString(context: Context, key: String, value: String) { prefs(context).edit().putString(key, value).apply() }
    fun getLong(context: Context, key: String, default: Long = 0L) = prefs(context).getLong(key, default)
    fun putLong(context: Context, key: String, value: Long) { prefs(context).edit().putLong(key, value).apply() }
    fun getInt(context: Context, key: String, default: Int = 0) = prefs(context).getInt(key, default)
    fun putInt(context: Context, key: String, value: Int) { prefs(context).edit().putInt(key, value).apply() }
    fun getBoolean(context: Context, key: String, default: Boolean = false) = prefs(context).getBoolean(key, default)
    fun putBoolean(context: Context, key: String, value: Boolean) { prefs(context).edit().putBoolean(key, value).apply() }

    fun alarms(context: Context): List<AlarmItem> = decode(context, "alarms") { a ->
        AlarmItem(
            id = a.optLong("id"), hour = a.optInt("hour"), minute = a.optInt("minute"),
            label = a.optString("label", "Alarm"), repeat = a.optString("repeat", "once"),
            daysMask = a.optInt("daysMask"), date = a.optString("date"),
            tone = a.optString("tone", "system"), enabled = a.optBoolean("enabled", true),
            snoozeMinutes = a.optInt("snoozeMinutes", 5),
            vibration = a.optBoolean("vibration", true),
            skipNext = a.optBoolean("skipNext", false),
            toneVolume = a.optInt("toneVolume", 40),
            fadeInSeconds = a.optInt("fadeInSeconds", 30),
            vibrationPattern = a.optString("vibrationPattern", "short"),
            autoStopMinutes = a.optInt("autoStopMinutes", 10),
            smartWakeMinutes = a.optInt("smartWakeMinutes", 0),
            challenge = a.optString("challenge", "none"),
            customAudioUri = a.optString("customAudioUri")
        )
    }
    fun saveAlarms(context: Context, list: List<AlarmItem>) = encode(context, "alarms", list.map { a ->
        JSONObject().put("id", a.id).put("hour", a.hour).put("minute", a.minute).put("label", a.label)
            .put("repeat", a.repeat).put("daysMask", a.daysMask).put("date", a.date).put("tone", a.tone)
            .put("enabled", a.enabled).put("snoozeMinutes", a.snoozeMinutes).put("vibration", a.vibration)
            .put("skipNext", a.skipNext)
            .put("toneVolume", a.toneVolume).put("fadeInSeconds", a.fadeInSeconds)
            .put("vibrationPattern", a.vibrationPattern).put("autoStopMinutes", a.autoStopMinutes)
            .put("smartWakeMinutes", a.smartWakeMinutes).put("challenge", a.challenge)
            .put("customAudioUri", a.customAudioUri)
    })
    fun alarm(context: Context, id: Long) = alarms(context).firstOrNull { it.id == id }
    fun saveAlarm(context: Context, item: AlarmItem) {
        val all = alarms(context).toMutableList()
        val index = all.indexOfFirst { it.id == item.id }
        if (index >= 0) all[index] = item else all.add(item)
        saveAlarms(context, all)
    }

    fun reminders(context: Context): List<ReminderItem> = decode(context, "reminders") { a ->
        ReminderItem(
            id = a.optLong("id"),
            time = a.optString("time", "13:00"),
            text = a.optString("text"),
            enabled = a.optBoolean("enabled", true)
        )
    }
    fun saveReminders(context: Context, list: List<ReminderItem>) = encode(context, "reminders", list.map { item ->
        JSONObject().put("id", item.id).put("time", item.time)
            .put("text", item.text).put("enabled", item.enabled)
    })
    fun hydrationSettings(context: Context) = HydrationSettings(
        enabled = getBoolean(context, "hydrationEnabled", false),
        intervalMinutes = getInt(context, "hydrationInterval", 60).coerceIn(30, 90),
        nextAtMs = getLong(context, "hydrationNextAt", 0L)
    )
    fun saveHydrationSettings(context: Context, value: HydrationSettings) {
        putBoolean(context, "hydrationEnabled", value.enabled)
        putInt(context, "hydrationInterval", value.intervalMinutes.coerceIn(30, 90))
        putLong(context, "hydrationNextAt", value.nextAtMs)
    }

    fun alarmHistory(context: Context): List<AlarmHistoryItem> = decode(context, "alarmHistory") { a ->
        AlarmHistoryItem(
            id = a.optLong("id"),
            alarmId = a.optLong("alarmId"),
            label = a.optString("label"),
            time = a.optString("time"),
            status = a.optString("status"),
            recordedAtMs = a.optLong("recordedAtMs")
        )
    }
    fun recordAlarmHistory(context: Context, alarm: AlarmItem, status: String) {
        val history = listOf(
            AlarmHistoryItem(
                alarmId = alarm.id,
                label = alarm.label,
                time = "%02d:%02d".format(alarm.hour, alarm.minute),
                status = status
            )
        ) + alarmHistory(context)
        encode(context, "alarmHistory", history.take(100).map { item ->
            JSONObject().put("id", item.id).put("alarmId", item.alarmId)
                .put("label", item.label).put("time", item.time)
                .put("status", item.status).put("recordedAtMs", item.recordedAtMs)
        })
    }

    fun timers(context: Context): List<TimerItem> = decode(context, "timers") { a ->
        TimerItem(
            id = a.optLong("id"),
            label = a.optString("label", "Timer"),
            durationMs = a.optLong("durationMs"),
            endAtMs = a.optLong("endAtMs"),
            remainingMs = a.optLong("remainingMs"),
            running = a.optBoolean("running"),
            repeatRemaining = a.optInt("repeatRemaining", 0),
            tone = a.optString("tone", "def"),
            vibrationMode = a.optString("vibrationMode", "def"),
            volume = a.optInt("volume", 50),
            soundDurationSeconds = a.optInt("soundDurationSeconds", -1),
            focusMode = a.optBoolean("focusMode", false),
            focusPhase = a.optString("focusPhase", "work"),
            focusWorkMinutes = a.optInt("focusWorkMinutes", 25),
            focusCycles = a.optInt("focusCycles", 0),
            customAudioUri = a.optString("customAudioUri", "")
        )
    }
    fun saveTimers(context: Context, list: List<TimerItem>) = encode(context, "timers", list.map { t ->
        JSONObject().put("id", t.id).put("label", t.label).put("durationMs", t.durationMs)
            .put("endAtMs", t.endAtMs).put("remainingMs", t.remainingMs).put("running", t.running)
            .put("repeatRemaining", t.repeatRemaining).put("tone", t.tone)
            .put("vibrationMode", t.vibrationMode).put("volume", t.volume)
            .put("soundDurationSeconds", t.soundDurationSeconds)
            .put("focusMode", t.focusMode).put("focusPhase", t.focusPhase)
            .put("focusWorkMinutes", t.focusWorkMinutes).put("focusCycles", t.focusCycles)
            .put("customAudioUri", t.customAudioUri)
    })
    fun timer(context: Context, id: Long) = timers(context).firstOrNull { it.id == id }
    fun saveTimer(context: Context, item: TimerItem) {
        val all = timers(context).toMutableList()
        val index = all.indexOfFirst { it.id == item.id }
        if (index >= 0) all[index] = item else all.add(item)
        saveTimers(context, all)
    }
    fun timerPresets(context: Context): List<Int> = try {
        val values = JSONArray(getString(context, "timerPresets", "[1,5,10,25]"))
        (0 until values.length()).map { values.optInt(it) }.filter { it in 1..1440 }.distinct().sorted()
    } catch (_: Exception) { listOf(1, 5, 10, 25) }
    fun saveTimerPresets(context: Context, presets: List<Int>) {
        val array = JSONArray()
        presets.filter { it in 1..1440 }.distinct().sorted().forEach(array::put)
        putString(context, "timerPresets", array.toString())
    }

    fun habits(context: Context): List<HabitItem> = decode(context, "habits") { a ->
        val days = a.optJSONArray("completedDays") ?: JSONArray()
        HabitItem(
            id = a.optLong("id"),
            name = a.optString("name"),
            category = a.optString("category", "Personal"),
            priority = a.optString("priority", "Medium"),
            archived = a.optBoolean("archived"),
            completedDays = (0 until days.length()).map { days.optString(it) }.toSet(),
            startDate = a.optString("startDate", LocalDate.now().toString()),
            frequency = a.optString("frequency", "daily"),
            reminderTime = a.optString("reminderTime"),
            color = a.optString("color", "#F2601F")
        )
    }
    fun saveHabits(context: Context, list: List<HabitItem>) = encode(context, "habits", list.map { h ->
        val days = JSONArray(); h.completedDays.sorted().forEach(days::put)
        JSONObject().put("id", h.id).put("name", h.name).put("category", h.category)
            .put("priority", h.priority).put("archived", h.archived).put("completedDays", days)
            .put("startDate", h.startDate).put("frequency", h.frequency)
            .put("reminderTime", h.reminderTime).put("color", h.color)
    })

    fun events(context: Context): List<CalendarEventItem> = decode(context, "events") { a ->
        CalendarEventItem(
            id = a.optLong("id"),
            title = a.optString("title"),
            date = a.optString("date"),
            category = a.optString("category", "Personal"),
            description = a.optString("description"),
            startTime = a.optString("startTime", "09:00"),
            endTime = a.optString("endTime", "10:00"),
            repeat = a.optString("repeat", "none"),
            reminderMinutes = a.optInt("reminderMinutes", 15),
            allDay = a.optBoolean("allDay", false),
            important = a.optBoolean("important", false),
            color = a.optString("color", "#F2601F")
        )
    }
    fun saveEvents(context: Context, list: List<CalendarEventItem>) = encode(context, "events", list.map { e ->
        JSONObject().put("id", e.id).put("title", e.title).put("date", e.date)
            .put("category", e.category).put("description", e.description)
            .put("startTime", e.startTime).put("endTime", e.endTime)
            .put("repeat", e.repeat).put("reminderMinutes", e.reminderMinutes)
            .put("allDay", e.allDay).put("important", e.important).put("color", e.color)
    })

    fun workouts(context: Context): List<WorkoutItem> = decode(context, "workouts") { a ->
        WorkoutItem(
            id = a.optLong("id"),
            type = a.optString("type"),
            durationMinutes = a.optLong("durationMinutes"),
            calories = a.optInt("calories"),
            date = a.optString("date"),
            label = a.optString("label", a.optString("type")),
            startedAtMs = a.optLong("startedAtMs"),
            durationMs = a.optLong("durationMs", a.optLong("durationMinutes") * 60_000L)
        )
    }
    fun saveWorkouts(context: Context, list: List<WorkoutItem>) = encode(context, "workouts", list.map { w ->
        JSONObject().put("id", w.id).put("type", w.type).put("durationMinutes", w.durationMinutes)
            .put("calories", w.calories).put("date", w.date).put("label", w.label)
            .put("startedAtMs", w.startedAtMs)
    })
    fun workoutSession(context: Context): WorkoutSession? {
        val raw = getString(context, "activeWorkout", "")
        if (raw.isBlank()) return null
        return runCatching {
            val value = JSONObject(raw)
            WorkoutSession(
                type = value.optString("type", "walking"),
                label = value.optString("label", "Walking"),
                met = value.optDouble("met", 3.5).coerceIn(1.0, 20.0),
                startedAtMs = value.optLong("startedAtMs")
            )
        }.getOrNull()
    }
    fun saveWorkoutSession(context: Context, session: WorkoutSession?) {
        if (session == null) {
            prefs(context).edit().remove("activeWorkout").apply()
        } else {
            putString(context, "activeWorkout", JSONObject()
                .put("type", session.type).put("label", session.label)
                .put("met", session.met).put("startedAtMs", session.startedAtMs).toString())
        }
    }

    fun widgetDesigns(context: Context): List<WidgetDesignItem> = decode(context, "widgetDesigns") { a ->
        WidgetDesignItem(
            id = a.optLong("id"),
            type = a.optString("type", "digital"),
            size = a.optString("size", "M"),
            design = a.optString("design", "digital"),
            background = a.optString("background", "#FFFFFF"),
            backgroundImageUri = a.optString("backgroundImageUri", ""),
            backgroundAlpha = a.optInt("backgroundAlpha", 90),
            textColor = a.optString("textColor", "#161616"),
            font = a.optString("font", "Manrope"),
            fontSize = a.optInt("fontSize", 48),
            fontWeight = a.optInt("fontWeight", 300),
            radius = a.optInt("radius", 24),
            borderColor = a.optString("borderColor", "#000000"),
            borderWidth = a.optInt("borderWidth", 0),
            shadow = a.optBoolean("shadow", true),
            showDate = a.optBoolean("showDate", true),
            showSeconds = a.optBoolean("showSeconds", true),
            format24Hour = a.optBoolean("format24Hour", true),
            showWeather = a.optBoolean("showWeather", true),
            showSteps = a.optBoolean("showSteps", true),
            layout = a.optString("layout", "stack"),
            tapAction = a.optString("tapAction", "none"),
            refresh = a.optString("refresh", "sec")
        )
    }
    fun saveWidgetDesigns(context: Context, list: List<WidgetDesignItem>) = encode(context, "widgetDesigns", list.map { w ->
        JSONObject().put("id", w.id).put("type", w.type).put("size", w.size)
            .put("design", w.design).put("background", w.background)
            .put("backgroundImageUri", w.backgroundImageUri).put("backgroundAlpha", w.backgroundAlpha)
            .put("textColor", w.textColor).put("font", w.font).put("fontSize", w.fontSize)
            .put("fontWeight", w.fontWeight).put("radius", w.radius).put("borderColor", w.borderColor)
            .put("borderWidth", w.borderWidth).put("shadow", w.shadow).put("showDate", w.showDate)
            .put("showSeconds", w.showSeconds).put("format24Hour", w.format24Hour)
            .put("showWeather", w.showWeather).put("showSteps", w.showSteps)
            .put("layout", w.layout).put("tapAction", w.tapAction).put("refresh", w.refresh)
    })

    fun worldCities(context: Context): List<String> {
        val default = listOf("Europe/London", "America/New_York", "Asia/Tokyo")
        return runCatching {
            val array = JSONArray(getString(context, "worldCities", ""))
            (0 until array.length()).map { array.optString(it) }
                .filter { it in java.time.ZoneId.getAvailableZoneIds() }
                .distinct()
                .take(50)
                .ifEmpty { default }
        }.getOrDefault(default)
    }
    fun saveWorldCities(context: Context, cities: List<String>) {
        val valid = cities.filter { it in java.time.ZoneId.getAvailableZoneIds() }.distinct().take(50)
        val array = JSONArray()
        valid.forEach(array::put)
        putString(context, "worldCities", array.toString())
    }

    fun stepHistory(context: Context): List<StepDayRecord> = decode(context, "stepHistory") { a ->
        StepDayRecord(
            date = a.optString("date"),
            steps = a.optLong("steps"),
            walkingSeconds = a.optLong("walkingSeconds"),
            runningSeconds = a.optLong("runningSeconds")
        )
    }.sortedByDescending { it.date }

    fun saveStepHistory(context: Context, records: List<StepDayRecord>) =
        encode(context, "stepHistory", records.distinctBy { it.date }.sortedByDescending { it.date }.take(365).map { record ->
            JSONObject().put("date", record.date).put("steps", record.steps)
                .put("walkingSeconds", record.walkingSeconds)
                .put("runningSeconds", record.runningSeconds)
        })

    private fun readStepMinuteBuckets(context: Context, key: String): MutableMap<Long, Int> = runCatching {
        val array = JSONArray(getString(context, key, "[]"))
        val values = mutableMapOf<Long, Int>()
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index) ?: continue
            val minute = item.optLong("minute", -1L)
            val steps = item.optInt("steps", -1)
            if (minute > 0L && steps in 1..4_000) values[minute] = maxOf(values[minute] ?: 0, steps)
        }
        values
    }.getOrDefault(mutableMapOf())

    private fun writeStepMinuteBuckets(context: Context, key: String, values: Map<Long, Int>) {
        val nowMinute = System.currentTimeMillis() / 60_000L
        val cutoff = nowMinute - 35L * 24L * 60L
        val array = JSONArray()
        values.filter { (minute, steps) -> minute in cutoff..(nowMinute + 2L) && steps in 1..4_000 }
            .toSortedMap().forEach { (minute, steps) ->
                array.put(JSONObject().put("minute", minute).put("steps", steps))
            }
        putString(context, key, array.toString())
    }

    fun addPhoneStepMinute(context: Context, minuteEpoch: Long, stepDelta: Int) {
        if (minuteEpoch <= 0L || stepDelta <= 0) return
        val key = "phoneStepMinuteBucketsV1"
        val values = readStepMinuteBuckets(context, key)
        values[minuteEpoch] = ((values[minuteEpoch] ?: 0) + stepDelta).coerceAtMost(4_000)
        writeStepMinuteBuckets(context, key, values)
    }

    /** DataItem retransmissions are idempotent: store the maximum watch total for that minute. */
    fun setWatchStepMinute(context: Context, minuteEpoch: Long, stepTotal: Int) {
        if (minuteEpoch <= 0L || stepTotal !in 1..4_000) return
        val key = "watchStepMinuteBucketsV1"
        val values = readStepMinuteBuckets(context, key)
        values[minuteEpoch] = maxOf(values[minuteEpoch] ?: 0, stepTotal)
        writeStepMinuteBuckets(context, key, values)
    }

    fun preparePhoneStepMinuteBaseline(
        context: Context,
        date: LocalDate,
        currentMinute: Long,
        phoneSteps: Long
    ) {
        val dateKey = date.toString()
        if (getString(context, "stepMinuteBaselineDay", "") == dateKey) return
        val zone = ZoneId.systemDefault()
        val startMinute = date.atStartOfDay(zone).toEpochSecond() / 60L
        val endMinute = date.plusDays(1).atStartOfDay(zone).toEpochSecond() / 60L
        val phoneBuckets = readStepMinuteBuckets(context, "phoneStepMinuteBucketsV1")
            .filterKeys { it in startMinute until endMinute }
        val captured = phoneBuckets.values.sumOf { it.toLong() }
        val legacyBaseline = (phoneSteps.coerceAtLeast(0L) - captured).coerceAtLeast(0L)
        putLong(context, "stepMinuteLegacyBaseline:$dateKey", legacyBaseline)
        putLong(context, "stepMinuteWatchFloor:$dateKey", if (legacyBaseline > 0L) currentMinute else 0L)
        putString(context, "stepMinuteBaselineDay", dateKey)
    }

    fun mergedStepTotalForDate(context: Context, date: LocalDate, phoneFallback: Long = 0L): Long {
        val zone = ZoneId.systemDefault()
        val startMinute = date.atStartOfDay(zone).toEpochSecond() / 60L
        val endMinute = date.plusDays(1).atStartOfDay(zone).toEpochSecond() / 60L
        val phone = readStepMinuteBuckets(context, "phoneStepMinuteBucketsV1")
            .filterKeys { it in startMinute until endMinute }
        val floor = getLong(context, "stepMinuteWatchFloor:$date", 0L)
        val watch = readStepMinuteBuckets(context, "watchStepMinuteBucketsV1")
            .filterKeys { it in startMinute until endMinute && (floor == 0L || it >= floor) }
        val legacyBaseline = maxOf(
            getLong(context, "stepMinuteLegacyBaseline:$date", 0L),
            (phoneFallback.coerceAtLeast(0L) - phone.values.sumOf { it.toLong() }).coerceAtLeast(0L)
        )
        val phoneByMinute = phone.mapKeys { it.key.toString() }
        val watchByMinute = watch.mapKeys { it.key.toString() }
        return legacyBaseline + CoreLogic.mergeMinuteSteps(phoneByMinute, watchByMinute).toLong()
    }

    fun clearStepMinuteBucketsForDate(context: Context, date: LocalDate) {
        val zone = ZoneId.systemDefault()
        val startMinute = date.atStartOfDay(zone).toEpochSecond() / 60L
        val endMinute = date.plusDays(1).atStartOfDay(zone).toEpochSecond() / 60L
        listOf("phoneStepMinuteBucketsV1", "watchStepMinuteBucketsV1").forEach { key ->
            val values = readStepMinuteBuckets(context, key)
            writeStepMinuteBuckets(context, key, values.filterKeys { it !in startMinute until endMinute })
        }
        val currentMinute = System.currentTimeMillis() / 60_000L
        prefs(context).edit()
            .putLong("stepMinuteLegacyBaseline:$date", 0L)
            .putLong("stepMinuteWatchFloor:$date", currentMinute)
            .putString("stepMinuteBaselineDay", date.toString())
            .apply()
    }

    fun refreshArchivedStepDay(context: Context, date: LocalDate) {
        val history = stepHistory(context)
        val target = history.firstOrNull { it.date == date.toString() } ?: return
        val merged = mergedStepTotalForDate(context, date, target.steps)
        saveStepHistory(context, history.map { record ->
            if (record.date == date.toString()) record.copy(steps = merged) else record
        })
    }

    fun recordStepActivitySecond(context: Context, activity: String) {
        val today = LocalDate.now().toString()
        val storedDate = getString(context, "step_date", "")
        if (storedDate.isBlank()) putString(context, "step_date", today)
        else if (storedDate != today) archiveStepDayIfNeeded(context, today)
        when (activity) {
            "walk" -> putLong(context, "step_walk_seconds", getLong(context, "step_walk_seconds", 0L) + 1L)
            "run" -> putLong(context, "step_run_seconds", getLong(context, "step_run_seconds", 0L) + 1L)
        }
        putString(context, "step_activity_state", activity)
    }
    fun resetStepActivityState(context: Context) {
        putString(context, "step_activity_state", "idle")
    }

    /** Archives the previous local day before the sensor counter is reset by Android. */
    fun archiveStepDayIfNeeded(context: Context, today: String = LocalDate.now().toString()) {
        val storedDate = getString(context, "step_date", "")
        if (storedDate.isBlank()) {
            putString(context, "step_date", today)
            return
        }
        if (storedDate == today) return
        val phoneSteps = getLong(context, "step_daily_total", 0L).coerceAtLeast(0L)
        val previousSteps = runCatching { mergedStepTotalForDate(context, LocalDate.parse(storedDate), phoneSteps) }.getOrDefault(phoneSteps)
        val walkingSeconds = getLong(context, "step_walk_seconds", 0L).coerceAtLeast(0L)
        val runningSeconds = getLong(context, "step_run_seconds", 0L).coerceAtLeast(0L)
        if (previousSteps > 0L || walkingSeconds > 0L || runningSeconds > 0L) {
            val existing = stepHistory(context).filterNot { it.date == storedDate }
            saveStepHistory(
                context,
                listOf(StepDayRecord(storedDate, previousSteps, walkingSeconds, runningSeconds)) + existing
            )
        }
        putLong(context, "step_daily_total", 0L)
        putLong(context, "step_walk_seconds", 0L)
        putLong(context, "step_run_seconds", 0L)
        resetStepActivityState(context)
        putString(context, "step_date", today)
        putBoolean(context, "step_needs_baseline", true)
    }

    fun resetTodaySteps(context: Context) {
        clearStepMinuteBucketsForDate(context, LocalDate.now())
        putLong(context, "step_daily_total", 0L)
        putLong(context, "step_walk_seconds", 0L)
        putLong(context, "step_run_seconds", 0L)
        resetStepActivityState(context)
        putString(context, "step_date", LocalDate.now().toString())
        putBoolean(context, "step_needs_baseline", true)
    }

    fun clearStepHistory(context: Context) {
        saveStepHistory(context, emptyList())
    }

    private fun decodeWalkRoute(array: JSONArray?): List<WalkRoutePoint> {
        if (array == null) return emptyList()
        return (0 until array.length()).mapNotNull { index ->
            val item = array.optJSONObject(index) ?: return@mapNotNull null
            val latitude = item.optDouble("lat", Double.NaN)
            val longitude = item.optDouble("lon", Double.NaN)
            if (!latitude.isFinite() || latitude !in -90.0..90.0 ||
                !longitude.isFinite() || longitude !in -180.0..180.0
            ) return@mapNotNull null
            WalkRoutePoint(latitude, longitude, item.optLong("at", 0L))
        }.take(MAX_WALK_ROUTE_POINTS)
    }

    private fun encodeWalkRoute(points: List<WalkRoutePoint>): JSONArray = JSONArray().apply {
        points.take(MAX_WALK_ROUTE_POINTS).forEach { point ->
            if (point.latitude.isFinite() && point.latitude in -90.0..90.0 &&
                point.longitude.isFinite() && point.longitude in -180.0..180.0
            ) {
                put(JSONObject().put("lat", point.latitude).put("lon", point.longitude).put("at", point.recordedAtMs))
            }
        }
    }

    fun walkRoute(context: Context): List<WalkRoutePoint> =
        runCatching { decodeWalkRoute(JSONArray(getString(context, "walkRoute", "[]"))) }.getOrDefault(emptyList())

    fun saveWalkRoute(context: Context, points: List<WalkRoutePoint>) {
        putString(context, "walkRoute", encodeWalkRoute(points).toString())
    }

    fun walkSnapshot(context: Context) = WalkSessionSnapshot(
        active = getBoolean(context, "walkActive", false),
        paused = getBoolean(context, "walkPaused", false),
        startedAtMs = getLong(context, "walkStartedAtMs", 0L),
        elapsedMs = getLong(context, "walkElapsedMs", 0L) +
            if (getBoolean(context, "walkActive", false) && !getBoolean(context, "walkPaused", false)) {
                (android.os.SystemClock.elapsedRealtime() - getLong(context, "walkSegmentStartElapsed", 0L)).coerceAtLeast(0L)
            } else 0L,
        distanceMeters = getLong(context, "walkDistanceCm", 0L) / 100.0,
        steps = getLong(context, "walkSteps", 0L),
        routePoints = walkRoute(context)
    )
    fun saveWalkSnapshot(context: Context, value: WalkSessionSnapshot, segmentStartElapsed: Long = 0L) {
        putBoolean(context, "walkActive", value.active)
        putBoolean(context, "walkPaused", value.paused)
        putLong(context, "walkStartedAtMs", value.startedAtMs)
        putLong(context, "walkElapsedMs", value.elapsedMs)
        putLong(context, "walkSegmentStartElapsed", segmentStartElapsed)
        putLong(context, "walkDistanceCm", (value.distanceMeters * 100.0).toLong())
        putLong(context, "walkSteps", value.steps)
        saveWalkRoute(context, value.routePoints)
    }
    fun walkHistory(context: Context): List<WalkHistoryItem> = decode(context, "walkHistory") { a ->
        WalkHistoryItem(
            id = a.optLong("id"),
            startedAtMs = a.optLong("startedAtMs"),
            finishedAtMs = a.optLong("finishedAtMs"),
            elapsedMs = a.optLong("elapsedMs"),
            distanceMeters = a.optDouble("distanceMeters"),
            steps = a.optLong("steps"),
            calories = a.optDouble("calories"),
            routePoints = decodeWalkRoute(a.optJSONArray("routePoints"))
        )
    }
    fun saveWalkHistory(context: Context, history: List<WalkHistoryItem>) = encode(context, "walkHistory", history.take(30).map { item ->
        JSONObject().put("id", item.id).put("startedAtMs", item.startedAtMs)
            .put("finishedAtMs", item.finishedAtMs).put("elapsedMs", item.elapsedMs)
            .put("distanceMeters", item.distanceMeters).put("steps", item.steps)
            .put("calories", item.calories).put("routePoints", encodeWalkRoute(item.routePoints))
    })

    fun sleepSchedule(context: Context) = SleepScheduleSettings(
        bedtime = getString(context, "sleepBedtime", "23:00"),
        wakeTime = getString(context, "sleepWakeTime", "06:30"),
        reminderLeadMinutes = getInt(context, "sleepReminderLead", 30).coerceIn(0, 60),
        sleepGoalHours = getInt(context, "sleepGoalHours", 8).coerceIn(4, 12)
    )
    fun saveSleepSchedule(context: Context, value: SleepScheduleSettings) {
        putString(context, "sleepBedtime", value.bedtime)
        putString(context, "sleepWakeTime", value.wakeTime)
        putInt(context, "sleepReminderLead", value.reminderLeadMinutes.coerceIn(0, 60))
        putInt(context, "sleepGoalHours", value.sleepGoalHours.coerceIn(4, 12))
    }

    fun sleepHistory(context: Context): List<SleepItem> = decode(context, "sleepHistory") { a ->
        SleepItem(a.optLong("id"), a.optLong("startAtMs"), a.optLong("endAtMs"), a.optLong("durationMinutes"))
    }
    fun saveSleepHistory(context: Context, list: List<SleepItem>) = encode(context, "sleepHistory", list.map { s ->
        JSONObject().put("id", s.id).put("startAtMs", s.startAtMs).put("endAtMs", s.endAtMs)
            .put("durationMinutes", s.durationMinutes)
    })

    fun stopwatchHistory(context: Context): List<StopwatchResult> = decode(context, "stopwatchHistory") { a ->
        val laps = a.optJSONArray("lapSplitsMs") ?: JSONArray()
        StopwatchResult(
            id = a.optLong("id"),
            elapsedMs = a.optLong("elapsedMs"),
            lapSplitsMs = (0 until laps.length()).map { laps.optLong(it) },
            savedAtMs = a.optLong("savedAtMs")
        )
    }
    fun saveStopwatchHistory(context: Context, list: List<StopwatchResult>) = encode(context, "stopwatchHistory", list.map { result ->
        val laps = JSONArray(); result.lapSplitsMs.forEach(laps::put)
        JSONObject().put("id", result.id).put("elapsedMs", result.elapsedMs)
            .put("lapSplitsMs", laps).put("savedAtMs", result.savedAtMs)
    })
    fun stopwatchDraftElapsed(context: Context) = getLong(context, "stopwatchDraftElapsed", 0L)
    fun stopwatchDraftLaps(context: Context): List<Long> = try {
        val array = JSONArray(getString(context, "stopwatchDraftLaps", "[]"))
        (0 until array.length()).map { array.optLong(it) }
    } catch (_: Exception) { emptyList() }
    fun saveStopwatchDraft(context: Context, elapsedMs: Long, lapTotalsMs: List<Long>) {
        putLong(context, "stopwatchDraftElapsed", elapsedMs)
        val array = JSONArray(); lapTotalsMs.forEach(array::put)
        putString(context, "stopwatchDraftLaps", array.toString())
    }
    fun clearStopwatchDraft(context: Context) {
        prefs(context).edit().remove("stopwatchDraftElapsed").remove("stopwatchDraftLaps").apply()
    }

    fun reset(context: Context) { prefs(context).edit().clear().apply() }

    /**
     * Exports the complete local preference store. Type tags preserve SharedPreferences
     * primitive types and string sets instead of silently converting everything to strings.
     */
    fun exportJson(context: Context): String = JSONObject().apply {
        put("schemaVersion", 2)
        put("exportedAt", System.currentTimeMillis())
        put("preferences", JSONObject().apply {
            prefs(context).all.toSortedMap().forEach { (key, raw) ->
                val entry = JSONObject()
                when (raw) {
                    is String -> entry.put("type", "string").put("value", raw)
                    is Boolean -> entry.put("type", "boolean").put("value", raw)
                    is Int -> entry.put("type", "int").put("value", raw)
                    is Long -> entry.put("type", "long").put("value", raw)
                    is Float -> entry.put("type", "float").put("value", raw.toDouble())
                    is Set<*> -> {
                        val values = JSONArray()
                        raw.filterIsInstance<String>().forEach(values::put)
                        entry.put("type", "stringSet").put("value", values)
                    }
                    else -> null
                }?.let { put(key, it) }
            }
        })
        // Keep the original v1 top-level arrays for simple inspection and compatibility.
        put("alarms", JSONArray(getString(context, "alarms", "[]")))
        put("timers", JSONArray(getString(context, "timers", "[]")))
        put("habits", JSONArray(getString(context, "habits", "[]")))
        put("events", JSONArray(getString(context, "events", "[]")))
        put("workouts", JSONArray(getString(context, "workouts", "[]")))
        put("sleepHistory", JSONArray(getString(context, "sleepHistory", "[]")))
        put("stopwatchHistory", JSONArray(getString(context, "stopwatchHistory", "[]")))
    }.toString(2)

    /**
     * Imports v2 full snapshots or the older v1 data-only export. All input is parsed
     * and validated before the SharedPreferences editor is cleared or written.
     */
    fun importJson(context: Context, content: String) {
        val root = JSONObject(content)
        val version = root.optInt("schemaVersion", -1)
        require(version == 1 || version == 2) { "Unsupported backup version." }

        if (version == 2) {
            val encoded = root.optJSONObject("preferences")
                ?: throw IllegalArgumentException("Backup is missing its preferences snapshot.")
            val restored = linkedMapOf<String, Any>()
            val keys = encoded.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                require(key.isNotBlank()) { "Backup contains an invalid preference key." }
                val item = encoded.optJSONObject(key)
                    ?: throw IllegalArgumentException("Invalid preference entry: $key")
                val type = item.optString("type")
                val value = item.opt("value")
                val decoded: Any = when (type) {
                    "string" -> value as? String
                        ?: throw IllegalArgumentException("Invalid string preference: $key")
                    "boolean" -> value as? Boolean
                        ?: throw IllegalArgumentException("Invalid boolean preference: $key")
                    "int" -> (value as? Number)?.toInt()
                        ?: throw IllegalArgumentException("Invalid integer preference: $key")
                    "long" -> (value as? Number)?.toLong()
                        ?: throw IllegalArgumentException("Invalid long preference: $key")
                    "float" -> (value as? Number)?.toFloat()
                        ?: throw IllegalArgumentException("Invalid float preference: $key")
                    "stringSet" -> {
                        val array = value as? JSONArray
                            ?: throw IllegalArgumentException("Invalid string-set preference: $key")
                        (0 until array.length()).map { index ->
                            array.optString(index).also { require(it.isNotEmpty()) }
                        }.toSet()
                    }
                    else -> throw IllegalArgumentException("Unknown preference type for $key.")
                }
                restored[key] = decoded
            }

            // Do not pretend an old in-progress sensor session is still running after restore.
            restored["tracking"] = false
            restored["step_needs_baseline"] = true
            restored["walkActive"] = false
            restored["walkPaused"] = false
            restored["walkStartedAtMs"] = 0L
            restored["walkElapsedMs"] = 0L
            restored["walkSegmentStartElapsed"] = 0L
            restored["walkDistanceCm"] = 0L
            restored["walkSteps"] = 0L
            restored["walkRoute"] = "[]"

            val editor = prefs(context).edit().clear()
            restored.forEach { (key, value) ->
                when (value) {
                    is String -> editor.putString(key, value)
                    is Boolean -> editor.putBoolean(key, value)
                    is Int -> editor.putInt(key, value)
                    is Long -> editor.putLong(key, value)
                    is Float -> editor.putFloat(key, value)
                    is Set<*> -> editor.putStringSet(key, value.filterIsInstance<String>().toMutableSet())
                }
            }
            editor.apply()
            return
        }

        // v1 backups contained only these arrays; preserve current settings and other records.
        val legacyKeys = listOf(
            "alarms", "timers", "habits", "events", "workouts", "sleepHistory", "stopwatchHistory"
        )
        val legacy = linkedMapOf<String, String>()
        legacyKeys.forEach { key ->
            if (root.has(key)) {
                val array = root.optJSONArray(key)
                    ?: throw IllegalArgumentException("Invalid backup list: $key")
                legacy[key] = array.toString()
            }
        }
        require(legacy.isNotEmpty()) { "Backup contains no restorable data." }
        val editor = prefs(context).edit()
        legacy.forEach { (key, value) -> editor.putString(key, value) }
        editor.apply()
    }

    private inline fun <T> decode(context: Context, key: String, transform: (JSONObject) -> T): List<T> {
        return try {
            val array = JSONArray(getString(context, key, "[]"))
            (0 until array.length()).mapNotNull { i -> array.optJSONObject(i)?.let(transform) }
        } catch (_: Exception) { emptyList() }
    }
    private fun encode(context: Context, key: String, values: List<JSONObject>) {
        val array = JSONArray(); values.forEach(array::put); putString(context, key, array.toString())
    }
}
