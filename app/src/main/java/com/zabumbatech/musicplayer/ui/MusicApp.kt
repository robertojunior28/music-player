package com.zabumbatech.musicplayer.ui

import android.app.Activity
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import com.zabumbatech.musicplayer.library.Playlist
import com.zabumbatech.musicplayer.library.LibrarySection
import com.zabumbatech.musicplayer.library.PlaybackOrigin
import com.zabumbatech.musicplayer.library.Track
import com.zabumbatech.musicplayer.library.folderLabels
import com.zabumbatech.musicplayer.library.formatDuration
import com.zabumbatech.musicplayer.library.resolve
import com.zabumbatech.musicplayer.library.search
import kotlinx.coroutines.delay

private val lightColors = lightColorScheme(
    primary = Color(0xFF006B5F), secondary = Color(0xFF835300),
    background = Color(0xFFF7FAF8), surface = Color(0xFFF7FAF8),
    surfaceVariant = Color(0xFFDCEAE5),
)
private val darkColors = darkColorScheme(
    primary = Color(0xFF70D9C6), secondary = Color(0xFFF5BD60),
    background = Color(0xFF101A18), surface = Color(0xFF101A18),
    surfaceVariant = Color(0xFF263D37),
)
private val sections = listOf("Músicas", "Pastas", "Artistas", "Álbuns", "Favoritas", "Playlists")

@Composable
fun MusicApp(
    tracks: List<Track>,
    favorites: Set<String>,
    playlists: List<Playlist>,
    playbackOrigin: PlaybackOrigin?,
    hasPermission: Boolean,
    loading: Boolean,
    error: String?,
    player: MediaController?,
    onRequestPermission: () -> Unit,
    onRefresh: () -> Unit,
    onPlaybackOrigin: (PlaybackOrigin) -> Unit,
    onFavorite: (String) -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onRenamePlaylist: (String, String) -> Unit,
    onMovePlaylistTrack: (String, String, Int) -> Unit,
    onTogglePlaylistTrack: (String, String) -> Unit,
) {
    val darkTheme = isSystemInDarkTheme()
    val view = LocalView.current
    SideEffect {
        (view.context as? Activity)?.window?.let { window ->
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }
    MaterialTheme(colorScheme = if (darkTheme) darkColors else lightColors) {
        var section by rememberSaveable { mutableIntStateOf(0) }
        var selected by rememberSaveable { mutableStateOf<String?>(null) }
        var query by rememberSaveable { mutableStateOf("") }
        var restoreOrigin by rememberSaveable { mutableStateOf(true) }
        var revealRequest by remember { mutableIntStateOf(0) }
        var creatingPlaylist by remember { mutableStateOf(false) }
        var currentUri by remember(player) { mutableStateOf(player?.currentMediaItem?.mediaId) }
        DisposableEffect(player) {
            val listener = object : Player.Listener {
                override fun onEvents(player: Player, events: Player.Events) {
                    currentUri = player.currentMediaItem?.mediaId
                }
            }
            player?.addListener(listener)
            onDispose { player?.removeListener(listener) }
        }
        val currentTrack = tracks.firstOrNull { it.uri == currentUri }
        val resolvedOrigin = (playbackOrigin ?: PlaybackOrigin(LibrarySection.FOLDERS))
            .resolve(currentTrack, favorites, playlists.associate { it.id to it.tracks })
        LaunchedEffect(player, currentUri, resolvedOrigin) {
            if (restoreOrigin && player != null) {
                if (currentUri == null) {
                    restoreOrigin = false
                } else if (resolvedOrigin != null) {
                    section = resolvedOrigin.section.ordinal
                    selected = resolvedOrigin.group
                    query = ""
                    revealRequest++
                    restoreOrigin = false
                }
            }
        }
        BackHandler(enabled = selected != null) { selected = null }

        if (creatingPlaylist) {
            var name by remember { mutableStateOf("") }
            AlertDialog(
                onDismissRequest = { creatingPlaylist = false },
                title = { Text("Nova playlist") },
                text = { OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nome") }, singleLine = true) },
                confirmButton = {
                    TextButton(onClick = { onCreatePlaylist(name); creatingPlaylist = false }, enabled = name.isNotBlank()) { Text("Criar") }
                },
                dismissButton = { TextButton(onClick = { creatingPlaylist = false }) { Text("Cancelar") } },
            )
        }

        Scaffold(
            topBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.68f),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ) {
                    Column(Modifier.statusBarsPadding()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 14.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text("ZABUMBA SOM", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                Text("Sua biblioteca", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            }
                            if (section == 5) IconButton(onClick = { creatingPlaylist = true }) { Icon(Icons.Default.Add, "Criar playlist") }
                            IconButton(onClick = onRefresh, enabled = hasPermission && !loading) { Icon(Icons.Default.Refresh, "Atualizar biblioteca") }
                        }
                        ScrollableTabRow(selectedTabIndex = section, edgePadding = 12.dp, containerColor = Color.Transparent) {
                            sections.forEachIndexed { index, label ->
                                Tab(selected = section == index, onClick = { section = index; selected = null; restoreOrigin = false }, text = { Text(label) })
                            }
                        }
                    }
                }
            },
            bottomBar = {
                if (player != null) PlayerBar(player, resolvedOrigin != null) {
                    resolvedOrigin?.let { origin ->
                        section = origin.section.ordinal
                        selected = origin.group
                        query = ""
                        revealRequest++
                        restoreOrigin = false
                    }
                }
            },
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                if (!hasPermission) {
                    EmptyState("Acesse suas músicas", "Permita o acesso ao áudio do aparelho para organizar sua biblioteca.") {
                        Button(onClick = onRequestPermission) { Text("Permitir acesso") }
                    }
                } else {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it; restoreOrigin = false },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        label = { Text("Buscar na biblioteca") },
                        singleLine = true,
                    )
                    if (loading && tracks.isEmpty()) {
                        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                        }
                    } else if (error != null) {
                        EmptyState("Não foi possível carregar", error) { TextButton(onClick = onRefresh) { Text("Tentar novamente") } }
                    } else {
                        LibraryContent(
                            tracks, favorites, playlists, section, selected, query, player,
                            currentTrack = currentTrack, playbackOrigin = resolvedOrigin, revealRequest = revealRequest,
                            onSelect = { selected = it; restoreOrigin = false }, onFavorite = onFavorite,
                            onPlaybackOrigin = onPlaybackOrigin,
                            onDeletePlaylist = onDeletePlaylist, onRenamePlaylist = onRenamePlaylist,
                            onMovePlaylistTrack = onMovePlaylistTrack, onTogglePlaylistTrack = onTogglePlaylistTrack,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryContent(
    tracks: List<Track>, favorites: Set<String>, playlists: List<Playlist>, section: Int,
    selected: String?, query: String, player: MediaController?, onSelect: (String?) -> Unit,
    currentTrack: Track?, playbackOrigin: PlaybackOrigin?, revealRequest: Int,
    onFavorite: (String) -> Unit, onDeletePlaylist: (String) -> Unit,
    onRenamePlaylist: (String, String) -> Unit, onMovePlaylistTrack: (String, String, Int) -> Unit,
    onPlaybackOrigin: (PlaybackOrigin) -> Unit,
    onTogglePlaylistTrack: (String, String) -> Unit,
) {
    var renaming by remember { mutableStateOf(false) }
    var confirmingDelete by remember { mutableStateOf(false) }
    val filtered = tracks.search(query)
    val folderNames = remember(tracks) { folderLabels(tracks.map { it.folder }) }
    val groups = when (section) {
        1 -> filtered.groupBy { it.folder }
        2 -> filtered.groupBy { it.artist }
        3 -> filtered.groupBy { it.album }
        else -> emptyMap()
    }
    val selectedPlaylist = playlists.find { it.id == selected }
    if (renaming && selectedPlaylist != null) {
        var newName by remember(selectedPlaylist.id) { mutableStateOf(selectedPlaylist.name) }
        AlertDialog(
            onDismissRequest = { renaming = false },
            title = { Text("Renomear playlist") },
            text = { OutlinedTextField(newName, { newName = it }, label = { Text("Nome") }, singleLine = true) },
            confirmButton = { TextButton(onClick = { onRenamePlaylist(selectedPlaylist.id, newName); renaming = false }, enabled = newName.isNotBlank()) { Text("Salvar") } },
            dismissButton = { TextButton(onClick = { renaming = false }) { Text("Cancelar") } },
        )
    }
    if (confirmingDelete && selectedPlaylist != null) {
        AlertDialog(
            onDismissRequest = { confirmingDelete = false },
            title = { Text("Excluir playlist?") },
            text = { Text("As músicas originais não serão excluídas.") },
            confirmButton = { TextButton(onClick = { onDeletePlaylist(selectedPlaylist.id); confirmingDelete = false; onSelect(null) }) { Text("Excluir") } },
            dismissButton = { TextButton(onClick = { confirmingDelete = false }) { Text("Cancelar") } },
        )
    }
    val visible = when (section) {
        1, 2, 3 -> selected?.let { groups[it] }.orEmpty()
        4 -> filtered.filter { it.uri in favorites }
        5 -> selectedPlaylist?.tracks.orEmpty().mapNotNull { uri -> filtered.find { it.uri == uri } }
        else -> filtered
    }
    val listState = remember(section, selected) { LazyListState() }
    LaunchedEffect(revealRequest, listState) {
        if (revealRequest > 0) {
            val currentIndex = visible.indexOfFirst { it.uri == currentTrack?.uri }
            if (currentIndex >= 0) listState.scrollToItem(currentIndex)
        }
    }
    val currentGroup = when (section) {
        1 -> currentTrack?.folder
        2 -> currentTrack?.artist
        3 -> currentTrack?.album
        else -> null
    }
    if (selected != null) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
            IconButton(onClick = { onSelect(null) }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar") }
            val selectedName = if (section == 1) folderNames[selected]?.let { label ->
                listOf(label.parent, label.name).filter { it.isNotBlank() }.joinToString(" / ")
            } ?: selected else selectedPlaylist?.name ?: selected
            Text(selectedName, modifier = Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleMedium)
            if (selectedPlaylist != null) {
                IconButton(onClick = { renaming = true }) { Icon(Icons.Default.Edit, "Renomear playlist") }
                IconButton(onClick = { confirmingDelete = true }) { Icon(Icons.Default.Delete, "Excluir playlist") }
            }
        }
    }
    when {
        section in 1..3 && selected == null -> {
            if (groups.isEmpty()) EmptyState("Nenhum resultado", "Nenhuma música encontrada.") {}
            else LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
                val sortedGroups = if (section == 1) {
                    groups.entries.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { folderNames[it.key]?.name ?: it.key })
                } else {
                    groups.toSortedMap(String.CASE_INSENSITIVE_ORDER).entries.toList()
                }
                items(sortedGroups, key = { it.key }) { (name, songs) ->
                    val folderLabel = if (section == 1) folderNames[name] else null
                    val detail = listOfNotNull(folderLabel?.parent?.takeIf { it.isNotBlank() }, "${songs.size} músicas").joinToString(" · ")
                    GroupRow(folderLabel?.name ?: name, detail, section == 1, name == currentGroup) { onSelect(name) }
                }
            }
        }
        section == 5 && selected == null -> {
            if (playlists.isEmpty()) EmptyState("Nenhuma playlist", "Crie uma playlist para organizar suas músicas.") {}
            else LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
                items(playlists, key = { it.id }) { playlist ->
                    val current = playbackOrigin?.section == LibrarySection.PLAYLISTS && playbackOrigin.group == playlist.id
                    GroupRow(playlist.name, "${playlist.tracks.size} músicas", false, current) { onSelect(playlist.id) }
                }
            }
        }
        visible.isEmpty() -> EmptyState("Nenhuma música encontrada", "Atualize a biblioteca ou experimente outra busca.") {}
        else -> LazyColumn(state = listState, contentPadding = PaddingValues(bottom = 16.dp)) {
            items(visible, key = { it.uri }) { track ->
                TrackRow(track, track.uri in favorites, playlists, player != null, track.uri == currentTrack?.uri,
                    onPlay = {
                        onPlaybackOrigin(PlaybackOrigin(LibrarySection.entries[section], selected))
                        playTracks(player, visible, track)
                    },
                    onFavorite = { onFavorite(track.uri) },
                    onTogglePlaylistTrack = { onTogglePlaylistTrack(it, track.uri) },
                    onMoveUp = selectedPlaylist?.let { { onMovePlaylistTrack(it.id, track.uri, -1) } },
                    onMoveDown = selectedPlaylist?.let { { onMovePlaylistTrack(it.id, track.uri, 1) } },
                )
            }
        }
    }
}

@Composable
private fun GroupRow(name: String, detail: String, folder: Boolean, current: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().background(if (current) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else Color.Transparent).clickable(onClick = onClick).padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(if (folder) Icons.Default.Folder else Icons.Default.Album, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
        Column(Modifier.padding(start = 16.dp).weight(1f)) {
            Text(name, maxLines = if (folder) Int.MAX_VALUE else 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
            Text(if (current) "$detail · Faixa atual" else detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun TrackRow(track: Track, favorite: Boolean, playlists: List<Playlist>, enabled: Boolean, current: Boolean, onPlay: () -> Unit, onFavorite: () -> Unit, onTogglePlaylistTrack: (String) -> Unit, onMoveUp: (() -> Unit)?, onMoveDown: (() -> Unit)?) {
    var menuOpen by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().background(if (current) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else Color.Transparent).clickable(enabled = enabled, onClick = onPlay).padding(start = 20.dp, end = 4.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(8.dp), modifier = Modifier.size(46.dp)) {
            Icon(Icons.Default.MusicNote, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(11.dp))
        }
        Column(Modifier.weight(1f).padding(start = 14.dp)) {
            Text(track.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
            val detail = "${track.artist} · ${formatDuration(track.durationMs)}"
            Text(if (current) "Faixa atual · $detail" else detail, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconButton(onClick = onFavorite) { Icon(if (favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, if (favorite) "Remover dos favoritos" else "Adicionar aos favoritos", tint = if (favorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) }
        androidx.compose.foundation.layout.Box {
            IconButton(onClick = { menuOpen = true }) { Icon(Icons.Default.MoreVert, "Opções da música") }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                if (onMoveUp != null && onMoveDown != null) {
                    DropdownMenuItem(text = { Text("Mover para cima") }, onClick = { onMoveUp(); menuOpen = false })
                    DropdownMenuItem(text = { Text("Mover para baixo") }, onClick = { onMoveDown(); menuOpen = false })
                }
                if (playlists.isEmpty()) DropdownMenuItem(text = { Text("Crie uma playlist primeiro") }, onClick = { menuOpen = false }, enabled = false)
                playlists.forEach { playlist ->
                    val contains = track.uri in playlist.tracks
                    DropdownMenuItem(text = { Text(if (contains) "Remover de ${playlist.name}" else "Adicionar a ${playlist.name}") }, onClick = { onTogglePlaylistTrack(playlist.id); menuOpen = false })
                }
            }
        }
    }
}

private fun playTracks(player: MediaController?, tracks: List<Track>, selected: Track) {
    if (player == null) return
    val startIndex = tracks.indexOfFirst { it.uri == selected.uri }
    if (startIndex < 0) return
    val items = tracks.map { track ->
        MediaItem.Builder().setMediaId(track.uri).setUri(Uri.parse(track.uri))
            .setMediaMetadata(MediaMetadata.Builder().setTitle(track.title).setArtist(track.artist).setAlbumTitle(track.album).build())
            .build()
    }
    player.setMediaItems(items, startIndex, 0)
    player.prepare()
    player.play()
}

@Composable
private fun PlayerBar(player: MediaController, canShowOrigin: Boolean, onShowOrigin: () -> Unit) {
    var revision by remember(player) { mutableIntStateOf(0) }
    var position by remember(player) { mutableLongStateOf(0) }
    var showQueue by remember { mutableStateOf(false) }
    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onEvents(player: Player, events: Player.Events) { revision++ }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }
    LaunchedEffect(player) {
        while (true) {
            position = player.currentPosition.coerceAtLeast(0)
            delay(500)
        }
    }
    val current = remember(revision) { player.currentMediaItem }
    if (current == null) return
    val playing = remember(revision) { player.isPlaying }
    val shuffle = remember(revision) { player.shuffleModeEnabled }
    val repeat = remember(revision) { player.repeatMode }
    val duration = remember(revision) { player.duration.coerceAtLeast(0) }
    val playbackError = remember(revision) { player.playerError }
    val queue = remember(revision) { (0 until player.mediaItemCount).map { player.getMediaItemAt(it) } }
    if (showQueue) {
        AlertDialog(
            onDismissRequest = { showQueue = false },
            title = { Text("Fila de reprodução") },
            text = {
                LazyColumn(Modifier.fillMaxWidth().heightIn(max = 360.dp)) {
                    items(queue.size) { index ->
                        val item = queue[index]
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.weight(1f).clickable { player.seekTo(index, 0); player.play(); showQueue = false }) {
                                Text(item.mediaMetadata.title?.toString() ?: "Música", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(item.mediaMetadata.artist?.toString().orEmpty(), style = MaterialTheme.typography.bodySmall, maxLines = 1)
                            }
                            IconButton(onClick = { player.moveMediaItem(index, index - 1) }, enabled = index > 0, modifier = Modifier.size(36.dp)) { Icon(Icons.Default.KeyboardArrowUp, "Mover para cima") }
                            IconButton(onClick = { player.moveMediaItem(index, index + 1) }, enabled = index < queue.lastIndex, modifier = Modifier.size(36.dp)) { Icon(Icons.Default.KeyboardArrowDown, "Mover para baixo") }
                            IconButton(onClick = { player.removeMediaItem(index) }, modifier = Modifier.size(36.dp)) { Icon(Icons.Default.Delete, "Remover da fila") }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showQueue = false }) { Text("Fechar") } },
        )
    }
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.82f),
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = 8.dp,
    ) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(current.mediaMetadata.title?.toString() ?: "Música", fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(current.mediaMetadata.artist?.toString().orEmpty(), style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                TextButton(onClick = onShowOrigin, enabled = canShowOrigin) { Text("Ver origem") }
            }
            if (playbackError != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Não foi possível reproduzir este arquivo.", modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    TextButton(onClick = { player.prepare(); player.play() }) { Text("Tentar novamente") }
                }
            }
            Slider(value = if (duration > 0) (position.toFloat() / duration).coerceIn(0f, 1f) else 0f, onValueChange = { if (duration > 0) player.seekTo((it * duration).toLong()) }, enabled = duration > 0, modifier = Modifier.fillMaxWidth().height(28.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatDuration(position), style = MaterialTheme.typography.labelSmall)
                Text(formatDuration(duration), style = MaterialTheme.typography.labelSmall)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { player.shuffleModeEnabled = !shuffle }) { Icon(Icons.Default.Shuffle, "Reprodução aleatória", tint = if (shuffle) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) }
                IconButton(onClick = { player.seekToPreviousMediaItem() }, enabled = player.hasPreviousMediaItem()) { Icon(Icons.Default.SkipPrevious, "Anterior") }
                IconButton(onClick = { if (playing) player.pause() else player.play() }) { Icon(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow, if (playing) "Pausar" else "Reproduzir", modifier = Modifier.size(32.dp)) }
                IconButton(onClick = { player.seekToNextMediaItem() }, enabled = player.hasNextMediaItem()) { Icon(Icons.Default.SkipNext, "Próxima") }
                IconButton(onClick = { player.repeatMode = when (repeat) { Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL; Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE; else -> Player.REPEAT_MODE_OFF } }) {
                    Icon(if (repeat == Player.REPEAT_MODE_ONE) Icons.Default.RepeatOne else Icons.Default.Repeat, "Repetição", tint = if (repeat != Player.REPEAT_MODE_OFF) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = { showQueue = true }) { Icon(Icons.AutoMirrored.Filled.QueueMusic, "Fila de reprodução") }
            }
        }
    }
}

@Composable
private fun EmptyState(title: String, detail: String, action: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize().padding(32.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        action()
    }
}