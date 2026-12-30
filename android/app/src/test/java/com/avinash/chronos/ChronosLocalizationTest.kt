package com.avinash.chronos

import com.avinash.chronos.localization.localizeChronosText
import org.junit.Assert.assertEquals
import org.junit.Test

class ChronosLocalizationTest {
    @Test
    fun hinglishLanguageTranslatesPrototypeAndNativeLabels() {
        assertEquals("Aaj", localizeChronosText("Today", "hi"))
        assertEquals("Mausam", localizeChronosText("Weather", "hi"))
    }

    @Test
    fun englishLanguageKeepsEnglishLabels() {
        assertEquals("Today", localizeChronosText("Today", "en"))
        assertEquals("Weather", localizeChronosText("Weather", "en"))
    }

    @Test
    fun unknownUserEnteredTextIsPreserved() {
        val customName = "My custom morning routine"
        assertEquals(customName, localizeChronosText(customName, "hi"))
    }

    @Test
    fun dynamicCompletionPercentUsesHinglishCopy() {
        assertEquals("60% poora", localizeChronosText("60% complete", "hi"))
    }

    @Test
    fun dynamicReminderTimeUsesHinglishPrefix() {
        assertEquals("Har din · 07:30", localizeChronosText("Every day · 07:30", "hi"))
    }
}
