package com.avinash.chronos.data.persistence

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

private const val FITCLOCK_SETTINGS_DATASTORE = "fitclock_settings_v1"

/** Preferences DataStore is separate from the legacy SharedPreferences file. */
val Context.fitClockSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = FITCLOCK_SETTINGS_DATASTORE
)
