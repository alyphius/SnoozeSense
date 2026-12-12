
package com.workineh.snoozesense.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey
    val settingsId: Int = SINGLETON_ID,

    val themeMode: String,
    val recordingEnabled: Boolean,
    val saveAudio: Boolean,
    val audioRetentionDays: Int,
    val notificationsEnabled: Boolean,
    val confidenceThreshold: Float,

    @ColumnInfo(defaultValue = "0")
    val onboardingCompleted: Boolean = false,

    @ColumnInfo(defaultValue = "480")
    val sleepGoalMinutes: Int = 480,

    @ColumnInfo(defaultValue = "22")
    val bedtimeHour: Int = 22,

    @ColumnInfo(defaultValue = "0")
    val bedtimeMinute: Int = 0,

    @ColumnInfo(defaultValue = "0")
    val bedtimeReminderEnabled: Boolean = false
) {
    companion object {
        const val SINGLETON_ID = 1
    }
}
