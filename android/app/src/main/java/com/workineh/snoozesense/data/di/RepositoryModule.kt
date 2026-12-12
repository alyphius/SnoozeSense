package com.workineh.snoozesense.data.di

import com.workineh.snoozesense.data.repository.SessionRepositoryImpl
import com.workineh.snoozesense.data.repository.SettingsRepositoryImpl
import com.workineh.snoozesense.domain.repository.SessionRepository
import com.workineh.snoozesense.domain.repository.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds abstract fun bindSessions(impl: SessionRepositoryImpl): SessionRepository
    @Binds abstract fun bindSettings(impl: SettingsRepositoryImpl): SettingsRepository
}
