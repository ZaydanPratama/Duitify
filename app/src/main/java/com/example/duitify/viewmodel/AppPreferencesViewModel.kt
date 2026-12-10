
package com.example.duitify.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duitify.data.preferences.AppPreferencesDataStore
import com.example.duitify.data.preferences.AppPreferencesState
import com.example.duitify.data.preferences.AppLanguage
import com.example.duitify.data.preferences.AppThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppPreferencesViewModel(
    private val preferencesDataStore: AppPreferencesDataStore
) : ViewModel() {

    val preferences: StateFlow<AppPreferencesState> =
        preferencesDataStore.preferences.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AppPreferencesState()
        )

    fun updateThemeMode(themeMode: AppThemeMode) {
        viewModelScope.launch {
            preferencesDataStore.updateThemeMode(themeMode)
        }
    }

    fun updateNotifications(enabled: Boolean) {
        viewModelScope.launch {
            preferencesDataStore.updateNotifications(enabled)
        }
    }

    fun updateLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferencesDataStore.updateLanguage(language)
        }
    }
}
