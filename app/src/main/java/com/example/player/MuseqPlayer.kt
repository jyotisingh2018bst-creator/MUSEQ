package com.example.player

import android.content.Context
import android.media.MediaPlayer
import android.util.Log
import com.example.data.Song
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class RepeatMode { OFF, ALL, ONE }

class MuseqPlayer(private val context: Context) {
  private var mediaPlayer: MediaPlayer? = null

  private val _currentSong = MutableStateFlow<Song?>(null)
  val currentSong: StateFlow<Song?> = _currentSong.asStateFlow()

  private val _isPlaying = MutableStateFlow(false)
  val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

  private val _currentPosition = MutableStateFlow(0)
  val currentPosition: StateFlow<Int> = _currentPosition.asStateFlow()

  private val _duration = MutableStateFlow(0)
  val duration: StateFlow<Int> = _duration.asStateFlow()

  private val _queue = MutableStateFlow<List<Song>>(emptyList())
  val queue: StateFlow<List<Song>> = _queue.asStateFlow()

  private val _repeatMode = MutableStateFlow(RepeatMode.OFF)
  val repeatMode: StateFlow<RepeatMode> = _repeatMode.asStateFlow()

  private val _isShuffle = MutableStateFlow(false)
  val isShuffle: StateFlow<Boolean> = _isShuffle.asStateFlow()

  private var job: Job? = null
  private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

  init {
    startProgressTracker()
  }

  fun setQueue(songs: List<Song>, startIndex: Int = 0) {
    if (songs.isEmpty()) return
    _queue.value = songs
    val targetIndex = startIndex.coerceIn(0, songs.size - 1)
    playSong(songs[targetIndex])
  }

  fun playSong(song: Song) {
    if (song.audioUrl.isBlank()) {
      Log.w("MuseqPlayer", "Cannot play song with blank audio URL: ${song.title}")
      return
    }
    try {
      mediaPlayer?.release()
      mediaPlayer = MediaPlayer().apply {
        setDataSource(song.audioUrl)
        prepareAsync()
        setOnPreparedListener { mp ->
          mp.start()
          _currentSong.value = song
          _isPlaying.value = true
          _duration.value = mp.duration
        }
        setOnCompletionListener {
          onSongCompleted()
        }
        setOnErrorListener { _, what, extra ->
          Log.e("MuseqPlayer", "MediaPlayer error: what=$what extra=$extra")
          true
        }
      }
    } catch (e: Exception) {
      Log.e("MuseqPlayer", "Error playing song: ${e.message}", e)
    }
  }

  fun togglePlayPause() {
    val player = mediaPlayer ?: run {
      _queue.value.firstOrNull()?.let { playSong(it) }
      return
    }
    try {
      if (player.isPlaying) {
        player.pause()
        _isPlaying.value = false
      } else {
        player.start()
        _isPlaying.value = true
      }
    } catch (e: Exception) {
      Log.e("MuseqPlayer", "Error togglePlayPause: ${e.message}")
    }
  }

  fun seekTo(positionMs: Int) {
    mediaPlayer?.seekTo(positionMs)
    _currentPosition.value = positionMs
  }

  fun next() {
    val q = _queue.value
    val current = _currentSong.value
    if (q.isEmpty() || current == null) return
    val currentIndex = q.indexOfFirst { it.id == current.id }
    if (currentIndex != -1 && currentIndex < q.size - 1) {
      playSong(q[currentIndex + 1])
    } else if (q.isNotEmpty()) {
      playSong(q.first()) // Loop queue
    }
  }

  fun previous() {
    val q = _queue.value
    val current = _currentSong.value
    if (q.isEmpty() || current == null) return
    val currentIndex = q.indexOfFirst { it.id == current.id }
    if (currentIndex > 0) {
      playSong(q[currentIndex - 1])
    } else if (q.isNotEmpty()) {
      playSong(q.last())
    }
  }

  fun toggleRepeat() {
    _repeatMode.value = when (_repeatMode.value) {
      RepeatMode.OFF -> RepeatMode.ALL
      RepeatMode.ALL -> RepeatMode.ONE
      RepeatMode.ONE -> RepeatMode.OFF
    }
  }

  fun toggleShuffle() {
    _isShuffle.value = !_isShuffle.value
    if (_isShuffle.value) {
      val current = _currentSong.value
      val shuffled = _queue.value.shuffled()
      if (current != null) {
        val reordered = listOf(current) + shuffled.filter { it.id != current.id }
        _queue.value = reordered
      } else {
        _queue.value = shuffled
      }
    }
  }

  private fun onSongCompleted() {
    when (_repeatMode.value) {
      RepeatMode.ONE -> {
        _currentSong.value?.let { playSong(it) }
      }
      else -> {
        next()
      }
    }
  }

  private fun startProgressTracker() {
    job = scope.launch {
      while (true) {
        mediaPlayer?.let { mp ->
          try {
            if (mp.isPlaying) {
              _currentPosition.value = mp.currentPosition
            }
          } catch (e: Exception) {
            // ignore
          }
        }
        delay(500)
      }
    }
  }

  fun release() {
    job?.cancel()
    mediaPlayer?.release()
    mediaPlayer = null
  }
}
