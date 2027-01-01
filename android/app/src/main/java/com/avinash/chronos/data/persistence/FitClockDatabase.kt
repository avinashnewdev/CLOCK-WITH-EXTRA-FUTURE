package com.avinash.chronos.data.persistence

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [LegacyPreferenceMirrorEntity::class],
    version = 1,
    exportSchema = false
)
abstract class FitClockDatabase : RoomDatabase() {
    abstract fun legacyPreferenceMirrorDao(): LegacyPreferenceMirrorDao
}
