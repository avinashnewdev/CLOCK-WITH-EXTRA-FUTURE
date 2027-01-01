package com.avinash.chronos.data.persistence

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.room.withTransaction
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

data class LegacyMigrationResult(
    val copiedEntries: Int,
    val alreadyComplete: Boolean
)

/**
 * One-time, idempotent copy of chronos_native_v1 into the new persistence foundation.
 *
 * Room receives a typed serialized mirror of every SharedPreferences entry. Scalar
 * preferences and string sets are also copied to DataStore. The source SharedPreferences
 * are deliberately not cleared or rewritten, so existing LocalStore callers retain their
 * exact behavior while individual repositories are migrated in later phases.
 */
@Singleton
class LegacyPreferencesMigration @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: FitClockDatabase,
    private val dataStore: DataStore<Preferences>
) {
    private var sourcePreferencesName: String = LEGACY_PREFS_NAME

    /** Constructor for isolated migration tests; production injection always uses the legacy app store. */
    internal constructor(
        context: Context,
        database: FitClockDatabase,
        dataStore: DataStore<Preferences>,
        sourcePreferencesName: String
    ) : this(context, database, dataStore) {
        this.sourcePreferencesName = sourcePreferencesName
    }

    suspend fun migrateIfNeeded(): LegacyMigrationResult {
        val current = dataStore.data.first()
        if (current[MIGRATION_COMPLETE] == true && current[MIGRATION_VERSION] == CURRENT_VERSION) {
            return LegacyMigrationResult(copiedEntries = 0, alreadyComplete = true)
        }

        val source = context.getSharedPreferences(sourcePreferencesName, Context.MODE_PRIVATE)
        val timestamp = System.currentTimeMillis()
        val snapshot = source.all.entries.map { (key, value) ->
            serializeEntry(key, value, timestamp)
        }

        // Room is committed before the DataStore completion marker. If the process is
        // interrupted, the next launch safely upserts the same keys and retries the marker.
        database.withTransaction {
            database.legacyPreferenceMirrorDao().upsertAll(snapshot)
        }

        dataStore.edit { preferences ->
            source.all.forEach { (key, value) ->
                when (value) {
                    // JSON arrays/objects are record payloads, not settings. They
                    // remain in the Room mirror and the unchanged legacy store until their
                    // domain repositories are migrated.
                    is String -> {
                        val trimmed = value.trimStart()
                        if (!trimmed.startsWith("[") && !trimmed.startsWith("{")) {
                            preferences[stringPreferencesKey(key)] = value
                        }
                    }
                    is Boolean -> preferences[booleanPreferencesKey(key)] = value
                    is Int -> preferences[intPreferencesKey(key)] = value
                    is Long -> preferences[longPreferencesKey(key)] = value
                    is Float -> preferences[floatPreferencesKey(key)] = value
                    is Set<*> -> {
                        val strings = value.filterIsInstance<String>()
                        if (strings.size == value.size) {
                            preferences[stringSetPreferencesKey(key)] = strings.toSet()
                        }
                    }
                }
            }
            preferences[MIGRATION_VERSION] = CURRENT_VERSION
            preferences[MIGRATION_COMPLETE] = true
        }

        return LegacyMigrationResult(copiedEntries = snapshot.size, alreadyComplete = false)
    }

    private fun serializeEntry(
        key: String,
        value: Any?,
        timestamp: Long
    ): LegacyPreferenceMirrorEntity {
        val (type, payload) = when (value) {
            is String -> "string" to JSONObject.quote(value)
            is Boolean -> "boolean" to value.toString()
            is Int -> "int" to value.toString()
            is Long -> "long" to value.toString()
            is Float -> "float" to value.toString()
            is Set<*> -> {
                val values = value.filterIsInstance<String>()
                "string_set" to JSONArray(values).toString()
            }
            null -> "null" to JSONObject.NULL.toString()
            else -> "unsupported" to JSONObject.quote(value.toString())
        }
        return LegacyPreferenceMirrorEntity(
            preferenceKey = key,
            valueType = type,
            serializedValue = payload,
            capturedAtMillis = timestamp
        )
    }

    private companion object {
        const val LEGACY_PREFS_NAME = "chronos_native_v1"
        const val CURRENT_VERSION = 1
        val MIGRATION_COMPLETE = booleanPreferencesKey("migration_shared_prefs_complete")
        val MIGRATION_VERSION = intPreferencesKey("migration_shared_prefs_version")
    }
}
