package com.workineh.snoozesense.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sleep_sessions",
    indices = [Index("startTime"), Index("sessionStatus")]
)
data class SleepSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val sessionId: Long = 0,
    val startTime: Long,
    val endTime: Long? = null,
    val durationSeconds: Long = 0,
    val sessionStatus: String,
    val totalEvents: Int = 0,
    val createdAt: Long,

    @ColumnInfo(defaultValue = "0")
    val rating: Int = 0,

    @ColumnInfo(defaultValue = "''")
    val note: String = "",

    @ColumnInfo(defaultValue = "''")
    val moodTags: String = ""
)
