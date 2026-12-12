package com.workineh.snoozesense.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.workineh.snoozesense.data.local.entity.SoundEventEntity
import kotlinx.coroutines.flow.Flow

data class TypeCount(val soundType: String, val count: Int)

@Dao
interface SoundEventDao {
    @Insert suspend fun insert(event: SoundEventEntity): Long
    @Insert suspend fun insertAll(events: List<SoundEventEntity>)

    @Query("SELECT * FROM sound_events WHERE sessionId = :sessionId ORDER BY startTimestamp ASC")
    fun observeBySession(sessionId: Long): Flow<List<SoundEventEntity>>

    @Query("SELECT soundType AS soundType, COUNT(*) AS count FROM sound_events WHERE sessionId = :sessionId GROUP BY soundType")
    suspend fun countByType(sessionId: Long): List<TypeCount>

    @Query("SELECT soundType AS soundType, COUNT(*) AS count FROM sound_events GROUP BY soundType")
    fun observeCountsByType(): Flow<List<TypeCount>>

    @Query("SELECT MAX(endTimestamp) FROM sound_events WHERE sessionId = :sessionId")
    suspend fun lastEventEnd(sessionId: Long): Long?

    @Query("SELECT audioFilePath FROM sound_events WHERE sessionId = :sessionId AND audioFilePath IS NOT NULL")
    suspend fun audioPathsForSession(sessionId: Long): List<String>

    @Query("SELECT audioFilePath FROM sound_events WHERE audioFilePath IS NOT NULL")
    suspend fun allAudioPaths(): List<String>

    @Query("UPDATE sound_events SET audioFilePath = NULL WHERE audioFilePath = :path")
    suspend fun clearAudioPath(path: String)

    @Query("UPDATE sound_events SET audioFilePath = NULL")
    suspend fun clearAllAudioPaths()
}
