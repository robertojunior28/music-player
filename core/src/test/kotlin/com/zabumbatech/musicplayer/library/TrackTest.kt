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
}