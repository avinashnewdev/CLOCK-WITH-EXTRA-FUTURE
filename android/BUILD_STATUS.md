# FitClock native Android — build and acceptance status

**Snapshot:** 1 January 2027  
**PR:** [#1](https://github.com/avinashnewdev/CLOCK-WITH-EXTRA-FUTURE/pull/1), open and Draft; not merged.  
**Base:** `main` (unchanged).  
**Latest observed PR CI:** [run #370](https://github.com/avinashnewdev/CLOCK-WITH-EXTRA-FUTURE/actions/runs/53086760222), commit `c9c11f7ee76fc94543ec0e71b9d352314137b12e`.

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

## Current implementation batch

- Added ten deterministic original PCM16 WAV alarm tunes (44.1 kHz, 10 seconds each) and 20-second preview playback. The 1.2-second click sample and SoundPool loader exist, but app-wide click integration and real-device timing verification are still pending.
- Added alarm recurrence, timer-notification action, GPS mock-fix and Wear minute-bucket regression tests.
- Added a Room mirror table, Preferences DataStore provider, Hilt setup, repository and settings ViewModel. The migration test uses an isolated SharedPreferences name and never clears the real `chronos_native_v1` store.
- Primary destinations now use Compose Navigation `NavHost`; the existing nested page state remains to preserve behavior.
- Added a Jetpack Glance live-clock widget. Legacy RemoteViews designer instances remain active for compatibility; full per-design Glance parity is incomplete.
- Added optional environment/CI-secret release signing for phone and Wear modules. No signing secrets or keystore are committed.

## Still not release-accepted

1. Run the full workflow after the current batch is complete; confirm the AndroidTest compile correction and actual emulator navigation job.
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
