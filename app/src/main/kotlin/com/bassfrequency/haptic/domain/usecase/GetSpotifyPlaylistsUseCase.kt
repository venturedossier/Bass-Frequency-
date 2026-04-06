package com.bassfrequency.haptic.domain.usecase

import com.bassfrequency.haptic.domain.model.SpotifyPlaylist
import com.bassfrequency.haptic.domain.repository.SpotifyRepository
import javax.inject.Inject

class GetSpotifyPlaylistsUseCase @Inject constructor(
    private val spotifyRepository: SpotifyRepository
) {
    suspend operator fun invoke(): Result<List<SpotifyPlaylist>> =
        spotifyRepository.getPlaylists()
}
