# Android CI toolchain

The versions below are taken from the current Gradle project files and `.github/workflows/android.yml`.

- Android Gradle Plugin: **9.5.0** (`android/build.gradle.kts`)
- Gradle: **9.6.0** (GitHub Actions setup step)
- Kotlin Compose compiler plugin: **2.5.0** (`android/build.gradle.kts`)
- KSP: **2.3.16** (`android/build.gradle.kts`)
- Hilt/Dagger: **2.61** (`android/build.gradle.kts`)
- App KSP metadata dependency constraint: **kotlin-metadata-jvm 2.5.0**, scoped to the `ksp` configuration as the compatibility workaround for [Dagger issue #5415](https://github.com/google/dagger/issues/5415)
- JDK: **17** (GitHub Actions setup step)
- Compile SDK: **Android 37 QPR2 / API 37.2**
- Target SDK: **36**
- Phone minimum SDK: **26**
- Wear OS minimum SDK: **30**

The workflow installs platform `android-37.2` and build-tools `36.0.0`.

## CI gates

The workflow runs:

- Phone app unit tests: `:app:testDebugUnitTest`
- Phone Android Lint: `:app:lintRelease`
- Phone debug APK, release APK and release AAB assembly.
- Wear OS unit tests: `:wear:testDebugUnitTest`
- Wear OS Android Lint: `:wear:lintRelease`
- Wear OS debug and release APK assembly.
- An Android emulator Compose navigation smoke test after build artifacts are produced.
- Artifact upload for debug APKs and release APK/AAB outputs.

A successful CI run only verifies those automated checks. It does not replace physical-device acceptance for alarm scheduling, notification permission, Doze/reboot behavior, audio, sensor availability, GPS, offline map rendering, widget launcher/OEM behavior, Wear OS pairing, Health Connect permissions or pixel-level UI parity.

## Kotlin 2.5.0 / Hilt processor compatibility

Run #365 failed during `:app:hiltJavaCompileDebug` and `:app:hiltJavaCompileRelease`: Kotlin metadata 2.5.0 was newer than the reader bundled in Dagger 2.61. The candidate fix adds a dependency constraint for `org.jetbrains.kotlin:kotlin-metadata-jvm:2.5.0` to the app's `ksp` configuration only; it does not force the version across unrelated Gradle configurations. This is based on the Dagger maintainer's workaround in issue #5415; the next consolidated CI run must confirm the fix.
