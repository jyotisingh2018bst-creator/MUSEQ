package com.example.data

import android.content.Context
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

import kotlinx.coroutines.tasks.await

class MuseqRepository(context: Context) {
  private val dbId = try {
    context.getString(
      context.resources.getIdentifier("firestore_database_id", "string", context.packageName)
    )
  } catch (e: Exception) {
    ""
  }

  private val firestore = if (dbId.isNotBlank()) {
    FirebaseFirestore.getInstance(dbId)
  } else {
    FirebaseFirestore.getInstance()
  }

  private val auth = FirebaseAuth.getInstance()

  val currentUserId: String?
    get() = auth.currentUser?.uid

  suspend fun getUserProfile(uid: String): UserProfile? {
    return try {
      val doc = firestore.collection("users").document(uid).get().await()
      doc.toObject(UserProfile::class.java)
    } catch (e: Exception) {
      Log.e("MuseqRepo", "Error getting user profile: ${e.message}")
      null
    }
  }

  suspend fun saveUserProfile(profile: UserProfile) {
    try {
      firestore.collection("users").document(profile.uid).set(profile).await()
    } catch (e: Exception) {
      Log.e("MuseqRepo", "Error saving user profile: ${e.message}")
    }
  }

  suspend fun getSongs(): List<Song> {
    return try {
      val snapshot = firestore.collection("songs").get().await()
      val list = snapshot.documents.mapNotNull { it.toObject(Song::class.java)?.copy(id = it.id) }
      if (list.isEmpty()) {
        seedInitialCatalog()
        getSongs()
      } else {
        list
      }
    } catch (e: Exception) {
      Log.e("MuseqRepo", "Error getting songs: ${e.message}")
      getSampleSongs()
    }
  }

  suspend fun getPlaylists(userId: String): List<Playlist> {
    return try {
      val snapshot = firestore.collection("playlists")
        .whereEqualTo("ownerId", userId)
        .get().await()
      snapshot.documents.mapNotNull { it.toObject(Playlist::class.java)?.copy(id = it.id) }
    } catch (e: Exception) {
      Log.e("MuseqRepo", "Error getting playlists: ${e.message}")
      emptyList()
    }
  }

  suspend fun createPlaylist(playlist: Playlist): String {
    return try {
      val docRef = firestore.collection("playlists").document()
      val newPlaylist = playlist.copy(id = docRef.id)
      docRef.set(newPlaylist).await()
      docRef.id
    } catch (e: Exception) {
      Log.e("MuseqRepo", "Error creating playlist: ${e.message}")
      ""
    }
  }

  suspend fun getFavorites(userId: String): List<String> {
    return try {
      val snapshot = firestore.collection("users").document(userId)
        .collection("favorites").get().await()
      snapshot.documents.map { it.id }
    } catch (e: Exception) {
      Log.e("MuseqRepo", "Error getting favorites: ${e.message}")
      emptyList()
    }
  }

  suspend fun toggleFavorite(userId: String, songId: String, isFav: Boolean) {
    try {
      val ref = firestore.collection("users").document(userId)
        .collection("favorites").document(songId)
      if (isFav) {
        ref.set(mapOf("timestamp" to System.currentTimeMillis())).await()
      } else {
        ref.delete().await()
      }
    } catch (e: Exception) {
      Log.e("MuseqRepo", "Error toggle favorite: ${e.message}")
    }
  }

  suspend fun addRecentlyPlayed(userId: String, songId: String) {
    try {
      firestore.collection("users").document(userId)
        .collection("recentlyPlayed").document(songId)
        .set(mapOf("timestamp" to System.currentTimeMillis())).await()
    } catch (e: Exception) {
      Log.e("MuseqRepo", "Error recently played: ${e.message}")
    }
  }

  private suspend fun seedInitialCatalog() {
    val sampleSongs = getSampleSongs()
    try {
      for (song in sampleSongs) {
        firestore.collection("songs").document(song.id).set(song).await()
      }
    } catch (e: Exception) {
      Log.e("MuseqRepo", "Error seeding catalog: ${e.message}")
    }
  }

  fun getSampleSongs(): List<Song> {
    return listOf(
      Song(
        id = "song_1",
        title = "Kesariya (Lofi Remix)",
        artistName = "Arijit Singh",
        albumName = "Brahmastra Vibes",
        genre = "Bollywood",
        language = "Hindi",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
        coverUrl = "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=500&auto=format&fit=crop&q=60",
        duration = 240000,
        isFeatured = true,
        isTrending = true
      ),
      Song(
        id = "song_2",
        title = "Pasoori Nu",
        artistName = "Ali Sethi, Shae Gill",
        albumName = "Coke Studio Hits",
        genre = "Punjabi",
        language = "Punjabi",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
        coverUrl = "https://images.unsplash.com/photo-1470225620780-dba8ba36b745?w=500&auto=format&fit=crop&q=60",
        duration = 215000,
        isFeatured = true,
        isTrending = true
      ),
      Song(
        id = "song_3",
        title = "Blinding Lights",
        artistName = "The Weeknd",
        albumName = "After Hours",
        genre = "English",
        language = "English",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3",
        coverUrl = "https://images.unsplash.com/photo-1514525253161-7a46d19cd819?w=500&auto=format&fit=crop&q=60",
        duration = 200000,
        isFeatured = true,
        isTrending = true
      ),
      Song(
        id = "song_4",
        title = "Raataan Lambiyan",
        artistName = "Jubin Nautiyal",
        albumName = "Shershaah",
        genre = "Romantic",
        language = "Hindi",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3",
        coverUrl = "https://images.unsplash.com/photo-1465847899084-d164df4dedc6?w=500&auto=format&fit=crop&q=60",
        duration = 230000,
        isFeatured = false,
        isTrending = true
      ),
      Song(
        id = "song_5",
        title = "Excuses (Brown Munde)",
        artistName = "AP Dhillon",
        albumName = "Hidden Gems",
        genre = "Punjabi",
        language = "Punjabi",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-5.mp3",
        coverUrl = "https://images.unsplash.com/photo-1511379938547-c1f69419868d?w=500&auto=format&fit=crop&q=60",
        duration = 190000,
        isFeatured = true,
        isTrending = false
      ),
      Song(
        id = "song_6",
        title = "Classical Sitar Meditation",
        artistName = "Pandit Ravi Shankar",
        albumName = "Soul of India",
        genre = "Classical",
        language = "Instrumental",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-6.mp3",
        coverUrl = "https://images.unsplash.com/photo-1460723237483-7a6dc9d0b212?w=500&auto=format&fit=crop&q=60",
        duration = 320000,
        isFeatured = false,
        isTrending = false
      ),
      Song(
        id = "song_7",
        title = "Lo-fi Study & Chill Beats",
        artistName = "MUSEQ Sleep Lab",
        albumName = "Midnight Lo-fi",
        genre = "Lo-fi",
        language = "Instrumental",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-7.mp3",
        coverUrl = "https://images.unsplash.com/photo-1508700115892-45ecd05ae2ad?w=500&auto=format&fit=crop&q=60",
        duration = 250000,
        isFeatured = true,
        isTrending = true
      ),
      Song(
        id = "song_8",
        title = "Devotional Hanuman Chalisa",
        artistName = "Hariharan",
        albumName = "Divine Chants",
        genre = "Devotional",
        language = "Hindi",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-8.mp3",
        coverUrl = "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=500&auto=format&fit=crop&q=60",
        duration = 450000,
        isFeatured = false,
        isTrending = false
      )
    )
  }
}
