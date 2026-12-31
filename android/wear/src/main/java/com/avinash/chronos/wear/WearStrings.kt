package com.avinash.chronos.wear

import android.content.Context

/** Small device-locale copy table for the standalone Wear OS companion. */
object WearStrings {
    private val hinglish = mapOf(
        "Start tracking" to "Tracking shuru karein",
        "Stop tracking" to "Tracking band karein",
        "Allow Activity recognition and notifications to track." to "Tracking ke liye Activity recognition aur notifications allow karein.",
        "No step sensor on this watch." to "Is watch mein step sensor available nahi hai.",
        "Step tracking active" to "Step tracking chalu hai",
        "Step tracking is off." to "Step tracking band hai.",
        "Last phone sync:" to "Phone sync aakhri baar:",
        "Phone sync will appear when connected." to "Connect hone par phone sync yahan dikhega.",
        "Counting steps and syncing minute totals to your phone." to "Steps count karke minute totals phone par sync ho rahe hain.",
        "FITCLOCK Watch tracking" to "FITCLOCK Watch tracking"
    )

    fun localize(text: String, language: String): String =
        if (language == "hi") hinglish[text] ?: text else text

    fun localize(context: Context, text: String): String {
        val language = context.resources.configuration.locales.get(0)?.language ?: "en"
        return localize(text, language)
    }
}
