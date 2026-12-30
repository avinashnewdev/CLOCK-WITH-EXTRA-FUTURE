package com.avinash.chronos.voice

sealed interface VoiceCommand {
    data class StartTimer(val durationMs: Long) : VoiceCommand
    data class SetAlarm(val hour: Int, val minute: Int) : VoiceCommand
    data class Stopwatch(val action: StopwatchAction) : VoiceCommand
}

enum class StopwatchAction { START, PAUSE, LAP, RESET }

/**
 * Small, deterministic command grammar for the source prototype's timer/alarm/stopwatch
 * commands. Accepts English, Roman Hinglish and common Hindi speech-recognition output.
 */
object VoiceCommandParser {
    private val numberWords = mapOf(
        "zero" to 0, "oh" to 0, "shunya" to 0, "शून्य" to 0,
        "one" to 1, "ek" to 1, "एक" to 1,
        "two" to 2, "do" to 2, "दो" to 2,
        "three" to 3, "teen" to 3, "तीन" to 3,
        "four" to 4, "char" to 4, "chaar" to 4, "चार" to 4,
        "five" to 5, "paanch" to 5, "panch" to 5, "पांच" to 5, "पाँच" to 5,
        "six" to 6, "chhe" to 6, "che" to 6, "छह" to 6, "छः" to 6,
        "seven" to 7, "saat" to 7, "सात" to 7,
        "eight" to 8, "aath" to 8, "आठ" to 8,
        "nine" to 9, "nau" to 9, "नौ" to 9,
        "ten" to 10, "das" to 10, "दस" to 10,
        "eleven" to 11, "gyarah" to 11, "ग्यारह" to 11,
        "twelve" to 12, "barah" to 12, "बारह" to 12,
        "thirteen" to 13, "terah" to 13, "तेरह" to 13,
        "fourteen" to 14, "chaudah" to 14, "चौदह" to 14,
        "fifteen" to 15, "pandrah" to 15, "पंद्रह" to 15,
        "sixteen" to 16, "solah" to 16, "सोलह" to 16,
        "seventeen" to 17, "satrah" to 17, "सत्रह" to 17,
        "eighteen" to 18, "atharah" to 18, "अठारह" to 18,
        "nineteen" to 19, "unnis" to 19, "उन्नीस" to 19,
        "twenty" to 20, "bees" to 20, "बीस" to 20
    )

    private val timerWords = setOf("timer", "टाइमर")
    private val alarmWords = setOf("alarm", "अलार्म", "wake", "जगाना")
    private val stopwatchWords = setOf("stopwatch", "stop-watch", "chronometer", "स्टॉपवॉच")
    private val hourWords = setOf("hour", "hours", "hr", "hrs", "घंटा", "घंटे", "घंटों")
    private val minuteWords = setOf("minute", "minutes", "min", "mins", "मिनट")
    private val secondWords = setOf("second", "seconds", "sec", "secs", "सेकंड")
    private val amWords = setOf("am", "subah", "सुबह")
    private val pmWords = setOf("pm", "shaam", "sham", "raat", "शाम", "रात", "दोपहर")

    fun parse(raw: String): VoiceCommand? {
        val normalized = normalize(raw)
        if (normalized.isBlank()) return null
        val words = normalized.split(Regex("\\s+")).filter(String::isNotBlank)

        if (words.any(timerWords::contains)) {
            val quantity = words.firstNotNullOfOrNull { token ->
                token.toIntOrNull() ?: numberWords[token]
            } ?: return null
            val multiplier = when {
                words.any(hourWords::contains) -> 3_600_000L
                words.any(secondWords::contains) -> 1_000L
                else -> 60_000L
            }
            val duration = quantity.toLong() * multiplier
            return duration.takeIf { it in 1_000L..86_400_000L }?.let { VoiceCommand.StartTimer(it) }
        }

        if (words.any(alarmWords::contains)) {
            val match = Regex("""(?:^|\s)(\d{1,2})(?::([0-5]\d))?(?:\s*(am|pm))?(?:$|\s)""")
                .find(normalized) ?: return null
            var hour = match.groupValues[1].toIntOrNull() ?: return null
            val minute = match.groupValues[2].takeIf(String::isNotBlank)?.toIntOrNull() ?: 0
            val meridiem = match.groupValues[3].ifBlank {
                when {
                    words.any(amWords::contains) -> "am"
                    words.any(pmWords::contains) -> "pm"
                    else -> ""
                }
            }
            if (minute !in 0..59) return null
            if (meridiem.isNotBlank()) {
                if (hour !in 1..12) return null
                if (meridiem == "pm" && hour < 12) hour += 12
                if (meridiem == "am" && hour == 12) hour = 0
            } else if (hour !in 0..23) return null
            return VoiceCommand.SetAlarm(hour, minute)
        }

        if (words.any(stopwatchWords::contains)) {
            val action = when {
                words.any { it in setOf("reset", "clear", "रीसेट", "साफ") } -> StopwatchAction.RESET
                words.any { it in setOf("lap", "split", "लैप") } -> StopwatchAction.LAP
                words.any { it in setOf("start", "begin", "resume", "shuru", "chalu", "शुरू", "चलाओ", "चालू") } -> StopwatchAction.START
                words.any { it in setOf("pause", "stop", "halt", "band", "rok", "रोक", "बंद") } -> StopwatchAction.PAUSE
                else -> null
            } ?: return null
            return VoiceCommand.Stopwatch(action)
        }
        return null
    }

    private fun normalize(raw: String): String {
        val digits = buildString(raw.length) {
            raw.forEach { ch ->
                append(if (ch in '०'..'९') ('0'.code + (ch.code - '०'.code)).toChar() else ch)
            }
        }.lowercase()
        val tokens = digits.replace(Regex("[^\\p{L}\\p{M}\\p{N}:]+"), " ").trim().split(Regex("\\s+"))
        return tokens.joinToString(" ") { token ->
            when (token) {
                "p.m.", "p.m" -> "pm"
                "a.m.", "a.m" -> "am"
                "घंटे" -> "घंटे"
                else -> token
            }
        }
    }
}
