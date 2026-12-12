package com.workineh.snoozesense.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.workineh.snoozesense.domain.model.AppSettings
import com.workineh.snoozesense.domain.model.AppThemeMode
import com.workineh.snoozesense.domain.repository.SessionRepository
import com.workineh.snoozesense.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settings: SettingsRepository,
    private val sessions: SessionRepository
) : ViewModel() {

    val state: StateFlow<AppSettings> = settings.observeSettings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    private fun update(transform: (AppSettings) -> AppSettings) {
        viewModelScope.launch { settings.update(transform) }
    }

    fun setTheme(mode: AppThemeMode) = update { it.copy(themeMode = mode) }
    fun setSaveAudio(on: Boolean) = update { it.copy(saveAudio = on) }
    fun setNotifications(on: Boolean) = update { it.copy(notificationsEnabled = on) }
    fun setRetentionDays(days: Int) = update { it.copy(audioRetentionDays = days) }
    fun setThreshold(value: Float) = update { it.copy(confidenceThreshold = value) }

    fun deleteAllRecordings() { viewModelScope.launch { sessions.deleteAllRecordings() } }
    fun clearHistory() { viewModelScope.launch { sessions.clearAllHistory() } }
}
