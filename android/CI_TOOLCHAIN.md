# Android CI toolchain

The native Android build uses the stable AndroidX Compose BOM 2026.12.00. Its current Compose UI and Material 3 artifacts declare a minimum compile SDK of Android 17 QPR1/QPR2.

- Android Gradle Plugin: 9.5.0
- Gradle: 9.6.0
- JDK: 17
- Compile SDK: Android 17 QPR2 (API 37.2)
- Target SDK: 36 (runtime behavior changes are intentionally deferred)
- Minimum SDK: 26

The CI workflow installs platform 37.2 and build-tools 36.0.0 before running unit tests and assembling the debug APK. A successful CI build is not a substitute for physical-device acceptance tests (alarms through reboot/Doze, permissions, sensor availability, notifications, and launcher widget behavior).

## Current compile fixes

The native source now closes the Compose theme scope correctly, handles nullable alarm receiver intents, references the launcher widget description via a string resource, cancels scheduled alarm/timer requests during Clear App Data, and disables Android cloud/device-transfer backup. GPS and microphone permissions are omitted until those native features are implemented.
