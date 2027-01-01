package com.avinash.chronos

import android.app.Application
import android.util.Log
import com.avinash.chronos.data.persistence.LegacyPreferencesMigration
import com.avinash.chronos.alarm.GeneratedAlarmTunes
import com.avinash.chronos.alarm.TapClickSound
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Application root for the native FitClock dependency graph.
 *
 * The legacy SharedPreferences file remains untouched. The migration is a background,
 * idempotent mirror into Room and Preferences DataStore; existing screens and services
 * continue reading their established LocalStore API until each feature is migrated.
 */
@HiltAndroidApp
class FitClockApplication : Application() {
    @Inject
    lateinit var legacyPreferencesMigration: LegacyPreferencesMigration

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch(Dispatchers.IO) {
            runCatching { legacyPreferencesMigration.migrateIfNeeded() }
                .onSuccess { result ->
                    Log.i(
                        TAG,
                        "Legacy preference migration: copied=${result.copiedEntries}, alreadyComplete=${result.alreadyComplete}"
                    )
                }
                .onFailure { error ->
                    // Do not block app startup or touch the original preference file on failure.
                    Log.e(TAG, "Legacy preference mirror could not complete; it will retry next launch.", error)
                }

            runCatching {
                GeneratedAlarmTunes.prepareAll(this@FitClockApplication)
                TapClickSound.prepare(this@FitClockApplication)
                Log.i(TAG, "Generated alarm tunes and tap feedback prepared.")
            }.onFailure { error ->
                // A missing cache file never prevents the app or legacy alarms from starting.
                Log.w(TAG, "Generated audio preparation failed; it will retry on the next launch.", error)
            }
        }
    }

    private companion object {
        const val TAG = "FitClockMigration"
    }
}
