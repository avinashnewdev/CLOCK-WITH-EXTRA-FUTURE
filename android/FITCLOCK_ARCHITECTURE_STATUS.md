# FitClock architecture migration status

Snapshot: 1 January 2027  
Branch: `native-android/chronos-v1`  
PR #1: Draft, open, not merged.

## Implemented foundation

- Hilt is registered through `FitClockApplication`; `MainActivity` is an injection entry point.
- Room database `FitClockDatabase` has a migration-safety table `legacy_preference_mirror` and DAO.
- Preferences DataStore is provided through Hilt.
- `LegacyPreferencesMigration` copies all `chronos_native_v1` entries into Room as typed serialized values and copies scalar/string-set preferences into DataStore.
- The migration marker is written only after the Room transaction commits. The migration is idempotent and retries after interruption.
- The original SharedPreferences file is deliberately not cleared or rewritten. Existing `LocalStore` consumers continue working while runtime cutover is staged.
- A settings repository and Hilt ViewModel demonstrate the repository/StateFlow path; an instrumentation test checks preservation and repeat-run safety.

## Not yet a full architecture migration

- Alarm, timer, habit, calendar, health and widget records are still read/written through `LocalStore`; the Room table is currently a generic migration mirror, not the final normalized domain schema.
- Settings are mirrored to DataStore, but existing UI state still reads/writes the legacy SharedPreferences API.
- Only a settings-snapshot ViewModel exists so far. The 14 screens have not all been moved to screen-specific ViewModels/StateFlows.
- Navigation Compose is included, but primary/nested routing still uses the existing Compose state structure; a full NavHost cutover is pending.
- Jetpack Glance now provides a live-clock widget with TextClock interoperability. The custom designer's full per-instance feature set still uses the legacy RemoteViews provider.

## Safe next migration stages

1. Add normalized Room entities/DAOs for alarms and timers first, with import/export parity tests.
2. Introduce repositories with dual-read verification, then switch one feature at a time only after tests pass.
3. Migrate settings consumers to DataStore while maintaining a one-way compatibility bridge for older keys.
4. Move screen navigation to NavHost and per-screen Hilt ViewModels after route restoration tests exist.
5. Port each widget design option to Glance and retire the legacy provider only after launcher migration and rollback tests pass.

Do not remove legacy preferences or legacy widget instances until a migration/rollback path is verified.
