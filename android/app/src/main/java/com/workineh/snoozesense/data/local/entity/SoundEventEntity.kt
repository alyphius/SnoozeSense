package com.workineh.snoozesense.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sound_events",
    foreignKeys = [ForeignKey(
        entity = SleepSessionEntity::class,
        parentColumns = ["sessionId"],
        childColumns = ["sessionId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("sessionId"), Index("soundType"), Index("startTimestamp")]
)
data class SoundEventEntity(
    @PrimaryKey(autoGenerate = true) val eventId: Long = 0,
    val sessionId: Long,
    val soundType: String,
    val confidence: Float,
    val startTimestamp: Long,
    val endTimestamp: Long,
    val audioFilePath: String? = null,
    val createdAt: Long
)
