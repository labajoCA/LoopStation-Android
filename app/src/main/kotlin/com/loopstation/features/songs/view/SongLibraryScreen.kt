package com.loopstation.features.songs.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.VolumeUp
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
import com.loopstation.features.songs.presenter.SongPresenter
import com.loopstation.features.songs.presenter.SongUIState
import com.loopstation.shared.data.Song
import kotlinx.coroutines.launch

@Composable
fun SongLibraryScreen(
    presenter: SongPresenter,
    playlistPresenter: PlaylistPresenter,
    currentPlayingSongId: Long?,
    onBack: () -> Unit,
    onSongSelect: (Song) -> Unit
) {
    val uiState by presenter.uiState.collectAsState()
    val playlistUiState by playlistPresenter.uiState.collectAsState()
    val songs by presenter.filteredSongs.collectAsState()
    val searchQuery by presenter.searchQuery.collectAsState()
    val playlists by playlistPresenter.playlists.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var selectedSongForPlaylist by remember { mutableStateOf<Song?>(null) }

    LaunchedEffect(Unit) {
        presenter.loadSongs()
        playlistPresenter.loadPlaylists()
    }

    // Listen for Playlist feedback (Success/Error)
    LaunchedEffect(playlistUiState) {
        when (val state = playlistUiState) {
            is PlaylistUIState.Success -> {
                scope.launch {
                    snackbarHostState.showSnackbar(state.message)
                    playlistPresenter.clearUIState()
                }
            }
            is PlaylistUIState.Error -> {
                scope.launch {
                    snackbarHostState.showSnackbar(state.message)
                    playlistPresenter.clearUIState()
                }
            }
            else -> {}
        }
    }

    Scaffold(
        containerColor = Color.Black,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    containerColor = Color(0xFF1E1E1E),
                    contentColor = Color.White,
                    actionColor = Color(0xFFDC2626),
                    snackbarData = data
                )
            }
        },
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }

                Text(
                    text = "Song Library",
                    fontSize = 20.sp,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.width(48.dp))
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Search field
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { presenter.setSearchQuery(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search", tint = Color.Gray) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { presenter.clearSearch() }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear", tint = Color.Gray)
                        }
                    }
                },
                placeholder = { Text("Search songs...", color = Color.Gray) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color(0xFFDC2626),
                    unfocusedBorderColor = Color.DarkGray,
                    cursorColor = Color(0xFFDC2626)
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            when (val state = uiState) {
                is SongUIState.SongsLoaded, SongUIState.Idle -> {
                    if (songs.isEmpty() && state is SongUIState.SongsLoaded) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No songs found", color = Color.Gray)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(songs) { song ->
                                SongLibraryItem(
                                    song = song,
                                    isCurrentlyPlaying = song.id == currentPlayingSongId,
                                    onClick = { onSongSelect(song) },
                                    onAddClick = { selectedSongForPlaylist = song }
                                )
                            }
                        }
                    }
                }
                SongUIState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFFDC2626))
                    }
                }
                is SongUIState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(state.message, color = Color(0xFFDC2626), textAlign = TextAlign.Center)
                            Button(
                                onClick = { presenter.loadSongs() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                                modifier = Modifier.padding(top = 16.dp)
                            ) {
                                Text("Retry", color = Color.White)
                            }
                        }
                    }
                }
                else -> {}
            }
        }

        // Playlist Selection Dialog
        if (selectedSongForPlaylist != null) {
            AlertDialog(
                onDismissRequest = { selectedSongForPlaylist = null },
                containerColor = Color(0xFF121212),
                title = { Text("Add to Playlist", color = Color.White, fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 300.dp)
                    ) {
                        if (playlists.isEmpty()) {
                            Text("No playlists found.\nCreate one in the Dashboard.", color = Color.Gray, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        } else {
                            LazyColumn {
                                items(playlists) { playlist ->
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                selectedSongForPlaylist?.let { song ->
                                                    playlistPresenter.addSongToPlaylist(playlist.id, song.id)
                                                }
                                                selectedSongForPlaylist = null
                                            },
                                        color = Color.Transparent
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(vertical = 16.dp, horizontal = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.PlaylistAdd, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(20.dp))
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(
                                                text = playlist.name,
                                                color = Color.White,
                                                style = MaterialTheme.typography.bodyLarge
                                            )
                                        }
                                    }
                                    HorizontalDivider(color = Color(0xFF1E1E1E))
                                }
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { selectedSongForPlaylist = null }) {
                        Text("Cancel", color = Color.Gray)
                    }
                }
            )
        }
    }
}

@Composable
private fun SongLibraryItem(
    song: Song,
    isCurrentlyPlaying: Boolean,
    onClick: () -> Unit,
    onAddClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier.padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF1E1E1E))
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
                        Icons.Filled.MusicNote, 
                        contentDescription = null, 
                        modifier = Modifier.align(Alignment.Center),
                        tint = if (isCurrentlyPlaying) Color(0xFFDC2626) else Color.Gray
                    )
                }
                
                if (isCurrentlyPlaying) {
                    Box(
                        modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.4f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isCurrentlyPlaying) Color(0xFFDC2626) else Color.White,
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

            Text(
                text = "${song.duration / 60}:${(song.duration % 60).toString().padStart(2, '0')}",
                fontSize = 13.sp,
                color = Color.Gray,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            IconButton(onClick = onAddClick) {
                Icon(
                    Icons.AutoMirrored.Filled.PlaylistAdd,
                    contentDescription = "Add to playlist",
                    tint = if (isCurrentlyPlaying) Color(0xFFDC2626) else Color.White
                )
            }
        }
    }
}
