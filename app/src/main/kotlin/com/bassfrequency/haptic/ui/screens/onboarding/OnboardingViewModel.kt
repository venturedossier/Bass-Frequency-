package com.bassfrequency.haptic.ui.screens.onboarding

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bassfrequency.haptic.ui.screens.splash.SplashViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : ViewModel() {

    fun markOnboardingDone(onDone: () -> Unit) {
        viewModelScope.launch {
            dataStore.edit { prefs -> prefs[SplashViewModel.ONBOARDING_DONE_KEY] = true }
            onDone()
        }
    }
}
