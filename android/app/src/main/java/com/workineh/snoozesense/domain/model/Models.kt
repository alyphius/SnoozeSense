
package com.workineh.snoozesense.domain.model

enum class SoundType {
    SNORING, COUGHING, TALKING, BREATHING, BACKGROUND, UNCERTAIN;

    companion object {
        fun fromName(name: String): SoundType =
            entries.firstOrNull { it.name == name } ?: UNCERTAIN
    }
}

enum class SessionStatus {
    RUNNING, COMPLETED, INTERRUPTED
}

enum class AppThemeMode {
    SYSTEM, LIGHT, DARK
}


data class SleepSession(
    val id: Long,
    val startTime: Long,
    val endTime: Long?,
    val durationSeconds: Long,
    val status: SessionStatus,
    val totalEvents: Int,
    val createdAt: Long,
    val rating: Int = 0,
    val note: String = "",
    val moodTags: String = ""
)


data class SoundEvent(
    val id: Long = 0,
    val sessionId: Long,
    val type: SoundType,
    val confidence: Float,
    val startTimestamp: Long,
    val endTimestamp: Long,
    val audioFilePath: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

data class SleepSummary(
    val sessionId: Long,
    val snoring: Int,
    val coughing: Int,
    val talking: Int,
    val breathing: Int,
    val background: Int,
    val durationSeconds: Long,
    val generatedAt: Long
) {
    val total: Int
        get() = snoring + coughing + talking + breathing + background
}

data class AudioRecording(
    val id: Long = 0,
    val sessionId: Long,
    val filePath: String,
    val startTime: Long,
    val endTime: Long,
    val fileSize: Long
)

data class AppSettings(
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val recordingEnabled: Boolean = true,
    val saveAudio: Boolean = false,
    val audioRetentionDays: Int = 7,
    val notificationsEnabled: Boolean = true,
    val confidenceThreshold: Float = 0.6f,

    // First-launch onboarding
    val onboardingCompleted: Boolean = false,

    // Sleep goal in minutes (8 hours by default)
    val sleepGoalMinutes: Int = 480,

    // Default bedtime: 10:00 PM
    val bedtimeHour: Int = 22,
    val bedtimeMinute: Int = 0,

    // Reminder is off until the user enables it
    val bedtimeReminderEnabled: Boolean = false
)
