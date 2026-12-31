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

    @Test
    fun nativeToastAndWidgetLabelsUseHinglish() {
        assertEquals("Chronos backup export ho gaya", localizeChronosText("Chronos backup exported", "hi"))
        assertEquals("Agla alarm", localizeChronosText("Next alarm", "hi"))
        assertEquals("Roz ka goal · 8000", localizeChronosText("Daily goal · 8000", "hi"))
        assertEquals("Mausam · FITCLOCK kholein", localizeChronosText("Weather · FITCLOCK kholein", "hi"))
    }

    @Test
    fun dynamicRestoreFailureKeepsTheUnderlyingErrorText() {
        assertEquals("Restore fail hua: Invalid JSON", localizeChronosText("Restore failed: Invalid JSON", "hi"))
    }

    @Test
    fun exactAlarmPermissionHintUsesHinglish() {
        assertEquals(
            "Exact timer alert ke liye Alarms & reminders allow karein",
            localizeChronosText("Allow Alarms & reminders for exact timer alerts", "hi")
        )
    }

    @Test
    fun timerAndOfflineMapLabelsUseHinglish() {
        assertEquals("Chalte hue timers aur unke controls", localizeChronosText("Ongoing countdown timers and their controls", "hi"))
        assertEquals("Timer chal raha hai", localizeChronosText("Timer running", "hi"))
        assertEquals("Internet ke bina isi map ko use karne ke liye latest recorded GPS route area save karein.",
            localizeChronosText("Save the latest recorded GPS route area to use the same map without an internet connection.", "hi"))
        assertEquals("Abhi koi GPS route record nahi hua hai.",
            localizeChronosText("No recorded GPS route is available yet.", "hi"))
        assertEquals("Route map download karein", localizeChronosText("Download route map", "hi"))
        assertEquals("Offline use ke liye taiyaar", localizeChronosText("Ready for offline use", "hi"))
    }

    @Test
    fun notificationStringsUseHinglishWithoutChangingUserText() {
        assertEquals("Abhi shuru", localizeChronosText("Starting now", "hi"))
        assertEquals("5 min mein shuru", localizeChronosText("Starts in 5 min", "hi"))
        assertEquals("Paani peene ka time ho gaya.", localizeChronosText("Time to drink some water.", "hi"))
        assertEquals("My custom reminder", localizeChronosText("My custom reminder", "hi"))
    }


    @Test
    fun newStepAndInactivityLabelsUseHinglish() {
        assertEquals("Roz ka step goal", localizeChronosText("Daily step goal", "hi"))
        assertEquals("Aaj ka step goal poora hua", localizeChronosText("Step goal reached", "hi"))
        assertEquals("Aapne aaj ka step goal poora kar liya.", localizeChronosText("You completed your daily step goal.", "hi"))
        assertEquals("Movement ka reminder", localizeChronosText("Inactivity reminder", "hi"))
        assertEquals("Sync ho raha hai…", localizeChronosText("Syncing…", "hi"))
    }

    @Test
    fun calendarProviderLabelsUseHinglishAndPreserveDynamicCounts() {
        assertEquals("Device sync karein", localizeChronosText("Sync device", "hi"))
        assertEquals("Calendar permission nahi mili. Local events phir bhi kaam karenge.", localizeChronosText("Calendar permission was denied. Local events still work normally.", "hi"))
        assertEquals("Device events sirf dekhne ke liye · 4 occurrence(s) for December 2026.", localizeChronosText("Read-only device events · 4 occurrence(s) for December 2026.", "hi"))
    }

    @Test
    fun emptyStatesButtonsAndVoiceFeedbackUseHinglish() {
        assertEquals("Abhi koi alarm nahi hai. Pehla alarm add karein.", localizeChronosText("No alarms yet. Add your first alarm.", "hi"))
        assertEquals("Abhi koi timer active nahi hai.", localizeChronosText("No active timers.", "hi"))
        assertEquals("World clock shuru karne ke liye ek city add karein.", localizeChronosText("Add a city to start your world clock.", "hi"))
        assertEquals("Workout khatam karke save karein", localizeChronosText("Finish & save workout", "hi"))
        assertEquals("Voice se timer shuru hua", localizeChronosText("Voice timer started", "hi"))
        assertEquals("Speech recognition available nahi hai", localizeChronosText("Speech recognition is not available", "hi"))
    }

    @Test
    fun newHealthVoiceAndReminderLabelsUseHinglish() {
        assertEquals("7 din ka forecast", localizeChronosText("7-day forecast", "hi"))
        assertEquals("Aaj ke total steps · sirf dekhne ke liye", localizeChronosText("Today's aggregated steps · read-only", "hi"))
        assertEquals("Reminder edit karein", localizeChronosText("Edit reminder", "hi"))
        assertEquals("  Zaroori", localizeChronosText("  Important", "hi"))
    }

    @Test
    fun alarmAudibilityWarningUsesHinglish() {
        assertEquals(
            "Silent mode ya Do Not Disturb se alarm ki awaaz dab sakti hai. Volume aur DND settings check karein.",
            localizeChronosText("Silent mode or Do Not Disturb may mute the alarm. Check volume and DND settings.", "hi")
        )
    }

    @Test
    fun emergencyCallConfirmationLabelsUseHinglish() {
        assertEquals("Emergency contact save karein", localizeChronosText("Save emergency contact", "hi"))
        assertEquals("Emergency contact ko call karein?", localizeChronosText("Call emergency contact?", "hi"))
        assertEquals("Dialer kholein", localizeChronosText("Open dialer", "hi"))
    }

    @Test
    fun alarmChallengeLabelsAndProgressUseHinglish() {
        assertEquals("Solve karein: 4 + 3 = ?", localizeChronosText("Solve: 4 + 3 = ?", "hi"))
        assertEquals("2 / 15 baar hilaayein", localizeChronosText("2 / 15 shakes", "hi"))
        assertEquals("3 / 20 steps chalein", localizeChronosText("3 / 20 steps", "hi"))
        assertEquals("Phone ko 15 baar hilaayein", localizeChronosText("Shake your phone 15 times", "hi"))
        assertEquals("Galat jawab. Naya sawal try karein.", localizeChronosText("Incorrect answer. Try the new question.", "hi"))
        assertEquals("Alarm band karein", localizeChronosText("Stop alarm", "hi"))
    }

    @Test
    fun dynamicWidgetWeatherAndActivityLabelsUseHinglish() {
        assertEquals("Privacy settings mein weather band hai", localizeChronosText("Weather off in Privacy", "hi"))
        assertEquals("Weather abhi load nahi hua", localizeChronosText("Weather not loaded", "hi"))
        assertEquals("Kadam · 1234", localizeChronosText("Steps · 1234", "hi"))
        assertEquals("12°C · Clear sky · cache se", localizeChronosText("12°C · Clear sky · cached", "hi"))
        assertEquals("25.00 km · andazatan", localizeChronosText("25.00 km · estimated", "hi"))
    }

    @Test
    fun remainingScreenAndWidgetLabelsUseHinglish() {
        assertEquals("Saans ka nirdeshit abhyas", localizeChronosText("Guided breathing", "hi"))
        assertEquals("Saans ka abhyas shuru", localizeChronosText("Start breathing", "hi"))
        assertEquals("Neend se jagane ka alarm", localizeChronosText("Sleep wake-up", "hi"))
        assertEquals("Voice se set alarm", localizeChronosText("Voice alarm", "hi"))
        assertEquals("Wear OS watch", localizeChronosText("Wear OS watch", "hi"))
        assertEquals("Lakshya 8000", localizeChronosText("Goal 8000", "hi"))
        assertEquals("Lakshya: 8 ghante", localizeChronosText("Target: 8 hours", "hi"))
        assertEquals("Samay · 07:30", localizeChronosText("Time · 07:30", "hi"))
        assertEquals("1250 kadam", localizeChronosText("1250 steps", "hi"))
        assertEquals("Volume · 75%", localizeChronosText("Volume · 75%", "hi"))
    }

    @Test
    fun backupPrivacyNoticeIsLocalized() {
        assertEquals(
            "Backup ek unencrypted JSON file hai. Ismein personal settings, profile aur health/activity history ho sakti hai. Ise private rakhein.",
            localizeChronosText("Backup is an unencrypted JSON file and may include personal settings, profile and health/activity history. Keep it private.", "hi")
        )
    }

    @Test
    fun widgetConfigurationLabelsUseHinglish() {
        assertEquals("FITCLOCK widget configure karein", localizeChronosText("Configure FITCLOCK widget", "hi"))
        assertEquals("Is home screen ke liye saved widget design chunein.", localizeChronosText("Choose one of your saved widget designs for this home-screen instance.", "hi"))
        assertEquals("Widget add karein", localizeChronosText("Add widget", "hi"))
    }

    @Test
    fun voiceRecognitionPromptUsesHinglish() {
        assertEquals(
            "Try karein: paanch minute ka timer, ek ghanta tees minute ka timer, shaam saat tees par alarm, stopwatch shuru",
            localizeChronosText("Try: timer five minutes, timer one hour thirty minutes, alarm at seven thirty pm, stopwatch start", "hi")
        )
    }

    @Test
    fun savedWalkAverageSpeedLabelUsesHinglish() {
        assertEquals("1.2 km · 1200 kadam · 80 kcal · 10:00 · ausat 6.0 km/h", localizeChronosText("1.2 km · 1200 steps · 80 kcal · 10:00 · avg 6.0 km/h", "hi"))
    }

    @Test
    fun customTimerAudioControlsUseHinglish() {
        assertEquals("Meri audio file", localizeChronosText("My audio file", "hi"))
        assertEquals("Audio file chunein", localizeChronosText("Choose audio file", "hi"))
        assertEquals("Audio file badlein", localizeChronosText("Change audio file", "hi"))
        assertEquals("Custom audio select hai", localizeChronosText("Custom audio selected", "hi"))
        assertEquals("Yeh audio file play nahi ho saki", localizeChronosText("Could not play this audio file", "hi"))
    }

    @Test
    fun habitReminderNotificationUsesHinglish() {
        assertEquals("Habit ka reminder", localizeChronosText("Habit reminder", "hi"))
    }

    @Test
    fun dynamicSettingsAndSleepLabelsUseHinglish() {
        assertEquals("8 ghante", localizeChronosText("8 hours", "hi"))
        assertEquals("Ghadi ka size · 120%", localizeChronosText("Clock size · 120%", "hi"))
        assertEquals("Live preview · Digital", localizeChronosText("Live preview · Digital", "hi"))
        assertEquals("Style 3", localizeChronosText("Style 3", "hi"))
        assertEquals("Aakhri recorded night: 7h 30m", localizeChronosText("Last recorded night: 7h 30m", "hi"))
        assertEquals("saans", localizeChronosText("breathing", "hi"))
    }

    @Test
    fun breathingAccessibilityPhasesUseHinglish() {
        assertEquals("Taiyaar", localizeChronosText("Ready", "hi"))
        assertEquals("Saans lein", localizeChronosText("Inhale", "hi"))
        assertEquals("Rokein", localizeChronosText("Hold", "hi"))
        assertEquals("Saans chhodein", localizeChronosText("Exhale", "hi"))
        assertEquals("Saans ke abhyas ka circle", localizeChronosText("Guided breathing circle", "hi"))
    }

    @Test
    fun sleepSummaryLabelsUseHinglish() {
        assertEquals("7 din ki sleep report", localizeChronosText("7-day sleep summary", "hi"))
        assertEquals("Recorded night ka average", localizeChronosText("Average per recorded night", "hi"))
        assertEquals("Goal poori hui nights", localizeChronosText("Goal nights", "hi"))
    }

    @Test
    fun healthConnectVitalsLabelsUseHinglish() {
        assertEquals("Aaj ke steps, heart rate aur SpO₂ · sirf read", localizeChronosText("Today's steps, heart rate and SpO₂ · read-only", "hi"))
        assertEquals("Ausat heart rate", localizeChronosText("Average heart rate", "hi"))
        assertEquals("Aakhri oxygen saturation", localizeChronosText("Latest oxygen saturation", "hi"))
        assertEquals("Aaj ka steps record nahi hai", localizeChronosText("No steps record today", "hi"))
        assertEquals("Aaj heart-rate record nahi hai", localizeChronosText("No heart-rate record today", "hi"))
        assertEquals("Aaj SpO₂ record nahi hai", localizeChronosText("No SpO₂ record today", "hi"))
        assertEquals(
            "Values sirf Health Connect ke shared records se aati hain. Missing records blank rahenge; kuch estimate nahi hoga aur phone steps mein add nahi hoga.",
            localizeChronosText("Values come only from records shared with Health Connect. Missing records stay blank; nothing is estimated or added to phone steps.", "hi")
        )
    }
}
