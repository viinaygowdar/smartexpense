package com.smartexpense.domain.repository

import kotlinx.coroutines.flow.Flow

/**
 * Persists lightweight user preferences such as the dark-mode toggle.
 */
interface SettingsRepository {
    val darkMode: Flow<Boolean>
    suspend fun setDarkMode(enabled: Boolean)
}
