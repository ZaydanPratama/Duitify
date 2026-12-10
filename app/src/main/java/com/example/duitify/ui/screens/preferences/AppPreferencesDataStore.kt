
package com.example.duitify.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore by preferencesDataStore(
    name = "duitify_preferences"
)

enum class AppThemeMode {
    LIGHT,
    DARK,
    SYSTEM
}

data class AppPreferencesState(
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val notificationsEnabled: Boolean = true
)

class AppPreferencesDataStore(
    private val context: Context
) {

    private object PreferencesKeys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val NOTIFICATIONS_ENABLED =
            booleanPreferencesKey("notifications_enabled")
    }

    val preferences: Flow<AppPreferencesState> =
        context.dataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }
            .map { preferences ->

                val themeName = preferences[
                    PreferencesKeys.THEME_MODE
                ] ?: AppThemeMode.SYSTEM.name

                val themeMode = runCatching {
                    AppThemeMode.valueOf(themeName)
                }.getOrDefault(AppThemeMode.SYSTEM)

                AppPreferencesState(
                    themeMode = themeMode,
                    notificationsEnabled = preferences[
                        PreferencesKeys.NOTIFICATIONS_ENABLED
                    ] ?: true
                )
            }

    suspend fun updateThemeMode(themeMode: AppThemeMode) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.THEME_MODE] = themeMode.name
        }
    }

    suspend fun updateNotifications(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.NOTIFICATIONS_ENABLED] = enabled
        }
    }
}
