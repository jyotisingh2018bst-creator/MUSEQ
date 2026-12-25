package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.Playlist
import com.example.data.Song
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
  songs: List<Song>,
  favorites: List<String>,
  playlists: List<Playlist>,
  onSongClick: (Song) -> Unit,
  onToggleFavorite: (String) -> Unit,
  onCreatePlaylist: (String, String) -> Unit
) {
  var selectedTab by remember { mutableStateOf(0) }
  var showCreateDialog by remember { mutableStateOf(false) }
  var newPlaylistName by remember { mutableStateOf("") }
  var newPlaylistDesc by remember { mutableStateOf("") }

  val likedSongs = remember(songs, favorites) {
    songs.filter { favorites.contains(it.id) }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MuseqBackground)
      .padding(horizontal = 16.dp)
  ) {
    Spacer(modifier = Modifier.height(16.dp))
    Text(
      text = "My Library",
      style = MaterialTheme.typography.headlineMedium,
      color = MuseqTextPrimary,
      fontWeight = FontWeight.Bold
    )

    Spacer(modifier = Modifier.height(16.dp))

    TabRow(
      selectedTabIndex = selectedTab,
      containerColor = MuseqSecondaryBg,
      contentColor = MuseqPurple
    ) {
      Tab(
        selected = selectedTab == 0,
        onClick = { selectedTab = 0 },
        text = { Text("Liked Songs (${likedSongs.size})") }
      )
      Tab(
        selected = selectedTab == 1,
        onClick = { selectedTab = 1 },
        text = { Text("Playlists (${playlists.size})") }
      )
    }

    Spacer(modifier = Modifier.height(16.dp))

    if (selectedTab == 0) {
      if (likedSongs.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          Text(
            text = "No liked songs yet.\nTap the heart icon on any song to add it here.",
            color = MuseqTextSecondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
          )
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          items(likedSongs) { song ->
            SongRowItem(
              song = song,
              isFavorite = true,
              onClick = { onSongClick(song) },
              onFavoriteClick = { onToggleFavorite(song.id) }
            )
          }
          item { Spacer(modifier = Modifier.height(80.dp)) }
        }
      }
    } else {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
      ) {
        Button(
          onClick = { showCreateDialog = true },
          colors = ButtonDefaults.buttonColors(containerColor = MuseqPurple),
          shape = RoundedCornerShape(12.dp)
        ) {
          Icon(Icons.Default.Add, contentDescription = "Create Playlist")
          Spacer(modifier = Modifier.width(4.dp))
          Text("New Playlist")
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      if (playlists.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          Text(
            text = "No playlists created yet.\nCreate your custom playlists easily!",
            color = MuseqTextSecondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
          )
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          items(playlists) { playlist ->
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(12.dp),
              color = MuseqCardBg
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  imageVector = Icons.Default.PlaylistPlay,
                  contentDescription = "Playlist",
                  tint = MuseqPurple,
                  modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = playlist.name,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MuseqTextPrimary,
                    fontWeight = FontWeight.Bold
                  )
                  Text(
                    text = "${playlist.songIds.size} songs • ${playlist.description}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MuseqTextSecondary
                  )
                }
              }
            }
          }
          item { Spacer(modifier = Modifier.height(80.dp)) }
        }
      }
    }
  }

  if (showCreateDialog) {
    AlertDialog(
      onDismissRequest = { showCreateDialog = false },
      title = { Text("Create New Playlist", color = MuseqTextPrimary) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = newPlaylistName,
            onValueChange = { newPlaylistName = it },
            placeholder = { Text("Playlist Name") },
            singleLine = true
          )
          OutlinedTextField(
            value = newPlaylistDesc,
            onValueChange = { newPlaylistDesc = it },
            placeholder = { Text("Description") },
            singleLine = true
          )
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            if (newPlaylistName.isNotBlank()) {
              onCreatePlaylist(newPlaylistName, newPlaylistDesc)
              newPlaylistName = ""
              newPlaylistDesc = ""
              showCreateDialog = false
            }
          }
        ) {
          Text("Create", color = MuseqPurple)
        }
      },
      dismissButton = {
        TextButton(onClick = { showCreateDialog = false }) {
          Text("Cancel", color = MuseqTextSecondary)
        }
      },
      containerColor = MuseqCardBg
    )
  }
}
