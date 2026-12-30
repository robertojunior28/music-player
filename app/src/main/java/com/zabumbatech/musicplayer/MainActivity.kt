package com.zabumbatech.musicplayer

import android.Manifest
import android.content.ComponentName
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.zabumbatech.musicplayer.library.LibraryStore
import com.zabumbatech.musicplayer.library.MusicLibrary
import com.zabumbatech.musicplayer.library.PlaybackOrigin
import com.zabumbatech.musicplayer.library.Playlist
import com.zabumbatech.musicplayer.library.Track
import com.zabumbatech.musicplayer.playback.PlaybackService
import com.zabumbatech.musicplayer.ui.MusicApp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val library by lazy { MusicLibrary(applicationContext) }
    private val store by lazy { LibraryStore(applicationContext) }
    private var tracks by mutableStateOf<List<Track>>(emptyList())
    private var favorites by mutableStateOf<Set<String>>(emptySet())
    private var playlists by mutableStateOf<List<Playlist>>(emptyList())
    private var playbackOrigin by mutableStateOf<PlaybackOrigin?>(null)
    private var hasPermission by mutableStateOf(false)
    private var loading by mutableStateOf(false)
    private var error by mutableStateOf<String?>(null)
    private var controller by mutableStateOf<MediaController?>(null)
    private var controllerFuture: ListenableFuture<MediaController>? = null

    private val audioPermission: String
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

    private val permissionRequest = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasPermission = granted
        if (granted) refreshLibrary()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        favorites = store.favorites()
        playlists = store.playlists()
        playbackOrigin = store.playbackOrigin()
        val token = SessionToken(this, ComponentName(this, PlaybackService::class.java))
        controllerFuture = MediaController.Builder(this, token).buildAsync().also { future ->
            future.addListener({
                runCatching { future.get() }.onSuccess { connected ->
                    if (!isFinishing && !isDestroyed) controller = connected
                }.onFailure { error = "Não foi possível iniciar o reprodutor." }
            }, ContextCompat.getMainExecutor(this))
        }
        setContent {
            MusicApp(
                tracks = tracks,
                favorites = favorites,
                playlists = playlists,
                playbackOrigin = playbackOrigin,
                hasPermission = hasPermission,
                loading = loading,
                error = error,
                player = controller,
                onRequestPermission = { permissionRequest.launch(audioPermission) },
                onRefresh = ::refreshLibrary,
                onPlaybackOrigin = { origin ->
                    playbackOrigin = origin
                    store.savePlaybackOrigin(origin)
                },
                onFavorite = { uri ->
                    favorites = if (uri in favorites) favorites - uri else favorites + uri
                    store.saveFavorites(favorites)
                },
                onCreatePlaylist = { playlists = store.createPlaylist(it) },
                onDeletePlaylist = { playlists = store.deletePlaylist(it) },
                onRenamePlaylist = { id, name -> playlists = store.renamePlaylist(id, name) },
                onMovePlaylistTrack = { id, uri, offset -> playlists = store.moveTrack(id, uri, offset) },
                onTogglePlaylistTrack = { id, uri -> playlists = store.toggleTrack(id, uri) },
            )
        }
    }

    override fun onResume() {
        super.onResume()
        hasPermission = ContextCompat.checkSelfPermission(this, audioPermission) == PackageManager.PERMISSION_GRANTED
        if (hasPermission) refreshLibrary() else tracks = emptyList()
    }

    private fun refreshLibrary() {
        if (!hasPermission || loading) return
        lifecycleScope.launch {
            loading = true
            error = null
            runCatching { library.load() }
                .onSuccess { tracks = it }
                .onFailure { error = "Não foi possível ler as músicas. Verifique a permissão e tente novamente." }
            loading = false
        }
    }

    override fun onDestroy() {
        controller = null
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        super.onDestroy()
    }
}