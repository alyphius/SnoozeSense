package com.workineh.snoozesense.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sleep_summaries",
    foreignKeys = [ForeignKey(
        entity = SleepSessionEntity::class,
        parentColumns = ["sessionId"],
        childColumns = ["sessionId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["sessionId"], unique = true)]
)
data class SleepSummaryEntity(
    @PrimaryKey(autoGenerate = true) val summaryId: Long = 0,
    val sessionId: Long,
    val totalSnoringEvents: Int,
    val totalCoughingEvents: Int,
    val totalTalkingEvents: Int,
    val totalBreathingEvents: Int,
    val totalBackgroundEvents: Int,
    val totalMonitoringDuration: Long,
    val generatedAt: Long
)
