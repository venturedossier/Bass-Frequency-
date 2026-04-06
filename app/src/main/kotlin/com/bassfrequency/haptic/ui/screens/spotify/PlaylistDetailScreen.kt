package com.bassfrequency.haptic.ui.screens.spotify

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.bassfrequency.haptic.domain.model.SpotifyTrack
import com.bassfrequency.haptic.domain.repository.SpotifyRepository
import com.bassfrequency.haptic.ui.components.PlaybackControls
import com.bassfrequency.haptic.ui.components.SpotifyTrackRow
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

// ── ViewModel ─────────────────────────────────────────────────────────────

sealed class TrackListState {
    object Loading : TrackListState()
    data class Success(val tracks: List<SpotifyTrack>) : TrackListState()
    data class Error(val message: String) : TrackListState()
}

@HiltViewModel
class PlaylistDetailViewModel @Inject constructor(
    private val spotifyRepository: SpotifyRepository,
) : ViewModel() {
    private val _state = MutableStateFlow<TrackListState>(TrackListState.Loading)
    val state: StateFlow<TrackListState> = _state.asStateFlow()

    private val _playbackState = MutableStateFlow(PlaybackState())
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    fun loadTracks(playlistId: String) {
        viewModelScope.launch {
            _state.value = TrackListState.Loading
            spotifyRepository.getPlaylistTracks(playlistId)
                .onSuccess { _state.value = TrackListState.Success(it) }
                .onFailure { _state.value = TrackListState.Error(it.message ?: "Error") }
        }
    }

    fun play(track: SpotifyTrack) {
        viewModelScope.launch {
            spotifyRepository.playTrack(track.uri)
            _playbackState.value = PlaybackState(currentTrack = track, isPlaying = true)
        }
    }

    fun togglePlayPause() {
        val pb = _playbackState.value
        viewModelScope.launch {
            if (pb.isPlaying) {
                spotifyRepository.pausePlayback()
                _playbackState.update { it.copy(isPlaying = false) }
            } else if (pb.currentTrack != null) {
                spotifyRepository.playTrack(pb.currentTrack.uri)
                _playbackState.update { it.copy(isPlaying = true) }
            }
        }
    }

    fun skipNext() { viewModelScope.launch { spotifyRepository.skipNext() } }
    fun skipPrevious() { viewModelScope.launch { spotifyRepository.skipPrevious() } }
}

// ── Screen ─────────────────────────────────────────────────────────────────

@Composable
fun PlaylistDetailScreen(
    playlistId: String,
    onBack: () -> Unit,
    viewModel: PlaylistDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()

    LaunchedEffect(playlistId) { viewModel.loadTracks(playlistId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Playlist") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                )
            )
        },
        bottomBar = {
            PlaybackControls(
                currentTrack = playbackState.currentTrack,
                isPlaying = playbackState.isPlaying,
                onPlayPause = viewModel::togglePlayPause,
                onSkipNext = viewModel::skipNext,
                onSkipPrevious = viewModel::skipPrevious,
            )
        }
    ) { padding ->
        when (val s = state) {
            is TrackListState.Loading -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }

            is TrackListState.Error -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { Text(s.message, color = MaterialTheme.colorScheme.error) }

            is TrackListState.Success -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(padding),
            ) {
                items(s.tracks, key = { it.id }) { track ->
                    SpotifyTrackRow(
                        track = track,
                        isPlaying = playbackState.currentTrack?.id == track.id && playbackState.isPlaying,
                        onPlayClick = { viewModel.play(track) },
                    )
                }
            }
        }
    }
}
