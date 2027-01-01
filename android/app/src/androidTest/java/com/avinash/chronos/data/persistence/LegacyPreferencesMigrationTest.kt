package com.avinash.chronos.data.persistence

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.core.toMutablePreferences
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LegacyPreferencesMigrationTest {
    private lateinit var context: Context
    private lateinit var database: FitClockDatabase
    private lateinit var dataStore: DataStore<Preferences>
    private lateinit var dataStoreFile: File
    private lateinit var dataStoreScope: CoroutineScope
    private lateinit var migration: LegacyPreferencesMigration
    private lateinit var testPreferencesName: String

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        testPreferencesName = "fitclock_migration_test_${System.nanoTime()}"
        context.getSharedPreferences(testPreferencesName, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .putString("theme", "dark")
            .putBoolean("clockSeconds", true)
            .putInt("clockSize", 72)
            .putLong("lastStepAtMs", 1_735_689_600_000L)
            .putFloat("widgetOpacity", 0.82f)
            .putStringSet("worldCities", setOf("Asia/Tokyo", "Europe/London"))
            .putString("alarms", """[{"id":7,"hour":7,"minute":30}]""")
            .commit()

        database = Room.inMemoryDatabaseBuilder(
            context,
            FitClockDatabase::class.java
        ).allowMainThreadQueries().build()

        dataStoreFile = File(context.cacheDir, "fitclock-migration-test-${System.nanoTime()}.preferences_pb")
        dataStoreScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        dataStore = PreferenceDataStoreFactory.create(
            scope = dataStoreScope,
            produceFile = { dataStoreFile }
        )
        migration = LegacyPreferencesMigration(context, database, dataStore, testPreferencesName)
    }

    @After
    fun tearDown() {
        database.close()
        dataStoreScope.cancel()
        dataStoreFile.delete()
        context.getSharedPreferences(testPreferencesName, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }

    @Test
    fun copiesLegacyValuesToRoomAndDataStoreWithoutChangingSourcePreferences() = runBlocking {
        val result = migration.migrateIfNeeded()

        assertFalse(result.alreadyComplete)
        assertEquals(7, result.copiedEntries)
        assertEquals(7, database.legacyPreferenceMirrorDao().count())

        val themeMirror = database.legacyPreferenceMirrorDao().findByKey("theme")
        assertEquals("string", themeMirror?.valueType)
        assertEquals("\"dark\"", themeMirror?.serializedValue)

        val alarmsMirror = database.legacyPreferenceMirrorDao().findByKey("alarms")
        assertEquals("string", alarmsMirror?.valueType)
        assertEquals(
            org.json.JSONObject.quote("""[{"id":7,"hour":7,"minute":30}]"""),
            alarmsMirror?.serializedValue
        )

        val migrated = dataStore.data.first()
        assertEquals("dark", migrated[stringPreferencesKey("theme")])
        assertEquals(true, migrated[booleanPreferencesKey("clockSeconds")])
        assertEquals(72, migrated[intPreferencesKey("clockSize")])
        assertEquals(1_735_689_600_000L, migrated[longPreferencesKey("lastStepAtMs")])
        assertEquals(0.82f, migrated[floatPreferencesKey("widgetOpacity")] ?: 0f, 0.0001f)
        assertEquals(setOf("Asia/Tokyo", "Europe/London"), migrated[stringSetPreferencesKey("worldCities")])
        assertEquals(null, migrated[stringPreferencesKey("alarms")])

        // The old source stays available for every existing LocalStore consumer.
        assertEquals(
            "dark",
            context.getSharedPreferences(testPreferencesName, Context.MODE_PRIVATE).getString("theme", null)
        )
        assertEquals(
            """[{"id":7,"hour":7,"minute":30}]""",
            context.getSharedPreferences(testPreferencesName, Context.MODE_PRIVATE).getString("alarms", null)
        )
    }

    @Test
    fun repeatedMigrationIsIdempotentAndDoesNotOverwriteNewerDataStoreValues() = runBlocking {
        migration.migrateIfNeeded()
        dataStore.updateData { current ->
            current.toMutablePreferences().apply {
                this[stringPreferencesKey("theme")] = "light"
            }
        }

        val repeated = migration.migrateIfNeeded()

        assertTrue(repeated.alreadyComplete)
        assertEquals(0, repeated.copiedEntries)
        assertEquals("light", dataStore.data.first()[stringPreferencesKey("theme")])
        assertEquals(7, database.legacyPreferenceMirrorDao().count())
    }


}
