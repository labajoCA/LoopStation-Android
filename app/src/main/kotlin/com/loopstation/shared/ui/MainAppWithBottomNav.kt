package com.loopstation.shared.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.loopstation.features.auth.presenter.AuthPresenter
import com.loopstation.features.playlists.presenter.PlaylistPresenter
import com.loopstation.features.playlists.view.DashboardScreen
import com.loopstation.features.profile.presenter.UserPresenter
import com.loopstation.features.profile.view.ProfileScreen
import com.loopstation.features.songs.presenter.SongPresenter
import com.loopstation.features.songs.view.SongLibraryScreen
import com.loopstation.shared.audio.AudioPlayerService
import com.loopstation.shared.data.Song

sealed class MainTab(val label: String, val icon: ImageVector) {
    object Dashboard : MainTab("Dashboard", Icons.Filled.Home)
    object Library : MainTab("Library", Icons.Filled.LibraryMusic)
    object Profile : MainTab("Profile", Icons.Filled.Person)

    companion object {
        fun values() = listOf(Dashboard, Library, Profile)
    }
}

@Composable
fun MainAppWithBottomNav(
    navController: NavHostController,
    authPresenter: AuthPresenter,
    playlistPresenter: PlaylistPresenter,
    songPresenter: SongPresenter,
    userPresenter: UserPresenter,
    audioPlayerService: AudioPlayerService,
    context: android.content.Context
) {
    var currentTab by remember { mutableStateOf<MainTab>(MainTab.Dashboard) }
    val currentSong by audioPlayerService.currentSong.collectAsState()
    val isPlaying by audioPlayerService.isPlaying.collectAsState()
    val librarySongs by songPresenter.filteredSongs.collectAsState()

    Scaffold(
        containerColor = Color.Black,
        bottomBar = {
            Column {
                // Global Mini Player
                AnimatedVisibility(
                    visible = currentSong != null,
                    enter = slideInVertically(initialOffsetY = { it }),
                    exit = slideOutVertically(targetOffsetY = { it })
                ) {
                    MiniPlayer(
                        song = currentSong,
                        isPlaying = isPlaying,
                        onPlayPauseToggle = {
                            if (isPlaying) audioPlayerService.pause() else audioPlayerService.play()
                        },
                        onNext = { audioPlayerService.next() },
                        onPrevious = { audioPlayerService.previous() },
                        onClose = { audioPlayerService.stop() }
                    )
                }

                // Bottom Navigation
                NavigationBar(
                    containerColor = Color(0xFF121212),
                    contentColor = Color.White,
                    tonalElevation = 0.dp
                ) {
                    MainTab.values().forEach { tab ->
                        val selected = currentTab::class == tab::class
                        NavigationBarItem(
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            selected = selected,
                            onClick = { currentTab = tab },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.White,
                                selectedTextColor = Color(0xFFDC2626),
                                unselectedIconColor = Color.Gray,
                                unselectedTextColor = Color.Gray,
                                indicatorColor = Color(0xFFDC2626)
                            )
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (currentTab) {
                is MainTab.Dashboard -> {
                    DashboardScreen(
                        presenter = playlistPresenter,
                        audioPlayerService = audioPlayerService,
                        onPlaylistClick = { playlistId ->
                            navController.navigate("playlist/$playlistId")
                        },
                        onLogout = {
                            authPresenter.logout()
                            navController.navigate("auth") {
                                popUpTo("main") { inclusive = true }
                            }
                        },
                        context = context
                    )
                }
                is MainTab.Library -> {
                    SongLibraryScreen(
                        presenter = songPresenter,
                        playlistPresenter = playlistPresenter,
                        currentPlayingSongId = currentSong?.id,
                        onBack = { currentTab = MainTab.Dashboard },
                        onSongSelect = { song ->
                            // Play from library clears the active playlist ID
                            audioPlayerService.playSong(song, librarySongs, playlistId = null)
                        }
                    )
                }
                is MainTab.Profile -> {
                    ProfileScreen(
                        presenter = userPresenter,
                        onLogout = {
                            authPresenter.logout()
                            navController.navigate("auth") {
                                popUpTo("main") { inclusive = true }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun MiniPlayer(
    song: Song?,
    isPlaying: Boolean,
    onPlayPauseToggle: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onClose: () -> Unit
) {
    if (song == null) return

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        color = Color(0xFF1E1E1E),
        shape = RoundedCornerShape(12.dp),
        tonalElevation = 8.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFDC2626).copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Album Art
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.DarkGray),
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
                    Icon(Icons.Filled.MusicNote, contentDescription = null, tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = Color.White
                )
                Text(
                    text = song.artist,
                    fontSize = 12.sp,
                    color = Color.LightGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onPrevious) {
                    Icon(Icons.Filled.SkipPrevious, contentDescription = "Previous", modifier = Modifier.size(24.dp), tint = Color.White)
                }
                
                IconButton(onClick = onPlayPauseToggle) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                        tint = Color(0xFFDC2626)
                    )
                }

                IconButton(onClick = onNext) {
                    Icon(Icons.Filled.SkipNext, contentDescription = "Next", modifier = Modifier.size(24.dp), tint = Color.White)
                }

                Spacer(modifier = Modifier.width(4.dp))
                
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", modifier = Modifier.size(20.dp), tint = Color.Gray)
                }
            }
        }
    }
}
