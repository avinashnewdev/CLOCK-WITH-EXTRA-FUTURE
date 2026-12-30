# Chronos Native Android

This is the native Kotlin + Jetpack Compose implementation. It does not use a WebView.

## Build

Open the `android/` folder in Android Studio (JDK 21, Android SDK 36). The project uses Gradle 9.7.0, Android Gradle Plugin 9.3.1, Kotlin 2.4.21 and the Compose BOM 2026.12.00.

From a machine with Gradle 9.7.0 installed:

```bash
gradle :app:testDebugUnitTest :app:assembleDebug
```

Debug APK output:

`app/build/outputs/apk/debug/app-debug.apk`

A GitHub Actions workflow at `.github/workflows/android.yml` runs the unit tests and creates the debug APK as a downloadable workflow artifact.

## Current native implementation

- Native Compose layout based on the original palette and card geometry: `#ECEBE7` background, `#F7F6F3` surfaces, `#F2601F` accent, rounded cards and 6-tab navigation.
- Live clock, full-screen mode, night-mode toggle.
- Alarm scheduling through `AlarmManager.setAlarmClock`, ringtone playback, snooze/stop notification actions, and rescheduling after boot/time or time-zone changes. Android exact-alarm access must be granted by the user.
- Multiple local countdown timers, stopwatch/lap/share, IANA time-zone clocks.
- Open-Meteo geocoding and current-weather API calls. No API key is embedded.
- Speech-recognition intent for timer/alarm/stopwatch phrases.
- Phone hardware step counter via `TYPE_STEP_COUNTER` in an opt-in health foreground service; unavailable sensors do not create simulated counts.
- Body profile, workout log, breathing timer, sleep-session log, local one-off calendar events and habit checklists.
- Basic Android home-screen digital clock widget.
- Local JSON backup export and clear-data action.

## Known gaps before release

The native version is a working foundation, not yet feature-complete parity with the web prototype/FRD. Remaining work includes custom alarm audio/fade/vibration patterns/challenges and full history state machine; timer repeat/tone controls and Pomodoro; stopwatch persistence/best-worst lap history; full recurrence/reminder scheduling for calendar and habits; background activity history, walking sessions, GPS routes and watch/Health Connect merge; sleep sounds and bedtime automation; hydration scheduling; multiple editable widget types and per-widget designer; full Hinglish/English localization; restore-from-backup; and device/OEM regression testing. Watch health metrics must remain hidden unless a compatible data source provides them.

Do not distribute a release build until CI passes and real-device alarm, reboot, Doze, step-sensor, notification and widget tests are completed.

## Verification status

See [`BUILD_STATUS.md`](BUILD_STATUS.md) for the checks that were actually run and the checks that still require Gradle, Android SDK, CI, and a physical device. The current source is not an installable APK and is not release-certified.
