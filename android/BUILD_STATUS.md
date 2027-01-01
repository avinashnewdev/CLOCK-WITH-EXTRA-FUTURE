# FitClock native Android — build and acceptance status

**Snapshot:** 1 January 2027  
**PR:** [#1](https://github.com/avinashnewdev/CLOCK-WITH-EXTRA-FUTURE/pull/1), open and Draft; not merged.  
**Base:** `main` (unchanged).  
**Latest observed PR CI:** [run #371](https://github.com/avinashnewdev/CLOCK-WITH-EXTRA-FUTURE/actions/runs/53089198846), commit `c19243112118a1f2f8b48ad8106038d9b936215c`. The current completion batch is on `fitclock-completion-batch-20270101` and has not been run through CI.

## Latest CI #370 — build green, emulator instrumentation compile failed

| Gate | Run #370 result |
|---|---|
| JDK 17 / Gradle 9.6 setup | Passed |
| Android SDK installation | Passed |
| Optional signing preparation | Passed (no signing secrets configured) |
| Phone unit tests / Android Lint / debug-release APK / release AAB | Passed |
| Wear OS unit tests / Android Lint / debug-release APK | Passed |
| Artifact uploads | Passed |
| Emulator navigation smoke test | **Failed before tests executed** |

**Exact root cause:** `:app:compileDebugAndroidTestKotlin` failed in `LegacyPreferencesMigrationTest.kt` line 13 with `Unresolved reference: toMutablePreferences`. The configured DataStore version exposes the safe `edit { MutablePreferences -> ... }` API; the test imported an unavailable extension. This is an instrumentation-test source compile error, not an emulator boot/navigation failure.

**Code correction in the current untriggered batch:** replace `updateData { current.toMutablePreferences()... }` with `edit { current[...] = ... }` and remove the invalid import. This preserves the idempotency assertion while using the same DataStore API already used by production code. The correction has not yet been verified by CI.

The main Gradle matrix passed on run #370, including phone/Wear unit tests, lint and release artifact generation. The emulator step failed because AndroidTest Kotlin compilation stopped before the navigation smoke test could execute. See [run #370 logs](https://github.com/avinashnewdev/CLOCK-WITH-EXTRA-FUTURE/actions/runs/53086760222).

Local build was not run in this environment because it has no Android SDK and no Gradle executable. Historical green runs on older commits are not proof for the current branch.

## Latest CI #371 — build matrix passed; two instrumentation tests failed

| Gate | Run #371 result |
|---|---|
| JDK 17 / Gradle / Android SDK | Passed |
| Phone unit tests, Lint, debug/release APK and release AAB | Passed |
| Wear unit tests, Lint, debug/release APK | Passed |
| Artifact uploads | Passed |
| AndroidTest Kotlin compilation | Passed; the earlier `toMutablePreferences` compile error is gone |
| LegacyPreferencesMigrationTest | **2/2 passed** |
| ChronosNavigationSmokeTest | **Failed** at `waitForSegment("Clock")` after tapping the already-selected Clock tab |
| TimerCountdownNotificationsTest | **Failed** because the platform active-notification snapshot still contained the timer immediately after cancellation |

The emulator initially reported several `adb: device offline` polls, then booted, installed both APKs and executed all four instrumentation test cases. The XML test result reports 4 tests, 2 failures, 0 errors. The two migration tests passed. This is not an AndroidTest compile failure.

**Current untriggered batch corrections:** (1) return early when the user selects the already-current primary tab, avoiding the redundant `NavController.navigate/popUpTo` call that the log shows was ignored; (2) cancel timer notifications directly through the platform `NotificationManager` (minSdk 26) and allow the test to observe cancellation with a bounded poll. These changes are source-level only until CI is run.

See [run #371](https://github.com/avinashnewdev/CLOCK-WITH-EXTRA-FUTURE/actions/runs/53089198846). The diagnostic artifact recorded the exact failing assertions. Run #371 was triggered by a PR-branch update outside this batch; no workflow has been manually dispatched for the temporary batch.

## Current implementation batch

- Added ten deterministic original PCM16 WAV alarm tunes (44.1 kHz, 10 seconds each) and 20-second preview playback. MainActivity already has one screen-wide tap gesture SoundPool handler; the separate widget-configuration Activity now plays the same tap sound for its card/radio/add/cancel actions. A waveform regression test checks two distinct clicks 280 ms apart; real-device audible timing remains pending.
- Added alarm recurrence, timer-notification action, GPS mock-fix and Wear minute-bucket regression tests.
- Added a Room mirror table, Preferences DataStore provider, Hilt setup, repository and settings ViewModel. The migration test uses an isolated SharedPreferences name and never clears the real `chronos_native_v1` store.
- Primary destinations now use Compose Navigation `NavHost`; the existing nested page state remains to preserve behavior.
- Added a Jetpack Glance live-clock widget. Legacy RemoteViews designer instances remain active for compatibility; full per-design Glance parity is incomplete.
- Added optional environment/CI-secret release signing for phone and Wear modules. No signing secrets or keystore are committed.

## Still not release-accepted

1. Run the consolidated workflow only after the current code batch is complete; verify the same-tab navigation fix, platform notification cancellation and click-waveform regression test.
2. Complete the full Room entity/repository cutover and screen-specific ViewModel migration. Current Room table is a safety mirror, not normalized domain storage.
3. Compare all 17 visual areas against v24 HTML with paired screenshots; the current audit is source-level, not pixel-level sign-off.
4. Run physical Android tests for alarms/audio, notifications, reboot/Doze, mock/real GPS, sensor behavior, offline map packs and OEM launcher widgets.
5. Pair a real Wear OS watch and validate synchronization; verify Health Connect on a supported device.
6. Supply the private signing keystore through GitHub secrets and verify signed phone/Wear artifacts. Until then, release artifacts remain unsigned.
7. Complete regression, accessibility/TalkBack and device acceptance before considering merge.

## Release safety

- PR #1 remains Draft and unmerged.
- Do not merge to `main` until CI, visual and physical-device acceptance is complete.
- Never commit or paste a keystore, signing password or release secret into source control.
