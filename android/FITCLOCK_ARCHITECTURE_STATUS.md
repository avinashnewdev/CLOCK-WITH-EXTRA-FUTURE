# FitClock architecture migration status

Snapshot: 1 January 2027  
Working candidate: `fitclock-batch-work-20270101` (review batch; promoted to PR #1 only after source audit).  
PR #1: Draft, open, not merged.

## Implemented foundation

- Hilt is registered through `FitClockApplication`; `MainActivity` is a Hilt entry point and receives `FitClockSettingsViewModel` through the Activity ViewModel factory.
- Room database `FitClockDatabase` has a `legacy_preference_mirror` table and DAO. Schema export is intentionally disabled until a versioned domain schema is introduced.
- Preferences DataStore is provided through Hilt.
- `LegacyPreferencesMigration` copies all `chronos_native_v1` entries into Room as typed serialized values and copies simple scalar/string-set settings into DataStore. JSON arrays/objects remain only in the Room mirror and original preferences until domain repositories are migrated.
- Room writes complete before the DataStore migration marker. The migration is idempotent and the original SharedPreferences file is never cleared or rewritten.
- `FitClockSettingsRepository` and `FitClockSettingsViewModel` provide a Repository/StateFlow path. Theme, language and accent setting callbacks dual-write to legacy preferences and DataStore; current UI still reads the legacy source for compatibility.
- The six primary destinations now sit under a Compose Navigation `NavHost`. Existing nested Clock/Health page state is kept so all current screen flows remain stable. Instant route transitions preserve the prior interaction feel.
- Instrumentation migration tests use a uniquely named test SharedPreferences store and a separate in-memory Room database; they cannot clear the user's actual app preference file.

## Not yet a full architecture migration

- Alarm, timer, habit, calendar, health, widget and history records are still read/written through `LocalStore`; Room is a generic typed safety mirror, not yet normalized domain tables/DAOs.
- Most settings and all feature screens still use the established SharedPreferences API. Only the settings snapshot path has been moved through a Hilt ViewModel/Repository.
- The 14 screens have not all been moved to screen-specific Hilt ViewModels/StateFlows.
- The NavHost owns six primary routes; nested Alarm/Timer/Stopwatch, Steps/Fitness/Breathing/Sleep/Reminders pages still use the existing local state.
- Jetpack Glance now provides a live-clock widget using TextClock interoperability. The custom designer's full per-instance feature set remains on the legacy RemoteViews provider.

## Safe next migration stages

1. Add normalized Room entities/DAOs for alarms and timers, with import/export parity tests.
2. Add feature repositories with dual-read verification, then cut over one feature at a time only after migration/rollback tests pass.
3. Move more settings consumers to DataStore while maintaining a compatibility bridge for the old keys.
4. Add per-screen Hilt ViewModels and migrate nested routes after route restoration tests exist.
5. Port each widget design option to Glance and retire the legacy provider only after launcher migration and rollback tests pass.

Do not remove legacy preferences or legacy widget instances until a migration/rollback path is verified.
