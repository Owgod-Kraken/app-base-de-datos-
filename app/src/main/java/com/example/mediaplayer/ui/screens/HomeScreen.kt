package com.example.mediaplayer.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.mediaplayer.data.model.MediaFile
import com.example.mediaplayer.ui.components.MediaListItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    audioFiles: List<MediaFile>,
    videoFiles: List<MediaFile>,
    isLoading: Boolean,
    searchQuery: String,
    currentMediaId: Long?,
    onSearchQueryChange: (String) -> Unit,
    onAudioClick: (MediaFile) -> Unit,
    onVideoClick: (MediaFile) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showSearch by remember { mutableStateOf(false) }

    val tabs = listOf("Audio", "Video")

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("MediaPlayer") },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ),
            actions = {
                IconButton(onClick = { showSearch = !showSearch }) {
                    Icon(
                        imageVector = if (showSearch) Icons.Default.Close else Icons.Default.Search,
                        contentDescription = if (showSearch) "Cerrar búsqueda" else "Buscar"
                    )
                }
            }
        )

        AnimatedVisibility(visible = showSearch, enter = fadeIn(), exit = fadeOut()) {
            SearchBar(
                query = searchQuery,
                onQueryChange = onSearchQueryChange,
                onSearch = {},
                active = false,
                onActiveChange = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                placeholder = { Text("Buscar por título o artista...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Limpiar")
                        }
                    }
                }
            ) {}
        }

        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title) },
                    icon = {
                        Icon(
                            imageVector = if (index == 0) Icons.Default.AudioFile else Icons.Default.VideoFile,
                            contentDescription = title
                        )
                    }
                )
            }
        }

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            when (selectedTab) {
                0 -> MediaList(
                    files = audioFiles,
                    emptyIcon = Icons.Default.MusicOff,
                    emptyMessage = if (searchQuery.isNotEmpty()) "No se encontraron audios"
                    else "No se encontraron archivos de audio.\nVerifica los permisos de la app.",
                    currentMediaId = currentMediaId,
                    onItemClick = onAudioClick
                )
                1 -> MediaList(
                    files = videoFiles,
                    emptyIcon = Icons.Default.VideocamOff,
                    emptyMessage = if (searchQuery.isNotEmpty()) "No se encontraron videos"
                    else "No se encontraron archivos de video.\nVerifica los permisos de la app.",
                    currentMediaId = currentMediaId,
                    onItemClick = onVideoClick
                )
            }
        }
    }
}

@Composable
private fun MediaList(
    files: List<MediaFile>,
    emptyIcon: androidx.compose.ui.graphics.vector.ImageVector,
    emptyMessage: String,
    currentMediaId: Long?,
    onItemClick: (MediaFile) -> Unit
) {
    if (files.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = emptyIcon,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = emptyMessage,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(items = files, key = { it.id }) { file ->
                MediaListItem(
                    mediaFile = file,
                    isPlaying = file.id == currentMediaId,
                    onClick = { onItemClick(file) }
                )
            }
            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}
