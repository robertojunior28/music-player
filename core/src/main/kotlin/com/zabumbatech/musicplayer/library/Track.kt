package com.zabumbatech.musicplayer.library

data class Track(
    val uri: String,
    val title: String,
    val artist: String,
    val album: String,
    val folder: String,
    val durationMs: Long,
    val albumId: Long,
)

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