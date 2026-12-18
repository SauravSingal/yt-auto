package dev.begati.youtubeauto

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** PLB-01..07 (spec playlist-button). */
class PlaylistButtonTest {
    private val mix = "https://m.youtube.com/watch?v=kJQP7kiw5Fk&list=RDkJQP7kiw5Fk"
    private val video = "https://m.youtube.com/watch?v=kJQP7kiw5Fk"
    private val home = "https://m.youtube.com/"

    @Test
    fun `PLB-01 a video in a list gets the playlist button before settings`() {
        assertEquals(listOf("previous", "next", "playlist", "settings"), mapStrip(onWatch = true, hasNext = true, inList = true))
        assertEquals(listOf("previous", "playlist", "settings"), mapStrip(onWatch = true, hasNext = false, inList = true))
    }

    @Test
    fun `PLB-02 no playlist button outside a list`() {
        assertEquals(listOf("previous", "next", "settings"), mapStrip(onWatch = true, hasNext = true, inList = false))
        assertEquals(listOf("goto", "settings"), mapStrip(onWatch = false, hasNext = true, inList = false))
    }

    @Test
    fun `PLB-04 entering or leaving a list rebuilds the side strip`() {
        assertTrue(stripStale(mix, watch = true, inList = false)) // video outside a list -> same video in a mix
        assertTrue(stripStale(video, watch = true, inList = true)) // mix -> video outside a list
        assertTrue(stripStale(home, watch = true, inList = true)) // mix -> off a video
        assertFalse(stripStale(mix, watch = true, inList = true))
        assertFalse(stripStale(video, watch = true, inList = false))
        assertFalse(stripStale(home, watch = false, inList = false))
    }

    private val videos = (1..10).map { PlaylistVideo("vid%08d".format(it), "Title $it", "Channel $it") }

    @Test
    fun `PLB-06 the list starts at the playing video even when it fits`() {
        assertEquals(videos.subList(4, 10), playlistWindow(videos, playing = videos[4].id, limit = 50))
        assertEquals(videos.subList(4, 7), playlistWindow(videos, playing = videos[4].id, limit = 3))
        assertEquals(videos.subList(9, 10), playlistWindow(videos, playing = videos[9].id, limit = 50))
        assertEquals(videos, playlistWindow(videos, playing = videos[0].id, limit = 50))
    }

    @Test
    fun `PLB-07 an unknown playing video starts the list at the top`() {
        assertEquals(videos, playlistWindow(videos, playing = null, limit = 50))
        assertEquals(videos, playlistWindow(videos, playing = "zzzzzzzzzzz", limit = 50))
        assertEquals(videos.subList(0, 3), playlistWindow(videos, playing = "zzzzzzzzzzz", limit = 3))
    }
}
