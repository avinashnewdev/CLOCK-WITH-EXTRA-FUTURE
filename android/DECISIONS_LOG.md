# FitClock autonomous decisions log

1. Developed the changes on a temporary review batch branch and promoted the reviewed result to `native-android/chronos-v1` in one final ref update. The batch includes the newest PR-side Glance/Room compatibility fix. `main` remains untouched and PR #1 remains Draft.
2. Stabilized the emulator navigation test with stable tab tags and explicit destination waits. The test still performs actual horizontal swipe gestures; it is not skipped or weakened.
3. Kept the legacy `chronos_native_v1` SharedPreferences file intact. Room/DataStore receive an idempotent mirror, and the migration marker is committed only after the Room transaction.
4. Added a generic Room mirror table first rather than bulk-converting every JSON record in one destructive migration. Existing services continue using LocalStore until each domain has parity tests.
5. Added Hilt application setup, one settings Repository/ViewModel path and a Compose Navigation NavHost for the six primary destinations. Full screen-by-screen MVVM and nested-route migration remains staged.
6. Generated the ten original alarm tunes and tap click locally as deterministic PCM16 WAV; no third-party/copyrighted audio was introduced.
7. Kept existing Chime/Beep/Pulse/Rising and custom-file paths while adding generated tune IDs.
8. Added a Glance live-clock widget using AndroidRemoteViews/TextClock interoperability. Legacy widget instances remain enabled so saved per-design configuration is not lost; full designer parity is pending.
9. Prepared optional phone and Wear release signing from the same environment variables and GitHub secrets because Wear Data Layer pairing requires a common signing identity. No keystore or password is committed.
10. Did not merge PR #1 or label visual/device acceptance complete without screenshot and physical-device evidence.
11. Fixed the Dagger 2.61 / Kotlin 2.5.0 metadata mismatch by adding a `kotlin-metadata-jvm:2.5.0` dependency constraint only to the app KSP configuration, following the Dagger maintainer workaround in [issue #5415](https://github.com/google/dagger/issues/5415). This fix must be verified by the consolidated CI run.
12. Kept the old RemoteViews custom widget provider active alongside Glance so saved per-instance user widget configuration is preserved.
13. Did not claim a local Android build: the working environment has no Android SDK and no Gradle executable.

14. Do not trigger another GitHub Actions run while the code batch is being edited. The latest #370 log was inspected first; the phone/Wear Gradle matrix passed and the emulator step failed compiling AndroidTest because `toMutablePreferences` was unavailable in the configured DataStore API.
15. Correct the migration idempotency test to use `DataStore.edit { MutablePreferences -> ... }`, which is the public mutation API already used by the production migration. Keep the assertion that a second migration does not overwrite newer DataStore settings.
16. Keep the 1.2-second SoundPool sample marked as partially integrated: the sample generation/loader exists, but the current source audit does not find app-wide button/tap invocation. Do not describe it as a fully delivered app-wide interaction until wired and tested.
