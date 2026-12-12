package com.workineh.snoozesense.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Metadata only. The audio itself lives in private app storage at [filePath]. */
@Entity(
    tableName = "audio_recordings",
    foreignKeys = [ForeignKey(
        entity = SleepSessionEntity::class,
        parentColumns = ["sessionId"],
        childColumns = ["sessionId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("sessionId"), Index("endTime")]
)
data class AudioRecordingEntity(
    @PrimaryKey(autoGenerate = true) val recordingId: Long = 0,
    val sessionId: Long,
    val filePath: String,
    val startTime: Long,
    val endTime: Long,
    val fileSize: Long,
    val retentionStatus: String = "KEPT"
)
