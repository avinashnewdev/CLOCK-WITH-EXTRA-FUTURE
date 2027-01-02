# Original FitClock generated audio

FitClock generates its own audio locally. It does not download or embed copyrighted melodies or third-party samples.

## Alarm tunes

Ten deterministic original patterns are generated in the app's private files directory:

- Sunrise Bells
- Morning Walk
- Calm Waves
- Pulse Run
- Glass Drops
- Night Echo
- Ocean Breeze
- Quick Step
- Crystal Path
- Soft Landing

Every output is mono PCM16 WAV at 44.1 kHz and exactly 10.0 seconds. The generator defines note-frequency sequences, beat lengths, waveform character and decay envelopes. Files are cached in `files/fitclock-generated-audio/`; the selected alarm tune loops until stopped or the configured sound duration ends.

Generated tune previews loop for 20 seconds. Existing Chime, Beep, Pulse, Rising ToneGenerator sounds and user-selected audio files remain available.

## Tap click

The fixed tap sound is a 1.2-second PCM16 WAV containing two short resonant clicks separated by 280 ms and a low-level decaying tail. SoundPool is used for low-latency UI playback. MainActivity already routes ordinary screen taps through one global gesture handler; WidgetConfigActivity now invokes the same sound for design selection, radio selection, Add widget and Cancel. Avoid adding a second explicit sound call to MainActivity controls because that would double-play under the global handler.

## Source and tests

- Generator: `GeneratedAlarmTunes.kt`
- Tap playback: `TapClickSound.kt`
- Alarm playback: `AlarmRingService.kt`
- Preview playback: `TimerAudioPreviewer.kt`
- Startup preparation: `FitClockApplication.kt`
- Regression tests: `GeneratedAlarmTunesTest.kt` (including RMS-window checks for the first click, quiet gap and second click at 280 ms)

Synthesis is deterministic for each tune ID; the same code and sample rate produce the same PCM samples.
