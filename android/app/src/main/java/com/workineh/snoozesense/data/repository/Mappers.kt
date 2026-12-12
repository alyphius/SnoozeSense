
package com.workineh.snoozesense.data.repository

import com.workineh.snoozesense.data.local.entity.AppSettingsEntity
import com.workineh.snoozesense.data.local.entity.AudioRecordingEntity
import com.workineh.snoozesense.data.local.entity.SleepSessionEntity
import com.workineh.snoozesense.data.local.entity.SleepSummaryEntity
import com.workineh.snoozesense.data.local.entity.SoundEventEntity
import com.workineh.snoozesense.domain.model.AppSettings
import com.workineh.snoozesense.domain.model.AppThemeMode
import com.workineh.snoozesense.domain.model.AudioRecording
import com.workineh.snoozesense.domain.model.SessionStatus
import com.workineh.snoozesense.domain.model.SleepSession
import com.workineh.snoozesense.domain.model.SleepSummary
import com.workineh.snoozesense.domain.model.SoundEvent
import com.workineh.snoozesense.domain.model.SoundType


internal fun SleepSessionEntity.toDomain() = SleepSession(
    id = sessionId,
    startTime = startTime,
    endTime = endTime,
    durationSeconds = durationSeconds,
    status = runCatching {
        SessionStatus.valueOf(sessionStatus)
    }.getOrDefault(SessionStatus.INTERRUPTED),
    totalEvents = totalEvents,
    createdAt = createdAt,
    rating = rating,
    note = note,
    moodTags = moodTags
)


internal fun SoundEventEntity.toDomain() = SoundEvent(
    id = eventId,
    sessionId = sessionId,
    type = SoundType.fromName(soundType),
    confidence = confidence,
    startTimestamp = startTimestamp,
    endTimestamp = endTimestamp,
    audioFilePath = audioFilePath,
    createdAt = createdAt
)

internal fun SoundEvent.toEntity() = SoundEventEntity(
    eventId = id,
    sessionId = sessionId,
    soundType = type.name,
    confidence = confidence,
    startTimestamp = startTimestamp,
    endTimestamp = endTimestamp,
    audioFilePath = audioFilePath,
    createdAt = createdAt
)

internal fun SleepSummaryEntity.toDomain() = SleepSummary(
    sessionId = sessionId,
    snoring = totalSnoringEvents,
    coughing = totalCoughingEvents,
    talking = totalTalkingEvents,
    breathing = totalBreathingEvents,
    background = totalBackgroundEvents,
    durationSeconds = totalMonitoringDuration,
    generatedAt = generatedAt
)

internal fun AudioRecordingEntity.toDomain() = AudioRecording(
    id = recordingId,
    sessionId = sessionId,
    filePath = filePath,
    startTime = startTime,
    endTime = endTime,
    fileSize = fileSize
)

internal fun AudioRecording.toEntity() = AudioRecordingEntity(
    recordingId = id,
    sessionId = sessionId,
    filePath = filePath,
    startTime = startTime,
    endTime = endTime,
    fileSize = fileSize
)

internal fun AppSettingsEntity.toDomain() = AppSettings(
    themeMode = runCatching {
        AppThemeMode.valueOf(themeMode)
    }.getOrDefault(AppThemeMode.SYSTEM),
    recordingEnabled = recordingEnabled,
    saveAudio = saveAudio,
    audioRetentionDays = audioRetentionDays,
    notificationsEnabled = notificationsEnabled,
    confidenceThreshold = confidenceThreshold,
    onboardingCompleted = onboardingCompleted,
    sleepGoalMinutes = sleepGoalMinutes,
    bedtimeHour = bedtimeHour,
    bedtimeMinute = bedtimeMinute,
    bedtimeReminderEnabled = bedtimeReminderEnabled
)

internal fun AppSettings.toEntity() = AppSettingsEntity(
    themeMode = themeMode.name,
    recordingEnabled = recordingEnabled,
    saveAudio = saveAudio,
    audioRetentionDays = audioRetentionDays,
    notificationsEnabled = notificationsEnabled,
    confidenceThreshold = confidenceThreshold,
    onboardingCompleted = onboardingCompleted,
    sleepGoalMinutes = sleepGoalMinutes,
    bedtimeHour = bedtimeHour,
    bedtimeMinute = bedtimeMinute,
    bedtimeReminderEnabled = bedtimeReminderEnabled
)
