package com.zabumbatech.musicplayer.library

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class Playlist(val id: String, val name: String, val tracks: List<String>)

class LibraryStore(context: Context) {
    private val preferences = context.getSharedPreferences("library", Context.MODE_PRIVATE)

    fun playbackOrigin(): PlaybackOrigin? {
        val sectionName = preferences.getString("playback_origin_section", null) ?: return null
        val section = LibrarySection.entries.firstOrNull { it.name == sectionName } ?: return null
        return PlaybackOrigin(section, preferences.getString("playback_origin_group", null))
    }

    fun savePlaybackOrigin(origin: PlaybackOrigin) {
        preferences.edit().putString("playback_origin_section", origin.section.name)
            .putString("playback_origin_group", origin.group).apply()
    }

    fun favorites(): Set<String> = preferences.getStringSet("favorites", emptySet())?.toSet().orEmpty()

    fun saveFavorites(favorites: Set<String>) {
        preferences.edit().putStringSet("favorites", favorites.toSet()).apply()
    }

    fun playlists(): List<Playlist> = runCatching {
        val saved = JSONArray(preferences.getString("playlists", "[]"))
        (0 until saved.length()).map { index ->
            val item = saved.getJSONObject(index)
            val tracks = item.optJSONArray("tracks") ?: JSONArray()
            Playlist(
                id = item.getString("id"),
                name = item.getString("name"),
                tracks = (0 until tracks.length()).map { tracks.getString(it) },
            )
        }
    }.getOrDefault(emptyList())

    fun createPlaylist(name: String): List<Playlist> = playlists().let { existing ->
        val trimmed = name.trim()
        if (trimmed.isEmpty()) existing else save(existing + Playlist(UUID.randomUUID().toString(), trimmed, emptyList()))
    }

    fun deletePlaylist(id: String): List<Playlist> = save(playlists().filterNot { it.id == id })

    fun renamePlaylist(id: String, name: String): List<Playlist> = save(playlists().map { playlist ->
        if (playlist.id == id && name.isNotBlank()) playlist.copy(name = name.trim()) else playlist
    })

    fun moveTrack(id: String, uri: String, offset: Int): List<Playlist> = save(playlists().map { playlist ->
        if (playlist.id != id) playlist else {
            val index = playlist.tracks.indexOf(uri)
            playlist.copy(tracks = playlist.tracks.moveItem(index, index + offset))
        }
    })

    fun toggleTrack(id: String, uri: String): List<Playlist> = save(playlists().map { playlist ->
        if (playlist.id != id) playlist else playlist.copy(
            tracks = if (uri in playlist.tracks) playlist.tracks - uri else playlist.tracks + uri,
        )
    })

    private fun save(playlists: List<Playlist>): List<Playlist> {
        val data = JSONArray()
        playlists.forEach { playlist ->
            data.put(JSONObject().put("id", playlist.id).put("name", playlist.name).put("tracks", JSONArray(playlist.tracks)))
        }
        preferences.edit().putString("playlists", data.toString()).apply()
        return playlists
    }
}