package com.avinash.chronos.wear

import org.junit.Assert.assertEquals
import org.junit.Test

class WearStringsTest {
    @Test
    fun hindiSystemLocaleUsesHinglishLabels() {
        assertEquals("Tracking shuru karein", WearStrings.localize("Start tracking", "hi"))
        assertEquals("Tracking band karein", WearStrings.localize("Stop tracking", "hi"))
        assertEquals("Step tracking chalu hai", WearStrings.localize("Step tracking active", "hi"))
        assertEquals("Connect hone par phone sync yahan dikhega.", WearStrings.localize("Phone sync will appear when connected.", "hi"))
    }

    @Test
    fun englishSystemLocaleKeepsEnglishAndUnknownText() {
        assertEquals("Start tracking", WearStrings.localize("Start tracking", "en"))
        assertEquals("My custom status", WearStrings.localize("My custom status", "hi"))
    }
}
