package com.workineh.snoozesense.domain.repository

import com.workineh.snoozesense.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeSettings(): Flow<AppSettings>
    suspend fun getSettings(): AppSettings
    suspend fun update(transform: (AppSettings) -> AppSettings)
}
