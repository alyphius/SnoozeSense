package com.workineh.snoozesense.data.di

import android.content.Context
import androidx.room.Room
import com.workineh.snoozesense.data.local.ALL_MIGRATIONS
import com.workineh.snoozesense.data.local.SnoozeDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SnoozeDatabase =
        Room.databaseBuilder(context, SnoozeDatabase::class.java, SnoozeDatabase.NAME)
            .addMigrations(*ALL_MIGRATIONS)
            .build()

    @Provides fun sessionDao(db: SnoozeDatabase) = db.sleepSessionDao()
    @Provides fun eventDao(db: SnoozeDatabase) = db.soundEventDao()
    @Provides fun summaryDao(db: SnoozeDatabase) = db.sleepSummaryDao()
    @Provides fun recordingDao(db: SnoozeDatabase) = db.audioRecordingDao()
    @Provides fun settingsDao(db: SnoozeDatabase) = db.appSettingsDao()
}
