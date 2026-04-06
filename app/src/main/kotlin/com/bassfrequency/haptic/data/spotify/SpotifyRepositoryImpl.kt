package com.bassfrequency.haptic.data.spotify

import com.bassfrequency.haptic.data.spotify.mapper.SpotifyMapper
import com.bassfrequency.haptic.domain.model.SpotifyPlaylist
import com.bassfrequency.haptic.domain.model.SpotifyTrack
import com.bassfrequency.haptic.domain.repository.SpotifyRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SpotifyRepositoryImpl @Inject constructor(
    private val authManager: SpotifyAuthManager,
    private val apiClient: SpotifyApiClient,
    private val playerController: SpotifyPlayerController,
) : SpotifyRepository {

    override val isAuthenticated: Flow<Boolean> = authManager.isAuthenticated

    override fun startAuth() = authManager.startAuth()

    override fun handleAuthRedirect(code: String) {
        // URI is handled by SpotifyAuthManager via MainActivity
    }

    override suspend fun logout() {
        playerController.disconnect()
        authManager.logout()
    }

    override suspend fun getPlaylists(): Result<List<SpotifyPlaylist>> {
        val token = authManager.getValidBearerToken()
            ?: return Result.failure(IllegalStateException("Not authenticated"))
        return runCatching {
            val page = apiClient.getMyPlaylists(token)
            page.items?.mapNotNull { SpotifyMapper.toPlaylist(it) } ?: emptyList()
        }
    }

    override suspend fun getPlaylistTracks(playlistId: String): Result<List<SpotifyTrack>> {
        val token = authManager.getValidBearerToken()
            ?: return Result.failure(IllegalStateException("Not authenticated"))
        return runCatching {
            val page = apiClient.getPlaylistTracks(token, playlistId)
            page.items?.mapNotNull { it.track?.let { t -> SpotifyMapper.toTrack(t) } } ?: emptyList()
        }
    }

    override suspend fun playTrack(trackUri: String) = playerController.play(trackUri)
    override suspend fun pausePlayback() = playerController.pause()
    override suspend fun skipNext() = playerController.skipNext()
    override suspend fun skipPrevious() = playerController.skipPrevious()
}
