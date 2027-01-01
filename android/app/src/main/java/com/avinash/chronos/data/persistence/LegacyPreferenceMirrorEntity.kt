package com.avinash.chronos.data.persistence

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Lossless typed snapshot of one key in the original chronos_native_v1 preference file.
 *
 * The JSON payload keeps complex LocalStore JSON strings byte-for-byte as strings. This
 * table is a migration safety copy, not yet the runtime source of truth for feature records.
 */
@Entity(tableName = "legacy_preference_mirror")
data class LegacyPreferenceMirrorEntity(
    @PrimaryKey
    val preferenceKey: String,
    val valueType: String,
    val serializedValue: String,
    val capturedAtMillis: Long
)
