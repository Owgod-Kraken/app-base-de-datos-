package com.example.mediaplayer.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.mediaplayer.data.model.MediaFile
import com.example.mediaplayer.data.model.MediaType
import com.example.mediaplayer.data.repository.MediaRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class PlaybackState(
    val currentMedia: MediaFile? = null,
    val isPlaying: Boolean = false,
    val currentPosition: Long = 0,
    val duration: Long = 0,
    val isVideoMode: Boolean = false
)

class MediaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MediaRepository(application)

    private val _audioFiles = MutableStateFlow<List<MediaFile>>(emptyList())
    val audioFiles: StateFlow<List<MediaFile>> = _audioFiles.asStateFlow()

    private val _videoFiles = MutableStateFlow<List<MediaFile>>(emptyList())
    val videoFiles: StateFlow<List<MediaFile>> = _videoFiles.asStateFlow()

    private val _playbackState = MutableStateFlow(PlaybackState())
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private var _allAudioFiles: List<MediaFile> = emptyList()
    private var _allVideoFiles: List<MediaFile> = emptyList()

    val player: ExoPlayer = ExoPlayer.Builder(application).build()

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _playbackState.value = _playbackState.value.copy(isPlaying = isPlaying)
        }

        override fun onPlaybackStateChanged(state: Int) {
            if (state == Player.STATE_READY) {
                _playbackState.value = _playbackState.value.copy(
                    duration = player.duration.coerceAtLeast(0)
                )
            }
        }
    }

    init {
        player.addListener(playerListener)
        startPositionUpdater()
    }

    fun loadMedia() {
        viewModelScope.launch {
            _isLoading.value = true
            _allAudioFiles = repository.getAudioFiles()
            _allVideoFiles = repository.getVideoFiles()
            _audioFiles.value = _allAudioFiles
            _videoFiles.value = _allVideoFiles
            _isLoading.value = false
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        if (query.isBlank()) {
            _audioFiles.value = _allAudioFiles
            _videoFiles.value = _allVideoFiles
        } else {
            val lowerQuery = query.lowercase()
            _audioFiles.value = _allAudioFiles.filter {
                it.title.lowercase().contains(lowerQuery) ||
                        it.artist.lowercase().contains(lowerQuery)
            }
            _videoFiles.value = _allVideoFiles.filter {
                it.title.lowercase().contains(lowerQuery)
            }
        }
    }

    fun playMedia(mediaFile: MediaFile) {
        val mediaItem = MediaItem.fromUri(mediaFile.uri)
        player.setMediaItem(mediaItem)
        player.prepare()
        player.play()

        _playbackState.value = PlaybackState(
            currentMedia = mediaFile,
            isPlaying = true,
            isVideoMode = mediaFile.mediaType == MediaType.VIDEO
        )
    }

    fun playMediaFromUri(uri: Uri, title: String) {
        val mediaFile = MediaFile(
            id = 0,
            title = title,
            artist = "",
            duration = 0,
            size = 0,
            uri = uri,
            mediaType = MediaType.VIDEO
        )
        playMedia(mediaFile)
    }

    fun togglePlayPause() {
        if (player.isPlaying) {
            player.pause()
        } else {
            player.play()
        }
    }

    fun seekTo(position: Long) {
        player.seekTo(position)
        _playbackState.value = _playbackState.value.copy(currentPosition = position)
    }

    fun seekForward() {
        val duration = _playbackState.value.duration
        if (duration <= 0) return
        val newPosition = (player.currentPosition + 10_000).coerceAtMost(duration)
        seekTo(newPosition)
    }

    fun seekBackward() {
        val newPosition = (player.currentPosition - 10_000).coerceAtLeast(0)
        seekTo(newPosition)
    }

    fun stopPlayback() {
        player.stop()
        player.clearMediaItems()
        _playbackState.value = PlaybackState()
    }

    private fun startPositionUpdater() {
        viewModelScope.launch {
            while (isActive) {
                if (player.isPlaying) {
                    _playbackState.value = _playbackState.value.copy(
                        currentPosition = player.currentPosition.coerceAtLeast(0)
                    )
                }
                delay(500)
            }
        }
    }

    override fun onCleared() {
        player.removeListener(playerListener)
        player.release()
        super.onCleared()
    }
}
