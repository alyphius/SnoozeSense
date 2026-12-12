package com.workineh.snoozesense.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.workineh.snoozesense.domain.model.SleepSession
import com.workineh.snoozesense.domain.model.SoundType
import com.workineh.snoozesense.domain.repository.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

data class DayBar(val label: String, val events: Int)

data class DashboardUiState(
    val latestSession: SleepSession? = null,
    val totalSeconds: Long = 0,
    val totalEvents: Int = 0,
    val snoringEvents: Int = 0,
    val weekly: List<DayBar> = emptyList(),
    val hasSessions: Boolean = false
)

@HiltViewModel
class DashboardViewModel @Inject constructor(repo: SessionRepository) : ViewModel() {

    val state: StateFlow<DashboardUiState> = combine(
        repo.observeSessions(),
        repo.observeTotalDurationSeconds(),
        repo.observeTotalEvents(),
        repo.observeSoundTypeCounts()
    ) { sessions, seconds, events, counts ->
        DashboardUiState(
            latestSession = sessions.firstOrNull(),
            totalSeconds = seconds,
            totalEvents = events,
            snoringEvents = counts[SoundType.SNORING] ?: 0,
            weekly = weeklyBars(sessions),
            hasSessions = sessions.isNotEmpty()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())

    private fun weeklyBars(sessions: List<SleepSession>): List<DayBar> {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val perDay = sessions
            .groupBy { Instant.ofEpochMilli(it.startTime).atZone(zone).toLocalDate() }
            .mapValues { (_, list) -> list.sumOf { it.totalEvents } }
        return (6 downTo 0).map { back ->
            val day = today.minusDays(back.toLong())
            DayBar(day.dayOfWeek.name.first().toString(), perDay[day] ?: 0)
        }
    }
}
