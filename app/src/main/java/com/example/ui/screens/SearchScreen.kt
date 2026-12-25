package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.Song
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
  songs: List<Song>,
  favorites: List<String>,
  onSongClick: (Song) -> Unit,
  onToggleFavorite: (String) -> Unit
) {
  var searchQuery by remember { mutableStateOf("") }

  val filteredSongs = remember(searchQuery, songs) {
    if (searchQuery.isBlank()) {
      songs
    } else {
      songs.filter {
        it.title.contains(searchQuery, ignoreCase = true) ||
          it.artistName.contains(searchQuery, ignoreCase = true) ||
          it.genre.contains(searchQuery, ignoreCase = true) ||
          it.language.contains(searchQuery, ignoreCase = true)
      }
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MuseqBackground)
      .padding(16.dp)
  ) {
    Spacer(modifier = Modifier.height(16.dp))
    OutlinedTextField(
      value = searchQuery,
      onValueChange = { searchQuery = it },
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(16.dp),
      placeholder = { Text("Search songs, artists, genres...", color = MuseqTextSecondary) },
      leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = MuseqPurple) },
      colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MuseqPurple,
        unfocusedBorderColor = MuseqCardBg,
        focusedContainerColor = MuseqCardBg,
        unfocusedContainerColor = MuseqCardBg,
        focusedTextColor = MuseqTextPrimary,
        unfocusedTextColor = MuseqTextPrimary
      ),
      singleLine = true
    )

    Spacer(modifier = Modifier.height(20.dp))

    Text(
      text = if (searchQuery.isBlank()) "All Available Music" else "Search Results",
      style = MaterialTheme.typography.titleMedium,
      color = MuseqTextPrimary,
      fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
    )

    Spacer(modifier = Modifier.height(12.dp))

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      items(filteredSongs) { song ->
        SongRowItem(
          song = song,
          isFavorite = favorites.contains(song.id),
          onClick = { onSongClick(song) },
          onFavoriteClick = { onToggleFavorite(song.id) }
        )
      }
      item {
        Spacer(modifier = Modifier.height(80.dp))
      }
    }
  }
}
