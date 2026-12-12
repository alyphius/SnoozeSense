package com.workineh.snoozesense.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.workineh.snoozesense.domain.model.SleepSession
import com.workineh.snoozesense.domain.repository.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class HistoryFilter(val label: String, val days: Int?) {
    ALL("All", null), WEEK("7 days", 7), MONTH("30 days", 30)
}

data class HistoryUiState(
    val filter: HistoryFilter = HistoryFilter.ALL,
    val sessions: List<SleepSession> = emptyList()
)

@HiltViewModel
class HistoryViewModel @Inject constructor(private val repo: SessionRepository) : ViewModel() {

    private val filter = MutableStateFlow(HistoryFilter.ALL)

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<HistoryUiState> = filter.flatMapLatest { f ->
        val source = if (f.days == null) repo.observeSessions()
        else repo.observeSessionsBetween(System.currentTimeMillis() - f.days * 86_400_000L, Long.MAX_VALUE)
        source.map { HistoryUiState(f, it) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())

    fun setFilter(f: HistoryFilter) { filter.value = f }

    fun delete(sessionId: Long) {
        viewModelScope.launch { repo.deleteSession(sessionId) }
    }
}
