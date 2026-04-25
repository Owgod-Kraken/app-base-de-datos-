package com.example.mediaplayer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mediaplayer.data.model.MediaType
import com.example.mediaplayer.ui.components.MiniPlayer
import com.example.mediaplayer.ui.components.PermissionHandler
import com.example.mediaplayer.ui.navigation.Routes
import com.example.mediaplayer.ui.screens.AudioPlayerScreen
import com.example.mediaplayer.ui.screens.HomeScreen
import com.example.mediaplayer.ui.screens.VideoPlayerScreen
import com.example.mediaplayer.ui.theme.MediaPlayerTheme
import com.example.mediaplayer.viewmodel.MediaViewModel

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: MediaViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        viewModel = ViewModelProvider(this)[MediaViewModel::class.java]

        setContent {
            MediaPlayerTheme {
                PermissionHandler {
                    LaunchedEffect(Unit) {
                        viewModel.loadMedia()
                    }
                    MediaPlayerContent(viewModel)
                }
            }
        }
    }
}

@Composable
private fun MediaPlayerContent(viewModel: MediaViewModel) {
    val navController = rememberNavController()
    val audioFiles by viewModel.audioFiles.collectAsState()
    val videoFiles by viewModel.videoFiles.collectAsState()
    val playbackState by viewModel.playbackState.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    var currentRoute by remember { mutableStateOf(Routes.HOME) }

    DisposableEffect(navController) {
        val listener = NavController.OnDestinationChangedListener { _, destination, _ ->
            currentRoute = destination.route ?: Routes.HOME
        }
        navController.addOnDestinationChangedListener(listener)
        onDispose {
            navController.removeOnDestinationChangedListener(listener)
        }
    }

    val showMiniPlayer = playbackState.currentMedia != null &&
            currentRoute == Routes.HOME

    Scaffold(
        bottomBar = {
            if (showMiniPlayer) {
                MiniPlayer(
                    playbackState = playbackState,
                    onPlayPauseClick = { viewModel.togglePlayPause() },
                    onStopClick = { viewModel.stopPlayback() },
                    onClick = {
                        playbackState.currentMedia?.let { media ->
                            if (media.mediaType == MediaType.AUDIO) {
                                navController.navigate(Routes.AUDIO_PLAYER)
                            } else {
                                navController.navigate(Routes.VIDEO_PLAYER)
                            }
                        }
                    }
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            NavHost(
                navController = navController,
                startDestination = Routes.HOME
            ) {
                composable(Routes.HOME) {
                    HomeScreen(
                        audioFiles = audioFiles,
                        videoFiles = videoFiles,
                        isLoading = isLoading,
                        searchQuery = searchQuery,
                        currentMediaId = playbackState.currentMedia?.id,
                        onSearchQueryChange = { viewModel.onSearchQueryChange(it) },
                        onAudioClick = { mediaFile ->
                            viewModel.playMedia(mediaFile)
                            navController.navigate(Routes.AUDIO_PLAYER)
                        },
                        onVideoClick = { mediaFile ->
                            viewModel.playMedia(mediaFile)
                            navController.navigate(Routes.VIDEO_PLAYER)
                        }
                    )
                }

                composable(Routes.AUDIO_PLAYER) {
                    AudioPlayerScreen(
                        playbackState = playbackState,
                        onBackClick = { navController.popBackStack() },
                        onPlayPauseClick = { viewModel.togglePlayPause() },
                        onSeek = { viewModel.seekTo(it) },
                        onForward = { viewModel.seekForward() },
                        onRewind = { viewModel.seekBackward() }
                    )
                }

                composable(Routes.VIDEO_PLAYER) {
                    VideoPlayerScreen(
                        player = viewModel.player,
                        title = playbackState.currentMedia?.title ?: "",
                        isPlaying = playbackState.isPlaying,
                        currentPosition = playbackState.currentPosition,
                        duration = playbackState.duration,
                        onBackClick = { navController.popBackStack() },
                        onPlayPauseClick = { viewModel.togglePlayPause() },
                        onSeek = { viewModel.seekTo(it) },
                        onForward = { viewModel.seekForward() },
                        onRewind = { viewModel.seekBackward() }
                    )
                }
            }
        }
    }
}
