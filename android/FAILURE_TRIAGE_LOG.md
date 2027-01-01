# Android Failure Triage Log

## ERR-001 — Nested navigation smoke test times out

- **Status:** INVESTIGATING
- **Category:** Android UI test / Compose semantics and navigation interaction
- **Environment:** GitHub Actions Ubuntu runner; JDK 17; Gradle 9.6.0; Android API 32 AOSP x86_64 emulator; test display configured to 390x844 at density 160.
- **Command:** `gradle -p android :app:connectedDebugAndroidTest --info --stacktrace`
- **Observed failing run:** [Run #53138688585](https://github.com/avinashnewdev/CLOCK-WITH-EXTRA-FUTURE/actions/runs/53138688585)
- **Failing test:** `ChronosNavigationSmokeTest.primaryTabsAndNestedClockHealthScreensRemainReachable`
- **First causal failure:** `ComposeTimeoutException` after 45 seconds in `waitForDestinationContent`, called from `clickSegment("Alarm")`. The failing assertion was that the Alarm destination marker text `Alarms` appeared.
- **Not the cause:** Gradle compilation, APK/AAB assembly, lint, timer notification test and legacy-preferences migration tests completed successfully in that run. Emulator shutdown/Netsim messages appeared during cleanup after the test had already failed.
- **What changed in diagnosis:** Earlier attempts relied first on selected-state semantics attached to a tagged tab, then on English visible text. The app uses a custom `ChronosText` localization wrapper and defaults to Hinglish; visible-string matching is therefore a brittle test oracle across the rest of the navigation journey. The repeated Alarm failure also means the tap itself must be distinguished from a marker lookup failure.
- **Current repair strategy:** The native screens now expose stable `chronos-destination-content-<Destination>` semantics tags on their headings. The smoke test now sends a real pointer tap, logs whether the tab becomes selected, and waits for the stable destination tag with the unmerged semantics tree. This keeps the production UI text/design unchanged.
- **Verification:** Pending a successful run of the exact instrumented navigation test on the current branch. Do not mark fixed until the test and adjacent instrumentation tests pass.
- **Relevant commits:** 
  - `24c8bf09a135389feb0aa2883f6fb3be31635f1a` — initial merged-semantics query attempt.
  - `e6316822ee8a7696c2ae10d4c9805b641688b873` — moved test tag after selectable.
  - `5e165b95ba8724d3c5930858f1db0f49ad5b9e2b` — switched content assertion away from selected-state assertion.
  - `7d580f750c49c0c7f4958a7dfb07a8fb789eda2e` — clicked merged selectable node.
  - Current branch adds stable destination tags and pointer-tap diagnostics; verification is pending.

## Acceptance rule

Keep this entry **INVESTIGATING** until the exact previously failing navigation smoke test passes in CI. If it fails again, use the selected-state checkpoint and emulator diagnostics to determine whether the pointer tap was delivered and whether the destination tag entered the semantics tree. Do not delete or weaken the navigation test to obtain a green build.
