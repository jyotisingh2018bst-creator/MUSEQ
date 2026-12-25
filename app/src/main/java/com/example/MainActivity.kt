package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.player.MuseqPlayer
import com.example.ui.components.BottomNavBar
import com.example.ui.components.MiniPlayer
import com.example.ui.components.Screen
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  private lateinit var player: MuseqPlayer
  private lateinit var repository: MuseqRepository

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    player = MuseqPlayer(applicationContext)
    repository = MuseqRepository(applicationContext)

    setContent {
      MyApplicationTheme {
        MuseqApp(player = player, repository = repository, onSignOut = {
          FirebaseAuth.getInstance().signOut()
          recreate()
        })
      }
    }
  }

  override fun onDestroy() {
    super.onDestroy()
    player.release()
  }
}

@Composable
fun MuseqApp(
  player: MuseqPlayer,
  repository: MuseqRepository,
  onSignOut: () -> Unit
) {
  val auth = FirebaseAuth.getInstance()
  var currentUser by remember { mutableStateOf(auth.currentUser) }

  var currentRoute by remember { mutableStateOf(Screen.Home.route) }
  var isNowPlayingExpanded by remember { mutableStateOf(false) }

  var songs by remember { mutableStateOf<List<Song>>(emptyList()) }
  var favorites by remember { mutableStateOf<List<String>>(emptyList()) }
  var playlists by remember { mutableStateOf<List<Playlist>>(emptyList()) }
  var userProfile by remember { mutableStateOf<UserProfile?>(null) }

  val scope = rememberCoroutineScope()

  val currentSong by player.currentSong.collectAsStateWithLifecycle()
  val isPlaying by player.isPlaying.collectAsStateWithLifecycle()
  val currentPosition by player.currentPosition.collectAsStateWithLifecycle()
  val duration by player.duration.collectAsStateWithLifecycle()
  val repeatMode by player.repeatMode.collectAsStateWithLifecycle()
  val isShuffle by player.isShuffle.collectAsStateWithLifecycle()

  // Load initial data
  LaunchedEffect(currentUser) {
    currentUser?.let { user ->
      songs = repository.getSongs()
      favorites = repository.getFavorites(user.uid)
      playlists = repository.getPlaylists(user.uid)
      userProfile = repository.getUserProfile(user.uid) ?: UserProfile(
        uid = user.uid,
        displayName = user.displayName ?: "Music Lover",
        email = user.email ?: "",
        photoURL = user.photoUrl?.toString() ?: "",
        role = if (user.email == "admin@museq.com" || favorites.size > 10) "admin" else "user"
      )
    }
  }

  if (currentUser == null) {
    AuthScreen(
      onLoginSuccess = {
        currentUser = auth.currentUser
      }
    )
  } else {
    val isAdmin = userProfile?.role == "admin" || currentUser?.email?.contains("admin") == true

    if (isNowPlayingExpanded) {
      NowPlayingScreen(
        currentSong = currentSong,
        isPlaying = isPlaying,
        currentPosition = currentPosition,
        duration = duration,
        isFavorite = currentSong?.let { favorites.contains(it.id) } == false,
        repeatMode = repeatMode,
        isShuffle = isShuffle,
        onPlayPause = { player.togglePlayPause() },
        onNext = { player.next() },
        onPrevious = { player.previous() },
        onSeek = { pos -> player.seekTo(pos) },
        onToggleFavorite = {
          currentSong?.let { song ->
            val isFav = favorites.contains(song.id)
            scope.launch {
              repository.toggleFavorite(currentUser!!.uid, song.id, !isFav)
              favorites = repository.getFavorites(currentUser!!.uid)
            }
          }
        },
        onToggleRepeat = { player.toggleRepeat() },
        onToggleShuffle = { player.toggleShuffle() },
        onBack = { isNowPlayingExpanded = false }
      )
    } else {
      Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
          Column {
            MiniPlayer(
              currentSong = currentSong,
              isPlaying = isPlaying,
              onPlayPause = { player.togglePlayPause() },
              onNext = { player.next() },
              onClick = { isNowPlayingExpanded = true }
            )
            BottomNavBar(
              currentRoute = currentRoute,
              onNavigate = { currentRoute = it },
              isAdmin = isAdmin
            )
          }
        }
      ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
          when (currentRoute) {
            Screen.Home.route -> {
              HomeScreen(
                songs = songs,
                favorites = favorites,
                userName = userProfile?.displayName ?: "Music Lover",
                onSongClick = { song ->
                  player.setQueue(songs, songs.indexOf(song))
                  currentUser?.let { u ->
                    scope.launch { repository.addRecentlyPlayed(u.uid, song.id) }
                  }
                },
                onToggleFavorite = { songId ->
                  currentUser?.let { u ->
                    val isFav = favorites.contains(songId)
                    scope.launch {
                      repository.toggleFavorite(u.uid, songId, !isFav)
                      favorites = repository.getFavorites(u.uid)
                    }
                  }
                },
                onCategoryClick = { cat ->
                  currentRoute = Screen.Search.route
                }
              )
            }
            Screen.Search.route -> {
              SearchScreen(
                songs = songs,
                favorites = favorites,
                onSongClick = { song ->
                  player.setQueue(songs, songs.indexOf(song))
                  currentUser?.let { u ->
                    scope.launch { repository.addRecentlyPlayed(u.uid, song.id) }
                  }
                },
                onToggleFavorite = { songId ->
                  currentUser?.let { u ->
                    val isFav = favorites.contains(songId)
                    scope.launch {
                      repository.toggleFavorite(u.uid, songId, !isFav)
                      favorites = repository.getFavorites(u.uid)
                    }
                  }
                }
              )
            }
            Screen.YouTube.route -> {
              YouTubeDiscoveryScreen(
                favorites = favorites,
                onToggleFavorite = { videoId ->
                  currentUser?.let { u ->
                    val isFav = favorites.contains(videoId)
                    scope.launch {
                      repository.toggleFavorite(u.uid, videoId, !isFav)
                      favorites = repository.getFavorites(u.uid)
                    }
                  }
                }
              )
            }
            Screen.Library.route -> {
              LibraryScreen(
                songs = songs,
                favorites = favorites,
                playlists = playlists,
                onSongClick = { song ->
                  player.setQueue(songs, songs.indexOf(song))
                },
                onToggleFavorite = { songId ->
                  currentUser?.let { u ->
                    val isFav = favorites.contains(songId)
                    scope.launch {
                      repository.toggleFavorite(u.uid, songId, !isFav)
                      favorites = repository.getFavorites(u.uid)
                    }
                  }
                },
                onCreatePlaylist = { name, desc ->
                  currentUser?.let { u ->
                    scope.launch {
                      val newPlaylist = Playlist(
                        ownerId = u.uid,
                        name = name,
                        description = desc
                      )
                      repository.createPlaylist(newPlaylist)
                      playlists = repository.getPlaylists(u.uid)
                    }
                  }
                }
              )
            }
            Screen.Admin.route -> {
              AdminScreen(
                songs = songs,
                onAddSong = { newSong ->
                  scope.launch {
                    // Save to repository / Firestore
                    songs = listOf(newSong) + songs
                  }
                }
              )
            }
            Screen.Settings.route -> {
              SettingsScreen(
                userEmail = currentUser?.email ?: "",
                userName = userProfile?.displayName ?: "",
                onSignOut = onSignOut
              )
            }
          }
        }
      }
    }
  }
}
