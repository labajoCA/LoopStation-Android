package com.loopstation.features.playlists.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.loopstation.features.playlists.presenter.PlaylistPresenter
import com.loopstation.features.playlists.presenter.PlaylistUIState
import com.loopstation.shared.audio.AudioPlayerService
import com.loopstation.shared.data.Playlist
import com.loopstation.shared.data.Song

@Composable
fun PlaylistDetailScreen(
    playlistId: Long,
    presenter: PlaylistPresenter,
    audioPlayerService: AudioPlayerService,
    onBack: () -> Unit
) {
    val uiState by presenter.uiState.collectAsState()

    LaunchedEffect(playlistId) {
        presenter.getPlaylistDetail(playlistId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack, 
                    contentDescription = "Back", 
                    tint = Color.White
                )
            }
            
            Text(
                text = "Playlist",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            
            Spacer(modifier = Modifier.width(48.dp))
        }

        when (val state = uiState) {
            is PlaylistUIState.PlaylistDetail -> {
                PlaylistDetailContent(
                    playlist = state.playlist,
                    onPlaySong = { song -> 
                        audioPlayerService.playSong(song, state.playlist.songs, state.playlist.id) 
                    },
                    onRemoveSong = { songId ->
                        presenter.removeSongFromPlaylist(playlistId, songId)
                    },
                    onToggleLoop = {
                        presenter.toggleLoopState(playlistId, !state.playlist.loopEnabled)
                    }
                )
            }
            PlaylistUIState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFFDC2626))
                }
            }
            is PlaylistUIState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = state.message, 
                        color = Color(0xFFDC2626), 
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            else -> {}
        }
    }
}

@Composable
private fun PlaylistDetailContent(
    playlist: Playlist,
    onPlaySong: (Song) -> Unit,
    onRemoveSong: (Long) -> Unit,
    onToggleLoop: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(bottom = 8.dp)) {
                Text(
                    text = playlist.name,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )

                Text(
                    text = "${playlist.songs.size} tracks",
                    fontSize = 16.sp,
                    color = Color(0xFFDC2626), // Highlight count in Red
                    fontWeight = FontWeight.Bold
                )
            }
        }

        item {
            // Loop toggle card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onToggleLoop() },
                color = Color(0xFF0A0A0A), // Very deep black
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFDC2626).copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Loop, 
                            contentDescription = null, 
                            tint = if (playlist.loopEnabled) Color(0xFFDC2626) else Color.White.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Auto-Loop Playlist", 
                            fontWeight = FontWeight.Bold,
                            color = if (playlist.loopEnabled) Color.White else Color.White.copy(alpha = 0.5f)
                        )
                    }
                    Switch(
                        checked = playlist.loopEnabled,
                        onCheckedChange = { onToggleLoop() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFFDC2626),
                            uncheckedThumbColor = Color.DarkGray,
                            uncheckedTrackColor = Color(0xFF1A1A1A),
                            uncheckedBorderColor = Color.Transparent
                        )
                    )
                }
            }
        }

        items(playlist.songs) { song ->
            SongListItem(
                song = song,
                onClick = { onPlaySong(song) },
                onRemove = { onRemoveSong(song.id) }
            )
        }
        
        item {
            Spacer(modifier = Modifier.height(100.dp)) // Space for global mini player
        }
    }
}

@Composable
fun SongListItem(
    song: Song,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier.padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Mini cover or Icon
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF0A0A0A))
                    .border(1.dp, Color(0xFFDC2626).copy(alpha = 0.2f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (song.coverImageUrl != null) {
                    AsyncImage(
                        model = song.coverImageUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.MusicNote, 
                        contentDescription = null, 
                        tint = Color(0xFFDC2626).copy(alpha = 0.6f),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = song.artist,
                    fontSize = 14.sp,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Filled.RemoveCircleOutline,
                    contentDescription = "Remove",
                    tint = Color(0xFFDC2626),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
