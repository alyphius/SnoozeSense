package com.workineh.snoozesense.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.workineh.snoozesense.data.local.entity.SleepSummaryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SleepSummaryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(summary: SleepSummaryEntity): Long

    @Query("SELECT * FROM sleep_summaries WHERE sessionId = :sessionId")
    fun observeBySession(sessionId: Long): Flow<SleepSummaryEntity?>

    @Query("SELECT * FROM sleep_summaries ORDER BY generatedAt DESC")
    fun observeAll(): Flow<List<SleepSummaryEntity>>
}
