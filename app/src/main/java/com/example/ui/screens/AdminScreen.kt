package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.Song
import com.example.ui.theme.*

@Composable
fun AdminScreen(
  songs: List<Song>,
  onAddSong: (Song) -> Unit
) {
  var showAddDialog by remember { mutableStateOf(false) }
  var title by remember { mutableStateOf("") }
  var artistName by remember { mutableStateOf("") }
  var albumName by remember { mutableStateOf("") }
  var genre by remember { mutableStateOf("Pop") }
  var audioUrl by remember { mutableStateOf("https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3") }
  var coverUrl by remember { mutableStateOf("https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=500&auto=format&fit=crop&q=60") }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MuseqBackground)
      .padding(16.dp)
  ) {
    Spacer(modifier = Modifier.height(16.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "Admin Dashboard",
        style = MaterialTheme.typography.headlineMedium,
        color = MuseqTextPrimary,
        fontWeight = FontWeight.Bold
      )
      Button(
        onClick = { showAddDialog = true },
        colors = ButtonDefaults.buttonColors(containerColor = MuseqPurple),
        shape = RoundedCornerShape(12.dp)
      ) {
        Icon(Icons.Default.Add, contentDescription = "Add Song")
        Spacer(modifier = Modifier.width(4.dp))
        Text("Upload Song")
      }
    }

    Spacer(modifier = Modifier.height(20.dp))

    Text(
      text = "Catalog Management (${songs.size} tracks)",
      style = MaterialTheme.typography.titleMedium,
      color = MuseqTextPrimary,
      fontWeight = FontWeight.Bold
    )

    Spacer(modifier = Modifier.height(12.dp))

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      items(songs) { song ->
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          color = MuseqCardBg
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = song.title,
                style = MaterialTheme.typography.bodyMedium,
                color = MuseqTextPrimary,
                fontWeight = FontWeight.Bold
              )
              Text(
                text = "${song.artistName} • ${song.genre}",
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

  if (showAddDialog) {
    AlertDialog(
      onDismissRequest = { showAddDialog = false },
      title = { Text("Upload New Track", color = MuseqTextPrimary) },
      text = {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          OutlinedTextField(value = title, onValueChange = { title = it }, placeholder = { Text("Song Title") }, singleLine = true)
          OutlinedTextField(value = artistName, onValueChange = { artistName = it }, placeholder = { Text("Artist Name") }, singleLine = true)
          OutlinedTextField(value = albumName, onValueChange = { albumName = it }, placeholder = { Text("Album Name") }, singleLine = true)
          OutlinedTextField(value = genre, onValueChange = { genre = it }, placeholder = { Text("Genre") }, singleLine = true)
          OutlinedTextField(value = audioUrl, onValueChange = { audioUrl = it }, placeholder = { Text("Audio URL (.mp3)") }, singleLine = true)
          OutlinedTextField(value = coverUrl, onValueChange = { coverUrl = it }, placeholder = { Text("Cover Image URL") }, singleLine = true)
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            if (title.isNotBlank() && artistName.isNotBlank()) {
              val newSong = Song(
                id = "song_${System.currentTimeMillis()}",
                title = title,
                artistName = artistName,
                albumName = albumName.ifBlank { "MUSEQ Single" },
                genre = genre,
                audioUrl = audioUrl,
                coverUrl = coverUrl,
                isTrending = true
              )
              onAddSong(newSong)
              title = ""
              artistName = ""
              albumName = ""
              showAddDialog = false
            }
          }
        ) {
          Text("Upload", color = MuseqPurple)
        }
      },
      dismissButton = {
        TextButton(onClick = { showAddDialog = false }) {
          Text("Cancel", color = MuseqTextSecondary)
        }
      },
      containerColor = MuseqCardBg
    )
  }
}
