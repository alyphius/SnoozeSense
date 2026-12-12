# Database design (Room / SQLite, version 1)

```mermaid
erDiagram
  sleep_sessions ||--o{ sound_events : has
  sleep_sessions ||--o| sleep_summaries : has
  sleep_sessions ||--o{ audio_recordings : has
  sleep_sessions { long sessionId PK  long startTime  long endTime  long durationSeconds  string sessionStatus  int totalEvents  long createdAt }
  sound_events { long eventId PK  long sessionId FK  string soundType  float confidence  long startTimestamp  long endTimestamp  string audioFilePath  long createdAt }
  sleep_summaries { long summaryId PK  long sessionId FK_UNIQUE  int totalSnoringEvents  int totalCoughingEvents  int totalTalkingEvents  int totalBreathingEvents  int totalBackgroundEvents  long totalMonitoringDuration  long generatedAt }
  audio_recordings { long recordingId PK  long sessionId FK  string filePath  long startTime  long endTime  long fileSize  string retentionStatus }
  app_settings { int settingsId PK  string themeMode  bool recordingEnabled  bool saveAudio  int audioRetentionDays  bool notificationsEnabled  float confidenceThreshold }
```
- All child tables use `ON DELETE CASCADE` to `sleep_sessions`.
- Audio is stored as private files; Room keeps only paths and metadata. `SessionRepositoryImpl.deleteSession` removes DB rows in one transaction, then deletes the files.
- Times are epoch milliseconds, except `durationSeconds`. Enums are stored as strings (`SoundType`, `SessionStatus`).
- `app_settings` is a single row (id 1); defaults live in `AppSettings` (saveAudio = false).
- Migrations: `ALL_MIGRATIONS` in `SnoozeDatabase.kt`; schemas export to `app/schemas/`. Destructive fallback is deliberately not used.
