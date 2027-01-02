# Chronos Native Android

This project is the Kotlin + Jetpack Compose port of the original Chronos prototype. It is a real native Android application; it does not embed the HTML app in a WebView.

## Source of truth and design constraints

- `USE GPT /HTML.TXT` is the authoritative HTML/CSS/JavaScript reference and feature specification.
- Preserve the original warm ivory/charcoal palette, orange accent, Manrope typography, spacing, rounded-card geometry, navigation and interaction behavior.
- Implement browser-only behavior with native Android equivalents without replacing the original design.
- Work remains on `native-android/chronos-v1` through Draft PR #1. Do not merge into `main` until visual and physical-device acceptance is complete.

## Build environment

- JDK: 17
- Gradle: 9.6.0
- Android Gradle Plugin: 9.5.0
- Kotlin Compose compiler plugin: 2.5.0
- Compile SDK: Android 37 QPR2 (API 37.2)
- Target SDK: 36
- Minimum phone SDK: 26
- Minimum Wear OS SDK: 30

Open the `android/` directory in Android Studio, or run:

```bash
gradle -p android :app:testDebugUnitTest :app:lintRelease :app:assembleDebug :app:assembleRelease :app:bundleRelease :wear:testDebugUnitTest :wear:lintRelease :wear:assembleDebug :wear:assembleRelease
```

GitHub Actions runs the same test, lint and build checks. It uploads debug APKs and release APK/AAB artifacts; release artifacts are signed only when the owner supplies the same private keystore and passwords through the documented CI secrets, otherwise they remain unsigned. A green workflow proves only the checks included in that run; it does not prove physical-device acceptance.

## Implemented native areas

The current native branch contains the 14 prototype screens and six main navigation areas, with expanded code paths for clock/analog faces, alarms and dismissal challenges, timers/Pomodoro, stopwatch history, IANA world clocks, weather cache/forecast, voice command parsing, steps and GPS route history, offline MapLibre route packs, fitness/calorie summaries, breathing, sleep schedules/logs, reminders, calendar/provider sync, habits, configurable launcher widgets, settings and JSON backup/restore. A Wear OS companion and read-only Health Connect integration are also present. The official Manrope variable font and its SIL Open Font License are bundled so the app's default text and clock typography do not depend on network access.

See [FEATURE_STATUS.md](FEATURE_STATUS.md) for the per-area implementation notes and the remaining acceptance work. Treat `Implemented foundation` as a code-path status, not proof that a device test passed.

## Not yet release-accepted

- Pixel-level comparison of all agreed screens/states against `USE GPT /HTML.TXT`.
- Physical Android checks for notification delivery, exact-alarm fallback, reboot/Doze, audio, permissions, sensor availability, GPS accuracy, offline tile rendering, weather/network failure and backup restore.
- Wear OS pairing and real watch-to-phone Data Layer synchronization.
- Health Connect provider/permission/record checks on a supported device.
- OEM launcher widget rendering and TalkBack acceptance.
- Final regression and device acceptance.
- Release signing with the owner's private keystore.

Never commit a private keystore, passwords or signing secrets. The CI release outputs are unsigned and are not a signed public release.

## Status documents

- [FEATURE_STATUS.md](FEATURE_STATUS.md) — implementation and remaining feature/device checks.
- [BUILD_STATUS.md](BUILD_STATUS.md) — branch, PR and CI acceptance snapshot.
- [CI_TOOLCHAIN.md](CI_TOOLCHAIN.md) — exact versions used by the project and workflow.


## FitClock stability batch (1 January 2027)

- Primary navigation now uses Compose Navigation `NavHost`; existing nested screen state remains to preserve the current 14 screens and behavior.
- Hilt/Room/Preferences DataStore and a non-destructive legacy preference mirror are present. This is a staged migration, not a completed domain-data migration.
- Ten original generated alarm tunes and a 1.2-second original tap-click are synthesized locally; see [AUDIO_GENERATION.md](AUDIO_GENERATION.md).
- Jetpack Glance provides a live-clock widget while the existing RemoteViews custom designer remains enabled for saved per-instance layouts.
- See [FITCLOCK_ARCHITECTURE_STATUS.md](FITCLOCK_ARCHITECTURE_STATUS.md), [FITCLOCK_UI_PARITY_AUDIT.md](FITCLOCK_UI_PARITY_AUDIT.md), [MANUAL_DEVICE_TEST_CHECKLIST.md](MANUAL_DEVICE_TEST_CHECKLIST.md), [DECISIONS_LOG.md](DECISIONS_LOG.md) and [BUILD_STATUS.md](BUILD_STATUS.md) for precise implementation status and acceptance gaps.
