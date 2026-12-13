package com.workineh.snoozesense.domain.repository

import com.workineh.snoozesense.domain.model.AudioRecording
import com.workineh.snoozesense.domain.model.SessionStatus
import com.workineh.snoozesense.domain.model.SleepSession
import com.workineh.snoozesense.domain.model.SleepSummary
import com.workineh.snoozesense.domain.model.SoundEvent
import com.workineh.snoozesense.domain.model.SoundType
import kotlinx.coroutines.flow.Flow

interface SessionRepository {


    suspend fun updateReflection(
        sessionId: Long,
        rating: Int,
        note: String,
        moodTags: String
    ): Int

    fun observeSessions(): Flow<List<SleepSession>>
    fun observeSessionsBetween(from: Long, to: Long): Flow<List<SleepSession>>
    fun observeSession(sessionId: Long): Flow<SleepSession?>
    fun observeEvents(sessionId: Long): Flow<List<SoundEvent>>
    fun observeSummary(sessionId: Long): Flow<SleepSummary?>
    fun observeAllSummaries(): Flow<List<SleepSummary>>
    fun observeRecordings(sessionId: Long): Flow<List<AudioRecording>>
    fun observeTotalDurationSeconds(): Flow<Long>
    fun observeTotalEvents(): Flow<Int>
    fun observeSoundTypeCounts(): Flow<Map<SoundType, Int>>

    suspend fun startSession(startTime: Long): Long
    suspend fun addEvent(event: SoundEvent): Long
    suspend fun addRecording(recording: AudioRecording): Long
    /** Closes a session and writes its summary from the stored events. */
    suspend fun finishSession(sessionId: Long, endTime: Long, status: SessionStatus = SessionStatus.COMPLETED)
    /** Closes sessions left RUNNING (app/process killed). Returns how many were recovered. */
    suspend fun recoverInterruptedSessions(): Int

    /** Deletes session rows (cascade) and its private audio files. */
    suspend fun deleteSession(sessionId: Long)
    suspend fun clearAllHistory()
    suspend fun deleteAllRecordings()
    /** Deletes recordings older than the retention window. Returns count removed. 0 days = keep. */
    suspend fun purgeExpiredRecordings(now: Long, retentionDays: Int): Int
}
