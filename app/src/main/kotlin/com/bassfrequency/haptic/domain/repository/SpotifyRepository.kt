package com.bassfrequency.haptic.domain.repository

import com.bassfrequency.haptic.domain.model.SpotifyPlaylist
import com.bassfrequency.haptic.domain.model.SpotifyTrack
import kotlinx.coroutines.flow.Flow

interface SpotifyRepository {
    /** True when a valid access token is present. */
    val isAuthenticated: Flow<Boolean>

    /** Initiate the Spotify OAuth2 PKCE login flow. */
    fun startAuth()

    /** Called by MainActivity when the redirect URI is received. */
    fun handleAuthRedirect(code: String)

    /** Clear stored tokens and disconnect. */
    suspend fun logout()

    /** Fetch the current user's playlists from the Web API. */
    suspend fun getPlaylists(): Result<List<SpotifyPlaylist>>

    /** Fetch tracks for a given playlist. */
    suspend fun getPlaylistTracks(playlistId: String): Result<List<SpotifyTrack>>

    /** Play a Spotify track URI via the Android SDK. */
    suspend fun playTrack(trackUri: String)

    /** Pause playback. */
    suspend fun pausePlayback()

    /** Skip to the next track. */
    suspend fun skipNext()

    /** Skip to the previous track. */
    suspend fun skipPrevious()
}
