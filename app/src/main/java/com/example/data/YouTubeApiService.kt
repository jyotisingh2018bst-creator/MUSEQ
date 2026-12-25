package com.example.data

import com.example.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface YouTubeApi {
  @GET("search")
  suspend fun searchVideos(
    @Query("part") part: String = "snippet",
    @Query("q") query: String,
    @Query("type") type: String = "video",
    @Query("videoCategoryId") videoCategoryId: String = "10", // Music category
    @Query("maxResults") maxResults: Int = 20,
    @Query("key") apiKey: String
  ): YouTubeSearchResponse
}

object YouTubeApiService {
  private val retrofit = Retrofit.Builder()
    .baseUrl("https://www.googleapis.com/youtube/v3/")
    .addConverterFactory(MoshiConverterFactory.create())
    .build()

  val api: YouTubeApi = retrofit.create(YouTubeApi::class.java)

  suspend fun searchMusic(query: String): List<YouTubeVideo> {
    val apiKey = try {
      BuildConfig.YOUTUBE_API_KEY
    } catch (e: Exception) {
      ""
    }
    
    // If API key is placeholder or empty, return rich sample YouTube music results
    if (apiKey.isBlank() || apiKey == "YOUR_YOUTUBE_API_KEY") {
      return getSampleYouTubeVideos(query)
    }

    return try {
      val response = api.searchVideos(query = "$query music song", apiKey = apiKey)
      response.items.mapNotNull { item ->
        val vId = item.id.videoId
        if (vId != null) {
          YouTubeVideo(
            videoId = vId,
            title = item.snippet.title,
            channelTitle = item.snippet.channelTitle,
            thumbnailUrl = item.snippet.thumbnails.high?.url ?: "",
            publishedAt = item.snippet.publishedAt
          )
        } else null
      }
    } catch (e: Exception) {
      getSampleYouTubeVideos(query)
    }
  }

  private fun getSampleYouTubeVideos(query: String): List<YouTubeVideo> {
    val q = query.lowercase()
    val all = listOf(
      YouTubeVideo("kJQP7kiw5Fk", "Despacito - Luis Fonsi ft. Daddy Yankee", "LuisFonsiVEVO", "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=500", "2017-01-12"),
      YouTubeVideo("9bZkp7q19f0", "PSY - GANGNAM STYLE(강남스타일) M/V", "officialpsy", "https://images.unsplash.com/photo-1470225620780-dba8ba36b745?w=500", "2012-07-15"),
      YouTubeVideo("h_D3VFfhvs4", "Kesariya - Brahmastra | Ranbir Kapoor | Arijit Singh", "SonyMusicIndia", "https://images.unsplash.com/photo-1514525253161-7a46d19cd819?w=500", "2022-07-21"),
      YouTubeVideo("v777RuH6iT4", "Pasoori Nu - Satyaprem Ki Katha | Arijit Singh, Rochak Kohli", "T-Series", "https://images.unsplash.com/photo-1465847899084-d164df4dedc6?w=500", "2023-06-26"),
      YouTubeVideo("Uq92SpfMsuU", "AP Dhillon: Excuses (Official Music Video)", "Run-Up Records", "https://images.unsplash.com/photo-1511379938547-c1f69419868d?w=500", "2020-07-29"),
      YouTubeVideo("2Vv-BfVoq4g", "Ed Sheeran - Perfect (Official Music Video)", "Ed Sheeran", "https://images.unsplash.com/photo-1460723237483-7a6dc9d0b212?w=500", "2017-11-09")
    )
    if (q.isBlank()) return all
    return all.filter { it.title.lowercase().contains(q) || it.channelTitle.lowercase().contains(q) }
  }
}
