package com.avinash.chronos.data.persistence

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface LegacyPreferenceMirrorDao {
    @Upsert
    suspend fun upsertAll(entries: List<LegacyPreferenceMirrorEntity>)

    @Query("SELECT * FROM legacy_preference_mirror ORDER BY preferenceKey")
    fun observeAll(): Flow<List<LegacyPreferenceMirrorEntity>>

    @Query("SELECT * FROM legacy_preference_mirror WHERE preferenceKey = :key LIMIT 1")
    suspend fun findByKey(key: String): LegacyPreferenceMirrorEntity?

    @Query("SELECT COUNT(*) FROM legacy_preference_mirror")
    suspend fun count(): Int
}
