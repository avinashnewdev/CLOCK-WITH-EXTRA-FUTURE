package com.avinash.chronos.voice

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VoiceCommandParserTest {
    @Test fun parsesEnglishTimerUnits() {
        assertEquals(VoiceCommand.StartTimer(300_000L), VoiceCommandParser.parse("Set a timer for 5 minutes"))
        assertEquals(VoiceCommand.StartTimer(90_000L), VoiceCommandParser.parse("timer 90 seconds"))
        assertEquals(VoiceCommand.StartTimer(7_200_000L), VoiceCommandParser.parse("2 hour timer"))
    }

    @Test fun parsesRomanHinglishTimer() {
        assertEquals(VoiceCommand.StartTimer(300_000L), VoiceCommandParser.parse("paanch minute ka timer"))
        assertEquals(VoiceCommand.StartTimer(60_000L), VoiceCommandParser.parse("ek minute timer"))
    }

    @Test fun parsesHindiScriptTimerAndDigits() {
        assertEquals(VoiceCommand.StartTimer(300_000L), VoiceCommandParser.parse("टाइमर ५ मिनट"))
        assertEquals(VoiceCommand.StartTimer(7_200_000L), VoiceCommandParser.parse("२ घंटे का टाइमर"))
    }

    @Test fun parsesAlarmWithMeridiemAndHinglishAliases() {
        assertEquals(VoiceCommand.SetAlarm(7, 0), VoiceCommandParser.parse("alarm 7 am"))
        assertEquals(VoiceCommand.SetAlarm(19, 30), VoiceCommandParser.parse("set alarm at 7:30 pm"))
        assertEquals(VoiceCommand.SetAlarm(6, 0), VoiceCommandParser.parse("subah 6 baje alarm"))
        assertEquals(VoiceCommand.SetAlarm(20, 15), VoiceCommandParser.parse("raat 8:15 ka alarm"))
    }

    @Test fun parsesHindiAlarm() {
        assertEquals(VoiceCommand.SetAlarm(6, 0), VoiceCommandParser.parse("सुबह ६ बजे अलार्म"))
        assertEquals(VoiceCommand.SetAlarm(19, 0), VoiceCommandParser.parse("शाम ७ बजे अलार्म"))
    }

    @Test fun rejectsInvalidDurationAndAlarmTime() {
        assertNull(VoiceCommandParser.parse("timer 25 hours"))
        assertNull(VoiceCommandParser.parse("alarm 7:75 pm"))
        assertNull(VoiceCommandParser.parse("alarm 18 pm"))
    }

    @Test fun parsesStopwatchActionsInBothLanguages() {
        assertEquals(VoiceCommand.Stopwatch(StopwatchAction.START), VoiceCommandParser.parse("start stopwatch"))
        assertEquals(VoiceCommand.Stopwatch(StopwatchAction.PAUSE), VoiceCommandParser.parse("stop stopwatch"))
        assertEquals(VoiceCommand.Stopwatch(StopwatchAction.LAP), VoiceCommandParser.parse("stopwatch lap"))
        assertEquals(VoiceCommand.Stopwatch(StopwatchAction.RESET), VoiceCommandParser.parse("stopwatch reset"))
        assertEquals(VoiceCommand.Stopwatch(StopwatchAction.START), VoiceCommandParser.parse("स्टॉपवॉच शुरू"))
        assertEquals(VoiceCommand.Stopwatch(StopwatchAction.PAUSE), VoiceCommandParser.parse("स्टॉपवॉच बंद करो"))
    }

    @Test fun unsupportedSpeechDoesNotCreateAnAction() {
        assertNull(VoiceCommandParser.parse("open settings"))
        assertNull(VoiceCommandParser.parse(""))
    }
}
