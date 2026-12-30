# Chronos Android build status

**Snapshot date:** 2026-12-30  
**Status:** Native Android source foundation prepared; APK not built or device-tested.

## Verified in this workspace

- Original `web-prototype/` and `docs/` were preserved in the source package.
- Android manifest and resource XML files parse successfully.
- `CoreLogic.kt` compiles with the installed Kotlin compiler.
- The generated source ZIP passes `unzip -t` integrity verification.
- A text scan found no obvious hard-coded API keys, access tokens, or passwords.
- The native implementation is Kotlin + Jetpack Compose and does not embed the web prototype in a WebView.

## Not verified here

- Full Gradle/Android plugin dependency resolution.
- Full Kotlin + Compose compilation and `testDebugUnitTest` execution.
- Debug or release APK/AAB assembly.
- Pixel-level comparison against the original HTML in an Android emulator.
- Alarm behaviour through reboot, Doze, lock screen, OEM battery restrictions, or exact-alarm permission changes.
- Real sensor behaviour on a phone; the step counter requires supported hardware and user permission.
- Live API calls on a physical network/device.

The workspace did not contain Gradle or an Android SDK, so these steps could not be executed. Do not distribute this source as a release APK until the Android CI workflow passes and the device checks above are completed.

## GitHub upload state

- The remote `main` branch was observed with only `README.md` at the time of inspection.
- A separate branch named `native-android/chronos-v1` was created to avoid changing `main`.
- The generated native project source has **not** been pushed to that branch. The downloadable ZIP is the current delivered source artifact.

## Known feature gaps

See [`FEATURE_STATUS.md`](FEATURE_STATUS.md) and [`README.md`](README.md). In particular: full calendar/habit recurrence and notifications, reminder scheduling, advanced alarm/timer options, stopwatch history, GPS activity sessions/reports, Watch/Health Connect integration, full widget designer, complete localization, and restore-from-backup remain incomplete.
