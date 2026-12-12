package com.workineh.snoozesense.data.repository

import com.workineh.snoozesense.data.local.dao.AppSettingsDao
import com.workineh.snoozesense.domain.model.AppSettings
import com.workineh.snoozesense.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val dao: AppSettingsDao
) : SettingsRepository {

    override fun observeSettings(): Flow<AppSettings> =
        dao.observe().map { it?.toDomain() ?: AppSettings() }

    override suspend fun getSettings(): AppSettings = dao.get()?.toDomain() ?: AppSettings()

    override suspend fun update(transform: (AppSettings) -> AppSettings) {
        dao.upsert(transform(getSettings()).toEntity())
    }
}
