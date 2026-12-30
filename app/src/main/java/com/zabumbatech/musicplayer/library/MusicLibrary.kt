package com.zabumbatech.musicplayer.library

import android.content.ContentUris
import android.content.Context
import android.os.Build
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MusicLibrary(private val context: Context) {
    suspend fun load(): List<Track> = withContext(Dispatchers.IO) {
        val audio = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val folderColumn = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Audio.Media.RELATIVE_PATH
        } else {
            @Suppress("DEPRECATION")
            MediaStore.Audio.Media.DATA
        }
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.ALBUM_ID,
            folderColumn,
        )
        val tracks = mutableListOf<Track>()
        context.contentResolver.query(
            audio, projection, "${MediaStore.Audio.Media.IS_MUSIC} != 0", null, null,
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val albumIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val pathColumn = cursor.getColumnIndexOrThrow(folderColumn)
            while (cursor.moveToNext()) {
                val path = cursor.getString(pathColumn).orEmpty()
                val folder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    path.trimEnd('/')
                } else {
                    path.substringBeforeLast('/', "")
                }
                tracks += Track(
                    uri = ContentUris.withAppendedId(audio, cursor.getLong(idColumn)).toString(),
                    title = cursor.getString(titleColumn).orEmpty().ifBlank { "Sem título" },
                    artist = cursor.getString(artistColumn).orEmpty().takeUnless { it == "<unknown>" || it.isBlank() } ?: "Artista desconhecido",
                    album = cursor.getString(albumColumn).orEmpty().takeUnless { it == "<unknown>" || it.isBlank() } ?: "Álbum desconhecido",
                    folder = folder.ifBlank { "Outras pastas" },
                    durationMs = cursor.getLong(durationColumn).coerceAtLeast(0),
                    albumId = cursor.getLong(albumIdColumn),
                )
            }
        }
        tracks.sortedBy { it.title.lowercase() }
    }
}