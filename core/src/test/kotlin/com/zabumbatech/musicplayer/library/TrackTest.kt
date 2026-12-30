package com.zabumbatech.musicplayer.library

import org.junit.Assert.assertEquals
import org.junit.Test

class TrackTest {
    private val tracks = listOf(
        Track("content://1", "Azul", "Ana", "Sol", "Music/Rock", 0, 1),
        Track("content://2", "Luz", "Bia", "Lua", "Music/Jazz", 0, 2),
    )

    @Test
    fun `search matches title artist album and folder ignoring case`() {
        assertEquals(listOf(tracks[0]), tracks.search(" AZUL "))
        assertEquals(listOf(tracks[1]), tracks.search("bia"))
        assertEquals(listOf(tracks[0]), tracks.search("sol"))
        assertEquals(listOf(tracks[1]), tracks.search("jazz"))
        assertEquals(emptyList<Track>(), tracks.search("missing"))
        assertEquals(tracks, tracks.search("  "))
    }

    @Test
    fun `duration handles negative values and hours`() {
        assertEquals("0:00", formatDuration(-1))
        assertEquals("1:05", formatDuration(65_000))
        assertEquals("1:02:03", formatDuration(3_723_000))
    }

    @Test
    fun `moving entries preserves order and ignores invalid positions`() {
        assertEquals(listOf(2, 3, 1), listOf(1, 2, 3).moveItem(0, 2))
        assertEquals(listOf(3, 1, 2), listOf(1, 2, 3).moveItem(2, 0))
        assertEquals(listOf(1, 2, 3), listOf(1, 2, 3).moveItem(-1, 2))
        assertEquals(listOf(1, 2, 3), listOf(1, 2, 3).moveItem(1, 3))
    }

    @Test
    fun `folder labels use last two segments while keeping full paths as keys`() {
        val labels = folderLabels(listOf("Download/Musicas/Forro/Avioes", "Music/Rock", "Outras pastas"))
        assertEquals(FolderLabel("Avioes", "Forro"), labels["Download/Musicas/Forro/Avioes"])
        assertEquals(FolderLabel("Rock", "Music"), labels["Music/Rock"])
        assertEquals(FolderLabel("Outras pastas", ""), labels["Outras pastas"])
    }

    @Test
    fun `folder labels disambiguate matching final folders without merging them`() {
        val labels = folderLabels(listOf("Download/Festas/Forro/Avioes", "Music/Festas/Forro/Avioes"))
        assertEquals(FolderLabel("Avioes", "Download / Festas / Forro"), labels["Download/Festas/Forro/Avioes"])
        assertEquals(FolderLabel("Avioes", "Music / Festas / Forro"), labels["Music/Festas/Forro/Avioes"])
        assertEquals(2, labels.size)
    }

    @Test
    fun `playback origin follows current track when it changes`() {
        val track = tracks[1]
        assertEquals(PlaybackOrigin(LibrarySection.FOLDERS, "Music/Jazz"), PlaybackOrigin(LibrarySection.FOLDERS, "Music/Rock").resolve(track, emptySet(), emptyMap()))
        assertEquals(PlaybackOrigin(LibrarySection.ARTISTS, "Bia"), PlaybackOrigin(LibrarySection.ARTISTS, "Ana").resolve(track, emptySet(), emptyMap()))
        assertEquals(PlaybackOrigin(LibrarySection.ALBUMS, "Lua"), PlaybackOrigin(LibrarySection.ALBUMS, "Sol").resolve(track, emptySet(), emptyMap()))
        assertEquals(null, PlaybackOrigin(LibrarySection.SONGS).resolve(null, emptySet(), emptyMap()))
    }

    @Test
    fun `unavailable favorite or playlist falls back to actual folder`() {
        val track = tracks[0]
        val folder = PlaybackOrigin(LibrarySection.FOLDERS, track.folder)
        val playlist = PlaybackOrigin(LibrarySection.PLAYLISTS, "party")
        assertEquals(playlist, playlist.resolve(track, emptySet(), mapOf("party" to listOf(track.uri))))
        assertEquals(folder, playlist.resolve(track, emptySet(), emptyMap()))
        assertEquals(folder, playlist.resolve(track, emptySet(), mapOf("party" to listOf("other"))))
        assertEquals(folder, PlaybackOrigin(LibrarySection.FAVORITES).resolve(track, emptySet(), emptyMap()))
        assertEquals(PlaybackOrigin(LibrarySection.FAVORITES), PlaybackOrigin(LibrarySection.FAVORITES).resolve(track, setOf(track.uri), emptyMap()))
    }
}