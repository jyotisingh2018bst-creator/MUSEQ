package com.example.data

data class Song(
  val id: String = "",
  val title: String = "",
  val artistId: String = "",
  val artistName: String = "",
  val albumId: String = "",
  val albumName: String = "",
  val genre: String = "Pop",
  val language: String = "English",
  val audioUrl: String = "",
  val coverUrl: String = "",
  val duration: Long = 210000, // milliseconds
  val releaseDate: String = "2026",
  val isFeatured: Boolean = false,
  val isTrending: Boolean = false,
  val createdAt: Long = System.currentTimeMillis()
)

data class Artist(
  val id: String = "",
  val name: String = "",
  val bio: String = "",
  val imageUrl: String = "",
  val createdAt: Long = System.currentTimeMillis()
)

data class Album(
  val id: String = "",
  val title: String = "",
  val artistId: String = "",
  val coverUrl: String = "",
  val releaseDate: String = "2026",
  val songIds: List<String> = emptyList()
)

data class Playlist(
  val id: String = "",
  val ownerId: String = "",
  val name: String = "",
  val description: String = "",
  val coverUrl: String = "",
  val songIds: List<String> = emptyList(),
  val isPublic: Boolean = true,
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis()
)

data class UserProfile(
  val uid: String = "",
  val displayName: String = "",
  val email: String = "",
  val photoURL: String = "",
  val role: String = "user", // "user" or "admin"
  val createdAt: Long = System.currentTimeMillis()
)

data class NotificationItem(
  val id: String = "",
  val title: String = "",
  val message: String = "",
  val timestamp: Long = System.currentTimeMillis(),
  val isRead: Boolean = false
)
