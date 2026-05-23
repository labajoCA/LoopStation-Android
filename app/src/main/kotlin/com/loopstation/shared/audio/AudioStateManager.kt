package com.loopstation.shared.audio

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class AudioState(
    val currentPlaylistId: Long? = null,
    val currentSongId: Long? = null,
    val isPlaying: Boolean = false,
    val currentTime: Int = 0,
    val duration: Int = 0,
    val loopMode: LoopMode = LoopMode.NONE,
    val currentTrackTitle: String = "",
    val currentTrackArtist: String = "",
    val currentTrackUrl: String = ""
)

object AudioStateManager {
    private val _audioState = MutableStateFlow(AudioState())
    val audioState: StateFlow<AudioState> = _audioState

    fun updatePlaylist(playlistId: Long?, songId: Long?, title: String, artist: String, url: String) {
        _audioState.value = _audioState.value.copy(
            currentPlaylistId = playlistId,
            currentSongId = songId,
            currentTrackTitle = title,
            currentTrackArtist = artist,
            currentTrackUrl = url
        )
    }

    fun setIsPlaying(isPlaying: Boolean) {
        _audioState.value = _audioState.value.copy(isPlaying = isPlaying)
    }

    fun updateProgress(currentTime: Int, duration: Int) {
        _audioState.value = _audioState.value.copy(currentTime = currentTime, duration = duration)
    }

    fun setLoopMode(loopMode: LoopMode) {
        _audioState.value = _audioState.value.copy(loopMode = loopMode)
    }

    fun reset() {
        _audioState.value = AudioState()
    }
}

