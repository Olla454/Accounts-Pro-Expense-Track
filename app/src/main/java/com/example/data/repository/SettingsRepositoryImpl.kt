package com.example.data.repository

import com.example.data.local.dao.SettingsDao
import com.example.data.mapper.toDomain
import com.example.data.mapper.toEntity
import com.example.domain.model.AppSettings
import com.example.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SettingsRepositoryImpl(
    private val settingsDao: SettingsDao
) : SettingsRepository {

    override fun observeSettings(): Flow<AppSettings> {
        return settingsDao.observeSettings().map { entity ->
            entity?.toDomain() ?: AppSettings()
        }
    }

    override suspend fun saveSettings(settings: AppSettings): Result<Unit> {
        return try {
            settingsDao.insertSettings(settings.toEntity())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
