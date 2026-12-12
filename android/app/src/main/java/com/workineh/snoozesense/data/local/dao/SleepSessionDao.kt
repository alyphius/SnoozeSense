package com.workineh.snoozesense.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.workineh.snoozesense.data.local.entity.SleepSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SleepSessionDao {


    @Query("""
    UPDATE sleep_sessions
    SET rating = :rating,
        note = :note,
        moodTags = :moodTags
    WHERE sessionId = :sessionId
""")
    suspend fun updateReflection(
        sessionId: Long,
        rating: Int,
        note: String,
        moodTags: String
    ): Int

    @Insert suspend fun insert(session: SleepSessionEntity): Long

    @Query("""UPDATE sleep_sessions SET endTime = :endTime, durationSeconds = :duration,
              sessionStatus = :status, totalEvents = :total WHERE sessionId = :id""")
    suspend fun finish(id: Long, endTime: Long, duration: Long, status: String, total: Int)

    @Query("SELECT * FROM sleep_sessions WHERE sessionId = :id")
    suspend fun getById(id: Long): SleepSessionEntity?

    @Query("SELECT * FROM sleep_sessions WHERE sessionStatus = :status")
    suspend fun getByStatus(status: String): List<SleepSessionEntity>

    @Query("SELECT * FROM sleep_sessions ORDER BY startTime DESC")
    fun observeAll(): Flow<List<SleepSessionEntity>>

    @Query("SELECT * FROM sleep_sessions WHERE startTime BETWEEN :from AND :to ORDER BY startTime DESC")
    fun observeBetween(from: Long, to: Long): Flow<List<SleepSessionEntity>>

    @Query("SELECT * FROM sleep_sessions WHERE sessionId = :id")
    fun observeById(id: Long): Flow<SleepSessionEntity?>

    @Query("SELECT COALESCE(SUM(durationSeconds), 0) FROM sleep_sessions")
    fun observeTotalDuration(): Flow<Long>

    @Query("SELECT COALESCE(SUM(totalEvents), 0) FROM sleep_sessions")
    fun observeTotalEvents(): Flow<Int>

    @Query("DELETE FROM sleep_sessions WHERE sessionId = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM sleep_sessions")
    suspend fun deleteAll()
}
