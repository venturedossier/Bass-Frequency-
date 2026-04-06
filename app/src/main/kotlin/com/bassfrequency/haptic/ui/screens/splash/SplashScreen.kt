package com.bassfrequency.haptic.ui.screens.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bassfrequency.haptic.R
import com.bassfrequency.haptic.ui.theme.CyanAccent
import com.bassfrequency.haptic.ui.theme.DeepPurple
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

// ── ViewModel ─────────────────────────────────────────────────────────────

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : ViewModel() {

    sealed class Destination { object Onboarding : Destination(); object Home : Destination() }

    private val _destination = MutableStateFlow<Destination?>(null)
    val destination = _destination.asStateFlow()

    init {
        viewModelScope.launch {
            delay(1_400) // let the logo animation breathe
            val prefs = dataStore.data.first()
            val onboardingDone = prefs[ONBOARDING_DONE_KEY] == true
            _destination.value = if (onboardingDone) Destination.Home else Destination.Onboarding
        }
    }

    companion object {
        val ONBOARDING_DONE_KEY = booleanPreferencesKey("onboarding_done")
    }
}

// ── Screen ─────────────────────────────────────────────────────────────────

@Composable
fun SplashScreen(
    onNavigateToOnboarding: () -> Unit,
    onNavigateToHome: () -> Unit,
    viewModel: SplashViewModel = hiltViewModel(),
) {
    val destination by viewModel.destination.collectAsState()

    LaunchedEffect(destination) {
        when (destination) {
            is SplashViewModel.Destination.Onboarding -> onNavigateToOnboarding()
            is SplashViewModel.Destination.Home       -> onNavigateToHome()
            null -> Unit
        }
    }

    // Logo pulse animation
    val infiniteTransition = rememberInfiniteTransition(label = "logo_pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue  = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "logo_scale",
    )

    // Fade-in
    var alpha by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        animate(0f, 1f, animationSpec = tween(600)) { v, _ -> alpha = v }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.alpha(alpha).scale(scale),
        ) {
            // App name with gradient-like dual color
            Row {
                Text(
                    text = "BASS ",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepPurple,
                    fontSize = 40.sp,
                )
                Text(
                    text = "FREQUENCY",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = CyanAccent,
                    fontSize = 40.sp,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_tagline),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
