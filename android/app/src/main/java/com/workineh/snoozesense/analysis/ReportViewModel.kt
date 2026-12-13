
package com.workineh.snoozesense.analysis

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.workineh.snoozesense.core.ui.label
import com.workineh.snoozesense.domain.model.SessionStatus
import com.workineh.snoozesense.domain.model.SleepSession
import com.workineh.snoozesense.domain.model.SleepSummary
import com.workineh.snoozesense.domain.model.SoundEvent
import com.workineh.snoozesense.domain.model.SoundType
import com.workineh.snoozesense.domain.repository.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

data class ReportUiState(
    val loading: Boolean = true,
    val session: SleepSession? = null,
    val summary: SleepSummary? = null,
    val events: List<SoundEvent> = emptyList(),
    val previousSession: SleepSession? = null,
    val previousSummary: SleepSummary? = null,
    val insights: List<String> = emptyList()
)

@HiltViewModel
class ReportViewModel @Inject constructor(
    private val repo: SessionRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val requestedId: Long? = savedStateHandle.get<Long>("sessionId")

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<ReportUiState> = repo.observeSessions().flatMapLatest { sessions ->
        val session = if (requestedId != null) {
            sessions.firstOrNull { it.id == requestedId }
        } else {
            sessions.firstOrNull { it.status != SessionStatus.RUNNING }
        }

        if (session == null) {
            flowOf(ReportUiState(loading = false))
        } else {
            combine(
                repo.observeSummary(session.id),
                repo.observeEvents(session.id),
                repo.observeAllSummaries()
            ) { summary, events, allSummaries ->

                val previous = sessions.firstOrNull {
                    it.id != session.id &&
                            it.startTime < session.startTime &&
                            it.status != SessionStatus.RUNNING
                }

                ReportUiState(
                    loading = false,
                    session = session,
                    summary = summary,
                    events = events,
                    previousSession = previous,
                    previousSummary = previous?.let { p ->
                        allSummaries.firstOrNull { it.sessionId == p.id }
                    },
                    insights = buildInsights(summary)
                )
            }
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        ReportUiState()
    )

    fun saveReflection(
        sessionId: Long,
        rating: Int,
        note: String,
        moodTags: List<String>
    ) {
        viewModelScope.launch {
            try {
                val updatedRows = repo.updateReflection(
                    sessionId = sessionId,
                    rating = rating,
                    note = note,
                    moodTags = moodTags.joinToString(",")
                )

                android.util.Log.d(
                    "SleepReflection",
                    if (updatedRows > 0) {
                        "Sleep reflection saved successfully."
                    } else {
                        "Save failed: session $sessionId was not found."
                    }
                )
            } catch (e: Exception) {
                android.util.Log.e(
                    "SleepReflection",
                    "Failed to save sleep reflection.",
                    e
                )
            }
        }
    }

internal fun buildInsights(summary: SleepSummary?): List<String> {
    if (summary == null) {
        return listOf("A summary is generated when a session ends.")
    }

    if (summary.total == 0) {
        return listOf("No sound events were detected in this session.")
    }

    val counts = listOf(
        SoundType.SNORING to summary.snoring,
        SoundType.COUGHING to summary.coughing,
        SoundType.TALKING to summary.talking,
        SoundType.BREATHING to summary.breathing,
        SoundType.BACKGROUND to summary.background
    )

    val top = counts.maxBy { it.second }

    val out = mutableListOf(
        "${top.first.label()} was the most frequent detected sound (${top.second} of ${summary.total} events)."
    )

    val hours = summary.durationSeconds / 3600.0

    if (hours > 0 && summary.snoring > 0) {
        out += "Snoring events averaged " +
                String.format(
                    Locale.getDefault(),
                    "%.1f",
                    summary.snoring / hours
                ) +
                " per hour."
    }

    return out
}}
