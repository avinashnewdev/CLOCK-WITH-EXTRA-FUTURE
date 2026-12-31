# Chronos Android native port — build status

**Snapshot:** 31 December 2026  
**Working branch:** `native-android/chronos-v1`  
**Pull request:** [Draft PR #1](https://github.com/avinashnewdev/CLOCK-WITH-EXTRA-FUTURE/pull/1) — open, unmerged and intentionally Draft.  
**Base branch:** `main`  
**Main branch:** unchanged by the native implementation.  
**Latest verified head:** `9f64b1232a7317379e9e1f67d063f9df51c482b4`

## Source and acceptance rules

- `USE GPT /HTML.TXT` is the authoritative prototype/FRD.
- The source prototype contains 14 internal screens and six main navigation tabs; the agreed visual acceptance checklist covers 17 screen/flow areas and states.
- Native implementation is Kotlin + Jetpack Compose. No WebView shortcut is used.
- Preserve the original HTML design and behavior. Do not merge PR #1 until CI, visual comparison and physical-device acceptance are complete.

## Latest successful CI verification

- Workflow: [Android build, run #321](https://github.com/avinashnewdev/CLOCK-WITH-EXTRA-FUTURE/actions/runs/52927838853)
- Commit: `9f64b1232a7317379e9e1f67d063f9df51c482b4`
- Result: **success**.
- Passed steps: JDK/Gradle setup, Android SDK installation, phone app unit tests, phone Android Lint, debug APK build, release APK build, release AAB build, Wear OS unit tests, Wear OS Android Lint, Wear OS debug/release APK builds and artifact uploads.
- Lint report result: phone app **0 errors, 101 warnings, 2 hints**; Wear OS **0 errors, 24 warnings**. Warnings remain visible and have not been suppressed with a lint baseline.
- Artifacts from run #321: `chronos-debug-apk` (60,319,563 bytes), `chronos-wear-debug-apk` (2,938,145 bytes), `chronos-release-unsigned` (76,534,011 bytes), `chronos-wear-release-unsigned` (2,455,217 bytes), and `android-lint-reports`.
- The release APK/AAB artifacts are **unsigned**. Their successful assembly does not mean a signed or release-certified package exists.

## Code-only improvements in the latest pass

- Added Android Lint gates for both app and Wear OS, plus CI upload of HTML/SARIF/text lint reports even when a lint task fails.
- Fixed Wear OS standalone metadata and explicit permission handling around Activity Recognition and legacy GPS provider updates.
- Replaced API-34-only `LocalDate.ofInstant` usage with API-26-compatible `Instant.atZone(...).toLocalDate()`.
- Replaced non-observable system-locale reads in Compose screens with `LocalConfiguration` and collected offline map metadata with Compose state.
- Bundled the official Manrope variable font for offline UI typography and included its SIL Open Font License in app resources. The main app text, clock and widget designer preview use the bundled family by default.
- Updated the README, toolchain and acceptance records to match the actual branch implementation and build settings.

These changes are CI-verified on run #321. Pixel-perfect appearance, physical device behavior and OEM integration are not established by CI.

## Required acceptance before merge/release

1. Compare the agreed 17 visual areas and responsive states against the HTML reference; record screenshots and fix differences without redesigning. No visual area is yet signed off by pixel-level comparison.
2. Test Calendar/Alarm/Timer notifications, reboot and Doze behavior on a real Android device.
3. Download an offline route pack and verify it renders with network disabled.
4. Test GPS, hardware step counter/fallback, fitness calculations and battery/route accuracy.
5. Pair a Wear OS watch and verify minute-bucket synchronization and deduplication.
6. Verify Health Connect provider availability, each requested permission and actual Steps/Heart Rate/SpO2 records.
7. Test Android system speech recognition with microphone/provider available and unavailable.
8. Test weather online, timeout, offline cache and stale-cache indication.
9. Check widget creation/update/font/style on supported OEM launchers.
10. Test the breathing screen with TalkBack and verify phase announcements are understandable and not excessively repeated.
11. Run final regression on the target physical device and record device acceptance.
12. Sign only with the owner's private keystore, stored outside the repository and CI logs.

## Release safety

- PR #1 must remain Draft and unmerged until the acceptance list passes.
- `main` must remain unchanged during this transition.
- CI release APK/AAB outputs are unsigned. Do not describe them as signed or release-certified.
- Never commit or paste keystore material, passwords, API tokens or signing secrets into the repository or chat.
