package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.Song
import com.example.ui.theme.MuseqCardBg
import com.example.ui.theme.MuseqPurple
import com.example.ui.theme.MuseqTextPrimary
import com.example.ui.theme.MuseqTextSecondary

@Composable
fun MiniPlayer(
  currentSong: Song?,
  isPlaying: Boolean,
  onPlayPause: () -> Unit,
  onNext: () -> Unit,
  onClick: () -> Unit
) {
  if (currentSong == null) return

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .height(64.dp)
      .padding(horizontal = 8.dp, vertical = 4.dp)
      .clickable { onClick() },
    shape = RoundedCornerShape(16.dp),
    color = MuseqCardBg,
    tonalElevation = 8.dp
  ) {
    Row(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      // Album Art
      AsyncImage(
        model = currentSong.coverUrl,
        contentDescription = currentSong.title,
        modifier = Modifier
          .size(48.dp)
          .clip(RoundedCornerShape(8.dp)),
        contentScale = ContentScale.Crop
      )

      Spacer(modifier = Modifier.width(12.dp))

      // Title & Artist
      Column(
        modifier = Modifier.weight(1f)
      ) {
        Text(
          text = currentSong.title,
          style = MaterialTheme.typography.bodyMedium,
          color = MuseqTextPrimary,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = currentSong.artistName,
          style = MaterialTheme.typography.bodySmall,
          color = MuseqTextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }

      // Controls
      IconButton(onClick = onPlayPause) {
        Icon(
          imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
          contentDescription = "Play/Pause",
          tint = MuseqPurple
        )
      }

      IconButton(onClick = onNext) {
        Icon(
          imageVector = Icons.Default.SkipNext,
          contentDescription = "Next",
          tint = MuseqTextPrimary
        )
      }
    }
  }
}
