package com.workineh.snoozesense.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.workineh.snoozesense.domain.model.AppThemeMode
import com.workineh.snoozesense.domain.repository.SessionRepository
import com.workineh.snoozesense.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    settings: SettingsRepository,
    private val sessions: SessionRepository
) : ViewModel() {

    val themeMode: StateFlow<AppThemeMode> = settings.observeSettings()
        .map { it.themeMode }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppThemeMode.SYSTEM)

    private val settingsRepo = settings

    init {
        // Enforce the user's audio retention choice on every app start.
        viewModelScope.launch {
            val s = settingsRepo.getSettings()
            sessions.purgeExpiredRecordings(System.currentTimeMillis(), s.audioRetentionDays)
        }
    }
}
