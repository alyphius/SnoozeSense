# Database Design — Room / SQLite

This document describes the documented SnoozeSense database structure. Verify the current Room entities and migrations before modifying the schema.

## 1. Entity Relationship Diagram

```mermaid
erDiagram
  sleep_sessions ||--o{ sound_events : has
  sleep_sessions ||--o| sleep_summaries : has
  sleep_sessions ||--o{ audio_recordings : has

  sleep_sessions {
    long sessionId PK
    long startTime
    long endTime
    long durationSeconds
    string sessionStatus
    int totalEvents
    long createdAt
  }

  sound_events {
    long eventId PK
    long sessionId FK
    string soundType
    float confidence
    long startTimestamp
    long endTimestamp
    string audioFilePath
    long createdAt
  }

  sleep_summaries {
    long summaryId PK
    long sessionId FK_UNIQUE
    int totalSnoringEvents
    int totalCoughingEvents
    int totalTalkingEvents
    int totalBreathingEvents
    int totalBackgroundEvents
    long totalMonitoringDuration
    long generatedAt
  }

  audio_recordings {
    long recordingId PK
    long sessionId FK
    string filePath
    long startTime
    long endTime
    long fileSize
    string retentionStatus
  }

  app_settings {
    int settingsId
    string themeMode
    bool recordingEnabled
    bool saveAudio
    int audioRetentionDays
    bool notificationsEnabled
    float confidenceThreshold
  }
```

## 2. Database Rules

- Child records are associated with sleep sessions.
- Foreign-key cascade behavior is defined by the database entities.
- Audio files, when enabled, are stored separately from Room records.
- Room stores file paths and metadata.
- Timestamps use epoch milliseconds unless specified otherwise.
- Duration values use seconds.
- Enum values are stored as strings.

## 3. Application Settings

Settings include:
- Theme mode.
- Recording preferences.
- Audio retention.
- Notification preferences.
- Confidence threshold.

The documented default for `saveAudio` is false.

## 4. Database Migrations

Migrations are maintained in the Android database implementation.

Avoid destructive migration fallback because it can erase existing user data.
