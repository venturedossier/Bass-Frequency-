package com.bassfrequency.haptic.ui.screens.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bassfrequency.haptic.domain.model.HapticMode
import com.bassfrequency.haptic.domain.repository.HapticRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class AppTheme(val label: String) { DARK("Dark"), LIGHT("Light"), SYSTEM("System") }

data class SettingsUiState(
    val hapticMode: HapticMode = HapticMode.STRONG,
    val appTheme: AppTheme = AppTheme.SYSTEM,
    val isPremium: Boolean = false,
    val versionName: String = "1.0.0",
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val hapticRepository: HapticRepository,
    private val dataStore: DataStore<Preferences>,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val mode = hapticRepository.loadHapticMode()
            val prefs = dataStore.data.first()
            val themeName = prefs[THEME_KEY] ?: AppTheme.SYSTEM.name
            val theme = runCatching { AppTheme.valueOf(themeName) }.getOrDefault(AppTheme.SYSTEM)
            _uiState.update { it.copy(hapticMode = mode, appTheme = theme) }
        }
    }

    fun setHapticMode(mode: HapticMode) {
        _uiState.update { it.copy(hapticMode = mode) }
        viewModelScope.launch { hapticRepository.saveHapticMode(mode) }
    }

    fun setTheme(theme: AppTheme) {
        _uiState.update { it.copy(appTheme = theme) }
        viewModelScope.launch { dataStore.edit { it[THEME_KEY] = theme.name } }
    }

    companion object {
        val THEME_KEY = stringPreferencesKey("app_theme")
    }
}
