package com.workineh.snoozesense.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.workineh.snoozesense.data.local.dao.AppSettingsDao
import com.workineh.snoozesense.data.local.dao.AudioRecordingDao
import com.workineh.snoozesense.data.local.dao.SleepSessionDao
import com.workineh.snoozesense.data.local.dao.SleepSummaryDao
import com.workineh.snoozesense.data.local.dao.SoundEventDao
import com.workineh.snoozesense.data.local.entity.AppSettingsEntity
import com.workineh.snoozesense.data.local.entity.AudioRecordingEntity
import com.workineh.snoozesense.data.local.entity.SleepSessionEntity
import com.workineh.snoozesense.data.local.entity.SleepSummaryEntity
import com.workineh.snoozesense.data.local.entity.SoundEventEntity

@Database(
    entities = [
        SleepSessionEntity::class,
        SoundEventEntity::class,
        SleepSummaryEntity::class,
        AudioRecordingEntity::class,
        AppSettingsEntity::class
    ],
    version = 3,
    exportSchema = true
)
abstract class SnoozeDatabase : RoomDatabase() {

    abstract fun sleepSessionDao(): SleepSessionDao
    abstract fun soundEventDao(): SoundEventDao
    abstract fun sleepSummaryDao(): SleepSummaryDao
    abstract fun audioRecordingDao(): AudioRecordingDao
    abstract fun appSettingsDao(): AppSettingsDao

    companion object {
        const val NAME = "snoozesense.db"
    }
}

// Existing migration: version 1 -> 2.
// Keep this migration to preserve existing settings.
private val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE app_settings ADD COLUMN onboardingCompleted INTEGER NOT NULL DEFAULT 0"
        )
        db.execSQL(
            "ALTER TABLE app_settings ADD COLUMN sleepGoalMinutes INTEGER NOT NULL DEFAULT 480"
        )
        db.execSQL(
            "ALTER TABLE app_settings ADD COLUMN bedtimeHour INTEGER NOT NULL DEFAULT 22"
        )
        db.execSQL(
            "ALTER TABLE app_settings ADD COLUMN bedtimeMinute INTEGER NOT NULL DEFAULT 0"
        )
        db.execSQL(
            "ALTER TABLE app_settings ADD COLUMN bedtimeReminderEnabled INTEGER NOT NULL DEFAULT 0"
        )
    }
}

// New migration: version 2 -> 3.
// Adds sleep reflection fields without deleting existing sessions.
private val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE sleep_sessions ADD COLUMN rating INTEGER NOT NULL DEFAULT 0"
        )
        db.execSQL(
            "ALTER TABLE sleep_sessions ADD COLUMN note TEXT NOT NULL DEFAULT ''"
        )
        db.execSQL(
            "ALTER TABLE sleep_sessions ADD COLUMN moodTags TEXT NOT NULL DEFAULT ''"
        )
    }
}

val ALL_MIGRATIONS: Array<Migration> = arrayOf(
    MIGRATION_1_2,
    MIGRATION_2_3
)
