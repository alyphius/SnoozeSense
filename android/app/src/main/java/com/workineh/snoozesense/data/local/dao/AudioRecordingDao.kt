package com.workineh.snoozesense.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.workineh.snoozesense.data.local.entity.AudioRecordingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AudioRecordingDao {
    @Insert suspend fun insert(recording: AudioRecordingEntity): Long

    @Query("SELECT * FROM audio_recordings WHERE sessionId = :sessionId ORDER BY startTime")
    fun observeBySession(sessionId: Long): Flow<List<AudioRecordingEntity>>

    @Query("SELECT * FROM audio_recordings WHERE sessionId = :sessionId")
    suspend fun getBySession(sessionId: Long): List<AudioRecordingEntity>

    @Query("SELECT * FROM audio_recordings")
    suspend fun getAll(): List<AudioRecordingEntity>

    @Query("SELECT * FROM audio_recordings WHERE endTime < :cutoff")
    suspend fun getEndedBefore(cutoff: Long): List<AudioRecordingEntity>

    @Query("DELETE FROM audio_recordings WHERE recordingId = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM audio_recordings")
    suspend fun deleteAll()
}
