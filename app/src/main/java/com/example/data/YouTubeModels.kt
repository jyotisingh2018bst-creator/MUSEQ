package com.example.data

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class YouTubeSearchResponse(
  val items: List<YouTubeSearchItem> = emptyList()
)

@JsonClass(generateAdapter = true)
data class YouTubeSearchItem(
  val id: YouTubeId,
  val snippet: YouTubeSnippet
)

@JsonClass(generateAdapter = true)
data class YouTubeId(
  val videoId: String?
)

@JsonClass(generateAdapter = true)
data class YouTubeSnippet(
  val title: String,
  val description: String,
  val channelTitle: String,
  val publishedAt: String,
  val thumbnails: YouTubeThumbnails
)

@JsonClass(generateAdapter = true)
data class YouTubeThumbnails(
  val high: YouTubeThumbnail?
)

@JsonClass(generateAdapter = true)
data class YouTubeThumbnail(
  val url: String
)

data class YouTubeVideo(
  val videoId: String,
  val title: String,
  val channelTitle: String,
  val thumbnailUrl: String,
  val publishedAt: String
)
