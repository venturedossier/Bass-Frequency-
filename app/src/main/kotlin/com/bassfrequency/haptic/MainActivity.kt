package com.bassfrequency.haptic

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bassfrequency.haptic.core.navigation.AppNavGraph
import com.bassfrequency.haptic.data.spotify.SpotifyAuthManager
import com.bassfrequency.haptic.ui.theme.BassFrequencyTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Single-activity host. Manages the Compose NavHost and Spotify OAuth2
 * redirect callback (bassfrequency://callback).
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var spotifyAuthManager: SpotifyAuthManager

    override fun onCreate(savedInstanceState: Bundle?) {
        // Must be called before super.onCreate for the splash screen to work
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            BassFrequencyTheme {
                AppNavGraph()
            }
        }
    }

    /**
     * Handle Spotify OAuth2 redirect: bassfrequency://callback?code=…
     * Android delivers this as a new Intent when launchMode=singleTop.
     */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val uri = intent.data ?: return
        if (uri.scheme == "bassfrequency" && uri.host == "callback") {
            spotifyAuthManager.handleAuthRedirect(uri)
        }
    }
}
