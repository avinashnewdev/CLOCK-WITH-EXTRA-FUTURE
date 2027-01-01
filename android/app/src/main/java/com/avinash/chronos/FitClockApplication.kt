package com.avinash.chronos

import android.app.Application
import android.util.Log
import com.avinash.chronos.data.persistence.LegacyPreferencesMigration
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
        applicationScope.launch {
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
        }
    }

    private companion object {
        const val TAG = "FitClockMigration"
    }
}
