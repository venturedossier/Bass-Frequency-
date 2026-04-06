package com.bassfrequency.haptic.core.navigation

/**
 * Type-safe navigation routes for the Compose NavHost.
 */
sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Onboarding : Screen("onboarding")
    data object Home : Screen("home")
    data object Equalizer : Screen("equalizer")
    data object Spotify : Screen("spotify")
    data object PlaylistDetail : Screen("playlist/{playlistId}") {
        fun createRoute(playlistId: String) = "playlist/$playlistId"
    }
    data object Settings : Screen("settings")
    data object Subscription : Screen("subscription")
}
