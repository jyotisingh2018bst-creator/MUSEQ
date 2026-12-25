package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*

@Composable
fun SettingsScreen(
  userEmail: String,
  userName: String,
  onSignOut: () -> Unit
) {
  var audioQuality by remember { mutableStateOf("High (Lossless Quality)") }
  var showQualityDialog by remember { mutableStateOf(false) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MuseqBackground)
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    Spacer(modifier = Modifier.height(16.dp))
    Text(
      text = "Settings",
      style = MaterialTheme.typography.headlineMedium,
      color = MuseqTextPrimary,
      fontWeight = FontWeight.Bold
    )

    // User Profile Card
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(16.dp),
      color = MuseqCardBg
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Surface(
          modifier = Modifier.size(56.dp),
          shape = RoundedCornerShape(28.dp),
          color = MuseqPurple.copy(alpha = 0.2f)
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Person, contentDescription = "Profile", tint = MuseqPurple)
          }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
          Text(
            text = userName.ifBlank { "MUSEQ User" },
            style = MaterialTheme.typography.titleMedium,
            color = MuseqTextPrimary,
            fontWeight = FontWeight.Bold
          )
          Text(
            text = userEmail,
            style = MaterialTheme.typography.bodySmall,
            color = MuseqTextSecondary
          )
        }
      }
    }

    // Audio Quality Option
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .clickable { showQualityDialog = true },
      shape = RoundedCornerShape(16.dp),
      color = MuseqCardBg
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(Icons.Default.HighQuality, contentDescription = "Quality", tint = MuseqPurple)
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Streaming Audio Quality",
            style = MaterialTheme.typography.bodyLarge,
            color = MuseqTextPrimary,
            fontWeight = FontWeight.Bold
          )
          Text(
            text = audioQuality,
            style = MaterialTheme.typography.bodySmall,
            color = MuseqTextSecondary
          )
        }
      }
    }

    // Sign Out Button
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .clickable { onSignOut() },
      shape = RoundedCornerShape(16.dp),
      color = MuseqCardBg
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(Icons.Default.ExitToApp, contentDescription = "Sign Out", tint = MaterialTheme.colorScheme.error)
        Spacer(modifier = Modifier.width(16.dp))
        Text(
          text = "Sign Out of MUSEQ",
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.error,
          fontWeight = FontWeight.Bold
        )
      }
    }

    Spacer(modifier = Modifier.weight(1f))

    Text(
      text = "MUSEQ v1.0.0 • Every Beat. Every Mood.",
      style = MaterialTheme.typography.bodySmall,
      color = MuseqTextSecondary,
      modifier = Modifier.align(Alignment.CenterHorizontally)
    )

    Spacer(modifier = Modifier.height(60.dp))
  }

  if (showQualityDialog) {
    AlertDialog(
      onDismissRequest = { showQualityDialog = false },
      title = { Text("Select Audio Quality", color = MuseqTextPrimary) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf("Standard (128 kbps)", "High (320 kbps)", "Original (Lossless)").forEach { quality ->
            TextButton(
              onClick = {
                audioQuality = quality
                showQualityDialog = false
              },
              modifier = Modifier.fillMaxWidth()
            ) {
              Text(
                text = quality,
                color = if (audioQuality == quality) MuseqPurple else MuseqTextPrimary,
                modifier = Modifier.fillMaxWidth()
              )
            }
          }
        }
      },
      confirmButton = {},
      containerColor = MuseqCardBg
    )
  }
}
