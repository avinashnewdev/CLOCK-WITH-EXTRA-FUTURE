# FitClock native Android — build and acceptance status

**Snapshot:** 1 January 2027  
**PR:** [#1](https://github.com/avinashnewdev/CLOCK-WITH-EXTRA-FUTURE/pull/1), open and Draft; not merged.  
**Base:** `main` (unchanged).  
**Latest observed PR CI:** [run #365](https://github.com/avinashnewdev/CLOCK-WITH-EXTRA-FUTURE/actions/runs/53083893506), commit `877f19e556121e6ecc3aadb87bf9d8195aaef154`.

## Latest CI #365 — failed at Hilt processor compilation

| Gate | Run #365 result |
|---|---|
| JDK 17 / Gradle 9.6 setup | Passed |
| Android SDK installation | Passed |
| Phone Android Lint | Passed |
| Wear OS unit tests | Passed |
| Wear OS Android Lint | Passed |
| Wear OS debug/release APK | Built |
| Phone Kotlin debug/release compilation | Passed |
| Phone Hilt Java compilation | **Failed** for debug and release |
| Phone unit-test task | Not completed |
| Phone debug/release APK and release AAB | Not completed |
| Emulator navigation smoke test | Skipped because the earlier build step failed |

**Root cause:** Kotlin compiler metadata is version 2.5.0, but the Dagger/Hilt 2.61 processor's metadata reader only accepts up to 2.4.0. This is not an Android SDK or source-Kotlin syntax failure.

**Candidate fix in the implementation batch:** constrain `org.jetbrains.kotlin:kotlin-metadata-jvm:2.5.0` only in the app's `ksp` dependency constraints, matching the narrow Dagger maintainer workaround in [google/dagger#5415](https://github.com/google/dagger/issues/5415). It has not yet been CI-verified; the consolidated workflow run must confirm it.

Local build was not run in this environment because it has no Android SDK and no Gradle executable. The older [run #321](https://github.com/avinashnewdev/CLOCK-WITH-EXTRA-FUTURE/actions/runs/52927838853) succeeded on commit `9f64b1232a7317379e9e1f67d063f9df51c482b4`, before the current Hilt/Room/Glance/architecture batch. It is historical green evidence, not proof for the new code.

## Current implementation batch

- Added ten deterministic original PCM16 WAV alarm tunes (44.1 kHz, 10 seconds each), 20-second preview playback, and the original generated 1.2-second tap-click.
- Added alarm recurrence, timer-notification action, GPS mock-fix and Wear minute-bucket regression tests.
- Added a Room mirror table, Preferences DataStore provider, Hilt setup, repository and settings ViewModel. The migration test uses an isolated SharedPreferences name and never clears the real `chronos_native_v1` store.
- Primary destinations now use Compose Navigation `NavHost`; the existing nested page state remains to preserve behavior.
- Added a Jetpack Glance live-clock widget. Legacy RemoteViews designer instances remain active for compatibility; full per-design Glance parity is incomplete.
- Added optional environment/CI-secret release signing for phone and Wear modules. No signing secrets or keystore are committed.

## Still not release-accepted

1. Run the full workflow after promoting the reviewed batch; confirm Hilt KSP compatibility, all phone tests/builds and the emulator navigation job.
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
