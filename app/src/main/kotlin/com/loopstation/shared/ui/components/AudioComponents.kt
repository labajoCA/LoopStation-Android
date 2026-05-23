package com.loopstation.shared.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MiniPlayer(
    title: String,
    artist: String,
    currentTime: Int = 0,
    duration: Int = 0,
    isPlaying: Boolean = false,
    isLoading: Boolean = false,
    onPlayPause: () -> Unit = {},
    onNext: () -> Unit = {},
    onPrevious: () -> Unit = {},
    onClose: () -> Unit = {},
    isLooping: Boolean = false,
    onToggleLoop: () -> Unit = {},
    volume: Int = 100,
    onVolumeChange: (Int) -> Unit = {},
    isShuffleEnabled: Boolean = false,
    onToggleShuffle: () -> Unit = {}
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        color = Color.White,
        shape = RoundedCornerShape(12.dp),
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Song info
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 12.sp,
                        maxLines = 1,
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = artist,
                        fontSize = 10.sp,
                        color = Color.Gray,
                        maxLines = 1
                    )
                }
                Text(
                    text = "${formatTime(currentTime)} / ${formatTime(duration)}",
                    fontSize = 10.sp,
                    color = Color.Gray
                )
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = "Close",
                        modifier = Modifier.size(16.dp),
                        tint = Color.Gray
                    )
                }
            }

            // Progress bar
            LinearProgressIndicator(
                progress = if (duration > 0) currentTime.toFloat() / duration else 0f,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp),
                color = Color(0xFF16A34A),
                trackColor = Color.LightGray
            )

            // Volume control slider
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    Icons.Filled.VolumeDown,
                    contentDescription = "Volume Down",
                    modifier = Modifier.size(16.dp),
                    tint = Color.Gray
                )
                Slider(
                    value = volume.toFloat(),
                    onValueChange = { onVolumeChange(it.toInt()) },
                    valueRange = 0f..100f,
                    modifier = Modifier
                        .weight(1f)
                        .height(24.dp)
                )
                Icon(
                    Icons.Filled.VolumeUp,
                    contentDescription = "Volume Up",
                    modifier = Modifier.size(16.dp),
                    tint = Color.Gray
                )
                Text(
                    text = "$volume%",
                    fontSize = 10.sp,
                    color = Color.Gray,
                    modifier = Modifier.width(30.dp)
                )
            }

            // Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onPrevious,
                    enabled = !isLoading,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Filled.SkipPrevious,
                        contentDescription = "Previous",
                        modifier = Modifier.size(18.dp)
                    )
                }

                IconButton(
                    onClick = onPlayPause,
                    enabled = !isLoading,
                    modifier = Modifier
                        .size(32.dp)
                        .background(
                            if (isPlaying) Color(0xFFDC2626) else Color(0xFF16A34A),
                            RoundedCornerShape(4.dp)
                        )
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    } else {
                        Icon(
                            if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            modifier = Modifier.size(16.dp),
                            tint = Color.White
                        )
                    }
                }

                IconButton(
                    onClick = onNext,
                    enabled = !isLoading,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Filled.SkipNext,
                        contentDescription = "Next",
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))
                
                // Shuffle button
                IconButton(
                    onClick = onToggleShuffle,
                    modifier = Modifier
                        .size(32.dp)
                        .background(
                            if (isShuffleEnabled) Color(0xFF16A34A) else Color.LightGray,
                            RoundedCornerShape(4.dp)
                        )
                ) {
                    Icon(
                        Icons.Filled.Shuffle,
                        contentDescription = "Shuffle",
                        modifier = Modifier.size(16.dp),
                        tint = if (isShuffleEnabled) Color.White else Color.Gray
                    )
                }

                IconButton(
                    onClick = onToggleLoop,
                    modifier = Modifier
                        .size(32.dp)
                        .background(
                            if (isLooping) Color(0xFF16A34A) else Color.LightGray,
                            RoundedCornerShape(4.dp)
                        )
                ) {
                    Icon(
                        Icons.Filled.Repeat,
                        contentDescription = "Loop",
                        modifier = Modifier.size(16.dp),
                        tint = if (isLooping) Color.White else Color.Gray
                    )
                }
            }
        }
    }
}

@Composable
fun PlaybackControlsRow(
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    onNext: () -> Unit = {},
    onPrevious: () -> Unit = {},
    canShow: Boolean = true
) {
    if (!canShow) return

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onPrevious,
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                Icons.Filled.SkipPrevious,
                contentDescription = "Previous",
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Button(
            onClick = onPlayPause,
            modifier = Modifier
                .size(48.dp),
                colors = ButtonDefaults.buttonColors(
                containerColor = if (isPlaying) Color(0xFFDC2626) else Color(0xFF16A34A)
            ),
            shape = RoundedCornerShape(24.dp),
            contentPadding = PaddingValues(0.dp)
        ) {
            Icon(
                if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                contentDescription = if (isPlaying) "Pause" else "Play",
                modifier = Modifier.size(24.dp),
                tint = Color.White
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        IconButton(
            onClick = onNext,
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                Icons.Filled.SkipNext,
                contentDescription = "Next",
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

fun formatTime(seconds: Int): String {
    val minutes = seconds / 60
    val secs = seconds % 60
    return String.format("%02d:%02d", minutes, secs)
}

