package com.avinash.chronos.data.persistence

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import dagger.hilt.android.scopes.ViewModelScoped
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

/**
 * Repository boundary for migrated preferences and the auditable legacy snapshot.
 * Feature-specific repositories can be introduced without changing LocalStore in bulk.
 */
@Singleton
class FitClockSettingsRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val mirrorDao: LegacyPreferenceMirrorDao
) {
    val preferences: Flow<Preferences> = dataStore.data

    fun observeLegacySnapshot(): Flow<List<LegacyPreferenceMirrorEntity>> =
        mirrorDao.observeAll()

    suspend fun putString(key: String, value: String) {
        dataStore.edit { it[stringPreferencesKey(key)] = value }
    }
}
