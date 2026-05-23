package com.loopstation.shared.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import com.loopstation.shared.data.Song
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AudioPlayerService(context: Context) {
    private var mediaPlayer: MediaPlayer? = null
    private var progressUpdateJob: Job? = null
    
    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying
    
    private val _currentSong = MutableStateFlow<Song?>(null)
    val currentSong: StateFlow<Song?> = _currentSong
    
    private val _currentPlaylistId = MutableStateFlow<Long?>(null)
    val currentPlaylistId: StateFlow<Long?> = _currentPlaylistId
    
    private val _currentPosition = MutableStateFlow(0)
    val currentPosition: StateFlow<Int> = _currentPosition
    
    private val _duration = MutableStateFlow(0)
    val duration: StateFlow<Int> = _duration
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private var playlist: List<Song> = emptyList()
    private var currentIndex: Int = -1

    fun playSong(song: Song, contextPlaylist: List<Song> = emptyList(), playlistId: Long? = null) {
        if (contextPlaylist.isNotEmpty()) {
            playlist = contextPlaylist
            currentIndex = playlist.indexOfFirst { it.id == song.id }
        } else {
            playlist = listOf(song)
            currentIndex = 0
        }
        
        _currentPlaylistId.value = playlistId
        playInternal(song)
    }

    private fun playInternal(song: Song) {
        val url = song.audioUrl ?: return
        _currentSong.value = song
        loadAudio(url) {
            play()
        }
    }

    fun next() {
        if (playlist.isNotEmpty() && currentIndex < playlist.size - 1) {
            currentIndex++
            playInternal(playlist[currentIndex])
        }
    }

    fun previous() {
        if (playlist.isNotEmpty() && currentIndex > 0) {
            currentIndex--
            playInternal(playlist[currentIndex])
        }
    }

    private fun loadAudio(audioUrl: String, onPrepared: () -> Unit = {}) {
        try {
            _isLoading.value = true
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(audioUrl)
                setOnPreparedListener {
                    _duration.value = it.duration
                    _isLoading.value = false
                    onPrepared()
                }
                setOnCompletionListener { 
                    if (currentIndex < playlist.size - 1) {
                        next()
                    } else {
                        _isPlaying.value = false
                    }
                }
                prepareAsync()
            }
        } catch (e: Exception) {
            _isLoading.value = false
            Log.e("AudioPlayer", "Error loading audio: $audioUrl", e)
        }
    }
    
    fun play() {
        mediaPlayer?.start()
        _isPlaying.value = true
        startProgressUpdates()
    }
    
    fun pause() {
        mediaPlayer?.pause()
        _isPlaying.value = false
        progressUpdateJob?.cancel()
    }
    
    fun stop() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        _isPlaying.value = false
        _currentSong.value = null
        _currentPlaylistId.value = null
        progressUpdateJob?.cancel()
    }

    fun seekTo(position: Int) {
        mediaPlayer?.seekTo(position)
        _currentPosition.value = position
    }

    private fun startProgressUpdates() {
        progressUpdateJob?.cancel()
        progressUpdateJob = CoroutineScope(Dispatchers.Main).launch {
            while (_isPlaying.value) {
                mediaPlayer?.let { 
                    if (it.isPlaying) {
                        _currentPosition.value = it.currentPosition 
                    }
                }
                delay(500)
            }
        }
    }
    
    fun release() {
        mediaPlayer?.release()
        mediaPlayer = null
        progressUpdateJob?.cancel()
    }
}

enum class LoopMode { NONE, SINGLE, PLAYLIST }
