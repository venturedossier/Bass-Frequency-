package com.bassfrequency.haptic.ui.screens.spotify

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bassfrequency.haptic.domain.model.SpotifyPlaylist
import com.bassfrequency.haptic.domain.model.SpotifyTrack
import com.bassfrequency.haptic.domain.repository.SpotifyRepository
import com.bassfrequency.haptic.domain.usecase.GetSpotifyPlaylistsUseCase
import com.bassfrequency.haptic.domain.usecase.PlaySpotifyTrackUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class SpotifyUiState {
    object NotAuthenticated : SpotifyUiState()
    object Loading : SpotifyUiState()
    data class Playlists(val items: List<SpotifyPlaylist>) : SpotifyUiState()
    data class Error(val message: String) : SpotifyUiState()
}

data class PlaybackState(
    val currentTrack: SpotifyTrack? = null,
    val isPlaying: Boolean = false,
)

@HiltViewModel
class SpotifyViewModel @Inject constructor(
    private val spotifyRepository: SpotifyRepository,
    private val getPlaylists: GetSpotifyPlaylistsUseCase,
    private val playTrack: PlaySpotifyTrackUseCase,
) : ViewModel() {

    val isAuthenticated: StateFlow<Boolean> = spotifyRepository.isAuthenticated
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _uiState = MutableStateFlow<SpotifyUiState>(SpotifyUiState.NotAuthenticated)
    val uiState: StateFlow<SpotifyUiState> = _uiState.asStateFlow()

    private val _playbackState = MutableStateFlow(PlaybackState())
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    init {
        viewModelScope.launch {
            isAuthenticated.collect { authenticated ->
                if (authenticated) loadPlaylists()
                else _uiState.value = SpotifyUiState.NotAuthenticated
            }
        }
    }

    fun connectSpotify() = spotifyRepository.startAuth()

    fun disconnectSpotify() {
        viewModelScope.launch { spotifyRepository.logout() }
    }

    private fun loadPlaylists() {
        _uiState.value = SpotifyUiState.Loading
        viewModelScope.launch {
            getPlaylists()
                .onSuccess { _uiState.value = SpotifyUiState.Playlists(it) }
                .onFailure { _uiState.value = SpotifyUiState.Error(it.message ?: "Unknown error") }
        }
    }

    fun play(track: SpotifyTrack) {
        viewModelScope.launch {
            playTrack(track.uri)
            _playbackState.value = PlaybackState(currentTrack = track, isPlaying = true)
        }
    }

    fun togglePlayPause() {
        val current = _playbackState.value
        viewModelScope.launch {
            if (current.isPlaying) {
                spotifyRepository.pausePlayback()
                _playbackState.update { it.copy(isPlaying = false) }
            } else if (current.currentTrack != null) {
                playTrack(current.currentTrack.uri)
                _playbackState.update { it.copy(isPlaying = true) }
            }
        }
    }

    fun skipNext() {
        viewModelScope.launch { spotifyRepository.skipNext() }
    }

    fun skipPrevious() {
        viewModelScope.launch { spotifyRepository.skipPrevious() }
    }
}
