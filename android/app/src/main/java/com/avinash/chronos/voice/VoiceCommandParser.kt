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
        "twenty" to 20, "bees" to 20,
        "thirty" to 30, "tees" to 30, "तीस" to 30,
        "forty" to 40, "chaalis" to 40, "चालीस" to 40,
        "fifty" to 50, "pachaas" to 50, "पचास" to 50,
        "sixty" to 60, "saath" to 60, "साठ" to 60,
        "seventy" to 70, "sattar" to 70, "सत्तर" to 70,
        "eighty" to 80, "assi" to 80, "अस्सी" to 80,
        "ninety" to 90, "nabbe" to 90, "नब्बे" to 90,
        "pachis" to 25, "pachchees" to 25, "पच्चीस" to 25, "paintis" to 35, "पैंतीस" to 35,
        "paitalis" to 45, "पैंतालीस" to 45, "pachpan" to 55, "पचपन" to 55,
        "बीस" to 20
    )

    private val timerWords = setOf("timer", "टाइमर")
    private val alarmWords = setOf("alarm", "अलार्म", "wake", "जगाना")
    private val stopwatchWords = setOf("stopwatch", "stop-watch", "chronometer", "स्टॉपवॉच")
    private val hourWords = setOf("hour", "hours", "hr", "hrs", "h", "घंटा", "घंटे", "घंटों")
    private val minuteWords = setOf("minute", "minutes", "min", "mins", "m", "मिनट")
    private val secondWords = setOf("second", "seconds", "sec", "secs", "s", "सेकंड")
    private val amWords = setOf("am", "morning", "subah", "सुबह")
    private val pmWords = setOf("pm", "evening", "night", "afternoon", "shaam", "sham", "raat", "शाम", "रात", "दोपहर")

    fun parse(raw: String): VoiceCommand? {
        val normalized = normalize(raw)
        if (normalized.isBlank()) return null
        val words = normalized.split(Regex("\\s+")).filter(String::isNotBlank)

        if (words.any(timerWords::contains)) {
            var firstQuantity: Int? = null
            var explicitDurationMs = 0L
            var hasExplicitUnit = false
            var index = 0
            while (index < words.size) {
                val number = parseNumberAt(words, index)
                if (number == null) {
                    index++
                    continue
                }
                if (firstQuantity == null) firstQuantity = number.value

                var unitIndex = index + number.consumed
                while (words.getOrNull(unitIndex)?.let { it in setOf("and", "ka", "ke", "ki", "for", "of") } == true) {
                    unitIndex++
                }
                val unitToken = words.getOrNull(unitIndex)
                val multiplier = when {
                    unitToken != null && unitToken in hourWords -> 3_600_000L
                    unitToken != null && unitToken in minuteWords -> 60_000L
                    unitToken != null && unitToken in secondWords -> 1_000L
                    else -> null
                }
                if (multiplier != null) {
                    explicitDurationMs += number.value.toLong() * multiplier
                    hasExplicitUnit = true
                    index = unitIndex + 1
                } else {
                    index += number.consumed
                }
            }
            val duration = if (hasExplicitUnit) explicitDurationMs
                else firstQuantity?.toLong()?.times(60_000L) ?: return null
            return duration.takeIf { it in 1_000L..86_400_000L }?.let { VoiceCommand.StartTimer(it) }
        }

        if (words.any(alarmWords::contains)) {
            val colonTime = Regex("""(?<!\d)(\d{1,2}):([0-5]\d)(?:\s*(am|pm))?(?!\d)""")
                .find(normalized)
            var hour: Int
            var minute: Int
            if (colonTime != null) {
                hour = colonTime.groupValues[1].toIntOrNull() ?: return null
                minute = colonTime.groupValues[2].toIntOrNull() ?: return null
            } else {
                val hourMatch = words.indices.firstNotNullOfOrNull { wordIndex ->
                    parseNumberAt(words, wordIndex)
                        ?.takeIf { it.value in 0..23 }
                        ?.let { wordIndex to it }
                } ?: return null
                hour = hourMatch.second.value
                var minuteIndex = hourMatch.first + hourMatch.second.consumed
                while (words.getOrNull(minuteIndex)?.let { it in setOf("baje", "bajey", "o'clock", "oclock", "at", "and", "in", "the") } == true) {
                    minuteIndex++
                }
                minute = parseNumberAt(words, minuteIndex)
                    ?.value
                    ?.takeIf { it in 0..59 }
                    ?: 0
            }

            val meridiem = colonTime?.groupValues?.getOrNull(3).orEmpty().ifBlank {
                when {
                    words.any { it == "am" || it in amWords } -> "am"
                    words.any { it == "pm" || it in pmWords } -> "pm"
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

    private data class ParsedNumber(val value: Int, val consumed: Int)

    private fun parseNumberAt(words: List<String>, index: Int): ParsedNumber? {
        val token = words.getOrNull(index) ?: return null
        val value = token.toIntOrNull() ?: numberWords[token] ?: return null
        val next = words.getOrNull(index + 1)
        val nextValue = next?.let { it.toIntOrNull() ?: numberWords[it] }
        if (value in setOf(20, 30, 40, 50, 60, 70, 80, 90) && nextValue != null && nextValue in 1..9) {
            return ParsedNumber(value + nextValue, 2)
        }
        return ParsedNumber(value, 1)
    }

    private fun normalize(raw: String): String {
        val digits = buildString(raw.length) {
            raw.forEach { ch ->
                append(if (ch in '०'..'९') ('0'.code + (ch.code - '०'.code)).toChar() else ch)
            }
        }.lowercase()
        val meridiemNormalized = digits.replace(Regex("""\b([ap])\s*\.?\s*m\.?\b""")) {
            "${it.groupValues[1]}m"
        }
        val separatedNumberUnits = meridiemNormalized.replace(
            Regex("""(?<=\p{N})(?=\p{L})|(?<=\p{L})(?=\p{N})"""),
            " "
        )
        return separatedNumberUnits
            .replace(Regex("[^\\p{L}\\p{M}\\p{N}:]+"), " ")
            .trim()
            .split(Regex("\\s+"))
            .filter(String::isNotBlank)
            .joinToString(" ")
    }
}
