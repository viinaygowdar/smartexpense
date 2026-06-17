package com.smartexpense.data.repository

import com.smartexpense.data.local.SettingsPreferences
import com.smartexpense.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val preferences: SettingsPreferences
) : SettingsRepository {

    override val darkMode: Flow<Boolean> = preferences.darkMode

    override suspend fun setDarkMode(enabled: Boolean) =
        preferences.setDarkMode(enabled)
}
