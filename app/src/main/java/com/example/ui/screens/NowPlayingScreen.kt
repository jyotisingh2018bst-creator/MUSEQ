package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.Song
import com.example.player.RepeatMode
import com.example.ui.theme.*

@Composable
fun NowPlayingScreen(
  currentSong: Song?,
  isPlaying: Boolean,
  currentPosition: Int,
  duration: Int,
  isFavorite: Boolean,
  repeatMode: RepeatMode,
  isShuffle: Boolean,
  onPlayPause: () -> Unit,
  onNext: () -> Unit,
  onPrevious: () -> Unit,
  onSeek: (Int) -> Unit,
  onToggleFavorite: () -> Unit,
  onToggleRepeat: () -> Unit,
  onToggleShuffle: () -> Unit,
  onBack: () -> Unit
) {
  val backgroundBrush = Brush.verticalGradient(
    colors = listOf(MuseqSecondaryBg, MuseqBackground)
  )

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(backgroundBrush)
      .padding(24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween
  ) {
    // Top Bar
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      IconButton(onClick = onBack) {
        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Back", tint = MuseqTextPrimary)
      }
      Text(
        text = "NOW PLAYING",
        style = MaterialTheme.typography.labelMedium,
        color = MuseqTextSecondary,
        letterSpacing = 2.sp
      )
      IconButton(onClick = onToggleFavorite) {
        Icon(
          imageVector = Icons.Default.Favorite,
          contentDescription = "Favorite",
          tint = if (isFavorite) MuseqMagenta else MuseqTextSecondary
        )
      }
    }

    if (currentSong == null) {
      Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
        Text("No song playing", color = MuseqTextSecondary)
      }
      return
    }

    // Album Artwork
    Spacer(modifier = Modifier.height(16.dp))
    AsyncImage(
      model = currentSong.coverUrl,
      contentDescription = currentSong.title,
      modifier = Modifier
        .size(300.dp)
        .clip(RoundedCornerShape(24.dp)),
      contentScale = ContentScale.Crop
    )

    Spacer(modifier = Modifier.height(24.dp))

    // Title & Artist
    Column(
      modifier = Modifier.fillMaxWidth(),
      horizontalAlignment = Alignment.Start
    ) {
      Text(
        text = currentSong.title,
        style = MaterialTheme.typography.headlineSmall,
        color = MuseqTextPrimary,
        fontWeight = FontWeight.Bold
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = currentSong.artistName,
        style = MaterialTheme.typography.bodyLarge,
        color = MuseqTextSecondary
      )
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Progress Bar
    Column(modifier = Modifier.fillMaxWidth()) {
      Slider(
        value = if (duration > 0) currentPosition.toFloat() / duration.toFloat() else 0f,
        onValueChange = { fraction ->
          onSeek((fraction * duration).toInt())
        },
        colors = SliderDefaults.colors(
          thumbColor = MuseqPurple,
          activeTrackColor = MuseqPurple,
          inactiveTrackColor = MuseqCardBg
        )
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Text(text = formatTime(currentPosition), style = MaterialTheme.typography.bodySmall, color = MuseqTextSecondary)
        Text(text = formatTime(duration), style = MaterialTheme.typography.bodySmall, color = MuseqTextSecondary)
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Controls
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically
    ) {
      IconButton(onClick = onToggleShuffle) {
        Icon(
          imageVector = Icons.Default.Shuffle,
          contentDescription = "Shuffle",
          tint = if (isShuffle) MuseqPurple else MuseqTextSecondary
        )
      }

      IconButton(onClick = onPrevious, modifier = Modifier.size(48.dp)) {
        Icon(Icons.Default.SkipPrevious, contentDescription = "Previous", tint = MuseqTextPrimary, modifier = Modifier.size(36.dp))
      }

      Surface(
        modifier = Modifier.size(72.dp),
        shape = CircleShape,
        color = MuseqPurple
      ) {
        IconButton(onClick = onPlayPause, modifier = Modifier.fillMaxSize()) {
          Icon(
            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
            contentDescription = "Play/Pause",
            tint = MuseqTextPrimary,
            modifier = Modifier.size(40.dp)
          )
        }
      }

      IconButton(onClick = onNext, modifier = Modifier.size(48.dp)) {
        Icon(Icons.Default.SkipNext, contentDescription = "Next", tint = MuseqTextPrimary, modifier = Modifier.size(36.dp))
      }

      IconButton(onClick = onToggleRepeat) {
        Icon(
          imageVector = when (repeatMode) {
            RepeatMode.ONE -> Icons.Default.RepeatOne
            else -> Icons.Default.Repeat
          },
          contentDescription = "Repeat",
          tint = if (repeatMode != RepeatMode.OFF) MuseqPurple else MuseqTextSecondary
        )
      }
    }

    Spacer(modifier = Modifier.height(16.dp))
  }
}

private fun formatTime(ms: Int): String {
  val seconds = (ms / 1000) % 60
  val minutes = (ms / (1000 * 60)) % 60
  return String.format("%d:%02d", minutes, seconds)
}
