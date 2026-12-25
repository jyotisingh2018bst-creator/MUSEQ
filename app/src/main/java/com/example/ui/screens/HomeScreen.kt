package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.Song
import com.example.ui.theme.*
import java.util.Calendar

@Composable
fun HomeScreen(
  songs: List<Song>,
  favorites: List<String>,
  onSongClick: (Song) -> Unit,
  onToggleFavorite: (String) -> Unit,
  onCategoryClick: (String) -> Unit,
  userName: String
) {
  val greeting = remember {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    when {
      hour < 12 -> "Good Morning"
      hour < 17 -> "Good Afternoon"
      else -> "Good Evening"
    }
  }

  val categories = listOf(
    "Bollywood", "Punjabi", "English", "Romantic",
    "Classical", "Lo-fi", "Party", "Devotional", "Trending"
  )

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(MuseqBackground)
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(20.dp)
  ) {
    item {
      Spacer(modifier = Modifier.height(16.dp))
      Text(
        text = "$greeting, ${userName.ifBlank { "Music Lover" }}",
        style = MaterialTheme.typography.headlineMedium,
        color = MuseqTextPrimary,
        fontWeight = FontWeight.Bold
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = "Every Beat. Every Mood.",
        style = MaterialTheme.typography.bodyMedium,
        color = MuseqPurple
      )
    }

    // Quick Access Grid
    item {
      Text(
        text = "Quick Access",
        style = MaterialTheme.typography.titleMedium,
        color = MuseqTextPrimary,
        fontWeight = FontWeight.Bold
      )
      Spacer(modifier = Modifier.height(12.dp))
      val quickSongs = songs.take(4)
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        quickSongs.chunked(2).forEach { rowSongs ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            rowSongs.forEach { song ->
              Surface(
                modifier = Modifier
                  .weight(1f)
                  .height(64.dp)
                  .clickable { onSongClick(song) },
                shape = RoundedCornerShape(12.dp),
                color = MuseqCardBg
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  AsyncImage(
                    model = song.coverUrl,
                    contentDescription = song.title,
                    modifier = Modifier
                      .size(64.dp)
                      .clip(RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp)),
                    contentScale = ContentScale.Crop
                  )
                  Spacer(modifier = Modifier.width(12.dp))
                  Text(
                    text = song.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MuseqTextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                  )
                }
              }
            }
            if (rowSongs.size == 1) {
              Spacer(modifier = Modifier.weight(1f))
            }
          }
        }
      }
    }

    // Categories Horizontal Scroll
    item {
      Text(
        text = "Moods & Genres",
        style = MaterialTheme.typography.titleMedium,
        color = MuseqTextPrimary,
        fontWeight = FontWeight.Bold
      )
      Spacer(modifier = Modifier.height(12.dp))
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        categories.forEach { cat ->
          Surface(
            modifier = Modifier.clickable { onCategoryClick(cat) },
            shape = RoundedCornerShape(20.dp),
            color = MuseqCardBg,
            tonalElevation = 4.dp
          ) {
            Text(
              text = cat,
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
              style = MaterialTheme.typography.bodyMedium,
              color = MuseqTextPrimary,
              fontWeight = FontWeight.Medium
            )
          }
        }
      }
    }

    // Trending Now Recommendations
    item {
      Text(
        text = "Trending Now",
        style = MaterialTheme.typography.titleMedium,
        color = MuseqTextPrimary,
        fontWeight = FontWeight.Bold
      )
      Spacer(modifier = Modifier.height(12.dp))
    }

    items(songs.filter { it.isTrending }) { song ->
      SongRowItem(
        song = song,
        isFavorite = favorites.contains(song.id),
        onClick = { onSongClick(song) },
        onFavoriteClick = { onToggleFavorite(song.id) }
      )
      Spacer(modifier = Modifier.height(8.dp))
    }

    item {
      Spacer(modifier = Modifier.height(80.dp)) // Padding for bottom player
    }
  }
}

@Composable
fun SongRowItem(
  song: Song,
  isFavorite: Boolean,
  onClick: () -> Unit,
  onFavoriteClick: () -> Unit
) {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onClick() },
    shape = RoundedCornerShape(12.dp),
    color = MuseqCardBg
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(10.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      AsyncImage(
        model = song.coverUrl,
        contentDescription = song.title,
        modifier = Modifier
          .size(52.dp)
          .clip(RoundedCornerShape(8.dp)),
        contentScale = ContentScale.Crop
      )
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = song.title,
          style = MaterialTheme.typography.bodyMedium,
          color = MuseqTextPrimary,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = "${song.artistName} • ${song.albumName}",
          style = MaterialTheme.typography.bodySmall,
          color = MuseqTextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
      IconButton(onClick = onFavoriteClick) {
        Icon(
          imageVector = Icons.Default.Favorite,
          contentDescription = "Favorite",
          tint = if (isFavorite) MuseqMagenta else MuseqTextSecondary
        )
      }
    }
  }
}
