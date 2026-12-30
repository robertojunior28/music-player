package com.zabumbatech.musicplayer.library

import java.util.Locale

data class Track(
    val uri: String,
    val title: String,
    val artist: String,
    val album: String,
    val folder: String,
    val durationMs: Long,
    val albumId: Long,
)

data class FolderLabel(val name: String, val parent: String)

enum class LibrarySection { SONGS, FOLDERS, ARTISTS, ALBUMS, FAVORITES, PLAYLISTS }

data class PlaybackOrigin(val section: LibrarySection, val group: String? = null)

fun PlaybackOrigin.resolve(
    track: Track?,
    favorites: Set<String>,
    playlists: Map<String, List<String>>,
): PlaybackOrigin? {
    track ?: return null
    val folder = PlaybackOrigin(LibrarySection.FOLDERS, track.folder)
    return when (section) {
        LibrarySection.SONGS -> this
        LibrarySection.FOLDERS -> folder
        LibrarySection.ARTISTS -> PlaybackOrigin(section, track.artist)
        LibrarySection.ALBUMS -> PlaybackOrigin(section, track.album)
        LibrarySection.FAVORITES -> if (track.uri in favorites) this else folder
        LibrarySection.PLAYLISTS -> if (group != null && track.uri in playlists[group].orEmpty()) this else folder
    }
}

fun folderLabels(paths: Collection<String>): Map<String, FolderLabel> {
    val segments = paths.distinct().associateWith { path -> path.split('/').filter { it.isNotBlank() } }
    val depths = segments.mapValues { (_, parts) -> parts.size.coerceAtMost(2) }.toMutableMap()
    var labels: Map<String, String>
    while (true) {
        labels = segments.mapValues { (path, parts) -> parts.takeLast(depths.getValue(path)).joinToString(" / ") }
        val duplicates = labels.keys.groupBy { labels.getValue(it).lowercase(Locale.ROOT) }.values.filter { it.size > 1 }
        var changed = false
        duplicates.flatten().forEach { path ->
            if (depths.getValue(path) < segments.getValue(path).size) {
                depths[path] = depths.getValue(path) + 1
                changed = true
            }
        }
        if (!changed) break
    }
    return segments.mapValues { (path, parts) ->
        val displayParts = parts.takeLast(depths.getValue(path))
        FolderLabel(displayParts.lastOrNull() ?: path, displayParts.dropLast(1).joinToString(" / "))
    }
}

fun List<Track>.search(query: String): List<Track> {
    val term = query.trim()
    if (term.isEmpty()) return this
    return filter { track ->
        listOf(track.title, track.artist, track.album, track.folder)
            .any { it.contains(term, ignoreCase = true) }
    }
}

fun <T> List<T>.moveItem(from: Int, to: Int): List<T> {
    if (from !in indices || to !in indices || from == to) return this
    return toMutableList().apply { add(to, removeAt(from)) }
}

fun formatDuration(durationMs: Long): String {
    val totalSeconds = durationMs.coerceAtLeast(0) / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%d:%02d".format(minutes, seconds)
    }
}