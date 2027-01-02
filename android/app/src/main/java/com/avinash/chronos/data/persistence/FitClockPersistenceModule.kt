package com.avinash.chronos.data.persistence

import android.content.Context
import androidx.room.Room
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object FitClockPersistenceModule {
    @Provides
    @Singleton
    fun provideFitClockDatabase(
        @ApplicationContext context: Context
    ): FitClockDatabase = Room.databaseBuilder(
        context,
        FitClockDatabase::class.java,
        "fitclock_database"
    ).build()

    @Provides
    fun provideLegacyPreferenceMirrorDao(
        database: FitClockDatabase
    ): LegacyPreferenceMirrorDao = database.legacyPreferenceMirrorDao()

    @Provides
    @Singleton
    fun provideSettingsDataStore(
        @ApplicationContext context: Context
    ): DataStore<Preferences> = context.fitClockSettingsDataStore
}
