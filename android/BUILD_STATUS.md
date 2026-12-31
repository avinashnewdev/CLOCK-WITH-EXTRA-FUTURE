# Chronos Android native port — build status

**Snapshot:** 31 December 2026  
**Working branch:** `native-android/chronos-v1`  
**Pull request:** [Draft PR #1](https://github.com/avinashnewdev/CLOCK-WITH-EXTRA-FUTURE/pull/1) — open, unmerged and intentionally Draft.  
**Base branch:** `main`  
**Main branch:** unchanged by the native implementation.

## Source and acceptance rules

- `USE GPT /HTML.TXT` is the authoritative prototype/FRD.
- The source prototype contains 14 internal screens and six main navigation tabs; the agreed visual acceptance checklist covers 17 screen/flow areas and states.
- Native implementation is Kotlin + Jetpack Compose. No WebView shortcut is used.
- Preserve the existing HTML design and behavior. Do not merge PR #1 until CI, visual comparison and physical-device acceptance are complete.

## Latest pre-lint CI verification

- Workflow: [Android build, run #311](https://github.com/avinashnewdev/CLOCK-WITH-EXTRA-FUTURE/actions/runs/52917392306)
- Commit: `5efe9dab6b55341206d3e532748b4b1d1a4b690f`
- Result: **success**.
- Verified steps: checkout, JDK/Gradle setup, Android SDK installation, app unit tests, app debug/release APK build, app release AAB build, Wear OS unit tests, Wear OS debug/release APK builds and artifact uploads.
- Run #311 predates the added Android Lint tasks in this update. The first workflow run after this change must pass before the new lint checks are considered verified.

## Native implementation status

Expanded native code paths are tracked in [FEATURE_STATUS.md](FEATURE_STATUS.md). The current implementation includes the original clock/navigation areas and expanded native modules for alarm, timer, stopwatch, world clock, weather, voice, steps/GPS, offline maps, fitness, breathing, sleep, reminders, calendar, habits, widgets, settings, backup/restore, Wear OS and Health Connect.

This is an implementation summary only. It does not claim that unperformed device, watch, OEM launcher or pixel-comparison checks passed.

## Required acceptance before merge/release

1. Compare the agreed 17 visual areas and responsive states against the HTML reference; record screenshots and fix differences without redesigning.
2. Test Calendar/Alarm/Timer notifications, reboot and Doze behavior on a real Android device.
3. Download an offline route pack and verify it renders with network disabled.
4. Test GPS, hardware step counter/fallback, fitness calculations and battery/route accuracy.
5. Pair a Wear OS watch and verify minute-bucket synchronization and deduplication.
6. Verify Health Connect provider availability, each requested permission and actual Steps/Heart Rate/SpO2 records.
7. Test Android system speech recognition with microphone/provider available and unavailable.
8. Test weather online, timeout, offline cache and stale-cache indication.
9. Check widget creation/update/font/style on supported OEM launchers.
10. Test the breathing screen with TalkBack and verify phase announcements are understandable and not excessively repeated.
11. Run the final regression suite and record device acceptance.
12. Sign only with the owner's private keystore, stored outside the repository and CI logs.

## Release safety

- PR #1 must remain Draft and unmerged until the acceptance list passes.
- `main` must remain unchanged during this transition.
- CI release APK/AAB outputs are unsigned. Do not describe them as signed or release-certified.
- Never commit or paste keystore material, passwords, API tokens or signing secrets into the repository or chat.
