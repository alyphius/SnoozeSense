package com.workineh.snoozesense.data.repository

import androidx.room.withTransaction
import com.workineh.snoozesense.data.local.SnoozeDatabase
import com.workineh.snoozesense.data.local.dao.AudioRecordingDao
import com.workineh.snoozesense.data.local.dao.SleepSessionDao
import com.workineh.snoozesense.data.local.dao.SleepSummaryDao
import com.workineh.snoozesense.data.local.dao.SoundEventDao
import com.workineh.snoozesense.data.local.entity.SleepSessionEntity
import com.workineh.snoozesense.data.local.entity.SleepSummaryEntity
import com.workineh.snoozesense.domain.model.AudioRecording
import com.workineh.snoozesense.domain.model.SessionStatus
import com.workineh.snoozesense.domain.model.SleepSession
import com.workineh.snoozesense.domain.model.SleepSummary
import com.workineh.snoozesense.domain.model.SoundEvent
import com.workineh.snoozesense.domain.model.SoundType
import com.workineh.snoozesense.domain.repository.SessionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionRepositoryImpl @Inject constructor(
    private val db: SnoozeDatabase,
    private val sessionDao: SleepSessionDao,
    private val eventDao: SoundEventDao,
    private val summaryDao: SleepSummaryDao,
    private val recordingDao: AudioRecordingDao
) : SessionRepository {

    override fun observeSessions(): Flow<List<SleepSession>> =
        sessionDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeSessionsBetween(from: Long, to: Long): Flow<List<SleepSession>> =
        sessionDao.observeBetween(from, to).map { list -> list.map { it.toDomain() } }

    override fun observeSession(sessionId: Long): Flow<SleepSession?> =
        sessionDao.observeById(sessionId).map { it?.toDomain() }

    override fun observeEvents(sessionId: Long): Flow<List<SoundEvent>> =
        eventDao.observeBySession(sessionId).map { list -> list.map { it.toDomain() } }

    override fun observeSummary(sessionId: Long): Flow<SleepSummary?> =
        summaryDao.observeBySession(sessionId).map { it?.toDomain() }

    override fun observeAllSummaries(): Flow<List<SleepSummary>> =
        summaryDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeRecordings(sessionId: Long): Flow<List<AudioRecording>> =
        recordingDao.observeBySession(sessionId).map { list -> list.map { it.toDomain() } }

    override fun observeTotalDurationSeconds(): Flow<Long> = sessionDao.observeTotalDuration()

    override fun observeTotalEvents(): Flow<Int> = sessionDao.observeTotalEvents()

    override fun observeSoundTypeCounts(): Flow<Map<SoundType, Int>> =
        eventDao.observeCountsByType().map { rows -> rows.associate { SoundType.fromName(it.soundType) to it.count } }

    override suspend fun startSession(startTime: Long): Long = sessionDao.insert(
        SleepSessionEntity(
            startTime = startTime,
            sessionStatus = SessionStatus.RUNNING.name,
            createdAt = System.currentTimeMillis()
        )
    )

    override suspend fun updateReflection(
        sessionId: Long,
        rating: Int,
        note: String,
        moodTags: String
    ): Int {
        return sessionDao.updateReflection(
            sessionId = sessionId,
            rating = rating.coerceIn(0, 5),
            note = note,
            moodTags = moodTags
        )
    }


    override suspend fun addEvent(event: SoundEvent): Long = eventDao.insert(event.toEntity())

    override suspend fun addRecording(recording: AudioRecording): Long =
        recordingDao.insert(recording.toEntity())

    override suspend fun finishSession(sessionId: Long, endTime: Long, status: SessionStatus) {
        db.withTransaction {
            val session = sessionDao.getById(sessionId) ?: return@withTransaction
            val counts = eventDao.countByType(sessionId).associate { it.soundType to it.count }
            val duration = ((endTime - session.startTime) / 1000).coerceAtLeast(0)
            sessionDao.finish(sessionId, endTime, duration, status.name, counts.values.sum())
            summaryDao.upsert(
                SleepSummaryEntity(
                    sessionId = sessionId,
                    totalSnoringEvents = counts[SoundType.SNORING.name] ?: 0,
                    totalCoughingEvents = counts[SoundType.COUGHING.name] ?: 0,
                    totalTalkingEvents = counts[SoundType.TALKING.name] ?: 0,
                    totalBreathingEvents = counts[SoundType.BREATHING.name] ?: 0,
                    totalBackgroundEvents = counts[SoundType.BACKGROUND.name] ?: 0,
                    totalMonitoringDuration = duration,
                    generatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    override suspend fun recoverInterruptedSessions(): Int {
        val stale = sessionDao.getByStatus(SessionStatus.RUNNING.name)
        stale.forEach { s ->
            val end = eventDao.lastEventEnd(s.sessionId) ?: s.startTime
            finishSession(s.sessionId, end, SessionStatus.INTERRUPTED)
        }
        return stale.size
    }

    override suspend fun deleteSession(sessionId: Long) {
        val paths = HashSet<String>()
        db.withTransaction {
            recordingDao.getBySession(sessionId).forEach { paths += it.filePath }
            paths += eventDao.audioPathsForSession(sessionId)
            sessionDao.deleteById(sessionId) // cascades to events, summary, recordings
        }
        deleteFiles(paths) // DB first, files after: worst case is an orphan file, never a dangling path
    }

    override suspend fun clearAllHistory() {
        val paths = HashSet<String>()
        db.withTransaction {
            recordingDao.getAll().forEach { paths += it.filePath }
            paths += eventDao.allAudioPaths()
            sessionDao.deleteAll()
        }
        deleteFiles(paths)
    }

    override suspend fun deleteAllRecordings() {
        val paths = HashSet<String>()
        db.withTransaction {
            recordingDao.getAll().forEach { paths += it.filePath }
            paths += eventDao.allAudioPaths()
            recordingDao.deleteAll()
            eventDao.clearAllAudioPaths()
        }
        deleteFiles(paths)
    }

    override suspend fun purgeExpiredRecordings(now: Long, retentionDays: Int): Int {
        if (retentionDays <= 0) return 0
        val cutoff = now - retentionDays * 86_400_000L
        val expired = recordingDao.getEndedBefore(cutoff)
        db.withTransaction {
            expired.forEach {
                recordingDao.deleteById(it.recordingId)
                eventDao.clearAudioPath(it.filePath)
            }
        }
        deleteFiles(expired.map { it.filePath })
        return expired.size
    }

    private suspend fun deleteFiles(paths: Collection<String>) = withContext(Dispatchers.IO) {
        paths.forEach { runCatching { File(it).delete() } }
    }
}
