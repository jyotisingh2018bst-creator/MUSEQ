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
import com.example.data.YouTubeApiService
import com.example.data.YouTubeVideo
import com.example.ui.components.YouTubeMusicPlayer
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YouTubeDiscoveryScreen(
  favorites: List<String>,
  onToggleFavorite: (String) -> Unit
) {
  var searchQuery by remember { mutableStateOf("Bollywood Hits") }
  var videoList by remember { mutableStateOf<List<YouTubeVideo>>(emptyList()) }
  var isLoading by remember { mutableStateOf(false) }
  var activeVideo by remember { mutableStateOf<YouTubeVideo?>(null) }
  val scope = rememberCoroutineScope()

  val filters = listOf(
    "Bollywood", "Bhojpuri", "Punjabi", "Hindi",
    "English", "Haryanvi", "Tamil", "Telugu",
    "Devotional", "Classical", "Remix & DJ"
  )

  fun performSearch(query: String) {
    searchQuery = query
    isLoading = true
    scope.launch {
      videoList = YouTubeApiService.searchMusic(query)
      isLoading = false
    }
  }

  LaunchedEffect(Unit) {
    performSearch("Bollywood Hits")
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MuseqBackground)
      .padding(16.dp)
  ) {
    Spacer(modifier = Modifier.height(16.dp))
    Text(
      text = "YouTube Music Discovery",
      style = MaterialTheme.typography.headlineMedium,
      color = MuseqTextPrimary,
      fontWeight = FontWeight.Bold
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = "Official YouTube Music & Video Streaming",
      style = MaterialTheme.typography.bodyMedium,
      color = MuseqPurple
    )

    Spacer(modifier = Modifier.height(16.dp))

    // Search bar
    OutlinedTextField(
      value = searchQuery,
      onValueChange = { searchQuery = it },
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(16.dp),
      placeholder = { Text("Search songs, artists, videos...", color = MuseqTextSecondary) },
      trailingIcon = {
        IconButton(onClick = { performSearch(searchQuery) }) {
          Icon(Icons.Default.Search, contentDescription = "Search", tint = MuseqPurple)
        }
      },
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

    Spacer(modifier = Modifier.height(12.dp))

    // Filter pills
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      filters.forEach { filter ->
        Surface(
          modifier = Modifier.clickable { performSearch(filter) },
          shape = RoundedCornerShape(20.dp),
          color = if (searchQuery == filter) MuseqPurple else MuseqCardBg
        ) {
          Text(
            text = filter,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            style = MaterialTheme.typography.bodySmall,
            color = MuseqTextPrimary,
            fontWeight = FontWeight.Medium
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Active YouTube Player popup if playing
    activeVideo?.let { video ->
      YouTubeMusicPlayer(
        videoId = video.videoId,
        title = video.title,
        channelTitle = video.channelTitle,
        onClose = { activeVideo = null }
      )
      Spacer(modifier = Modifier.height(12.dp))
    }

    if (isLoading) {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = MuseqPurple)
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        items(videoList) { video ->
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { activeVideo = video },
            shape = RoundedCornerShape(12.dp),
            color = MuseqCardBg
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box {
                AsyncImage(
                  model = video.thumbnailUrl,
                  contentDescription = video.title,
                  modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(8.dp)),
                  contentScale = ContentScale.Crop
                )
                Box(
                  modifier = Modifier
                    .size(64.dp)
                    .background(MuseqBackground.copy(alpha = 0.3f)),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = MuseqTextPrimary)
                }
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = video.title,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MuseqTextPrimary,
                  fontWeight = FontWeight.Bold,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = video.channelTitle,
                  style = MaterialTheme.typography.bodySmall,
                  color = MuseqTextSecondary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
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
