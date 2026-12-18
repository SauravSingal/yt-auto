package dev.begati.youtubeauto

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** MP-01..05 (spec mini-player). */
class MiniPlayerTest {
    @Test
    fun `MP-01 Minimize replaces Home only on a watch page of YouTube`() {
        assertTrue(minimizeShown(onWatch = true, offline = false))
        assertFalse(minimizeShown(onWatch = false, offline = false))
        // A download plays from a page of its own: nothing to minimize.
        assertFalse(minimizeShown(onWatch = true, offline = true))
    }

    @Test
    fun `MP-02 off a video a minimized one adds Restore before Go to and settings`() {
        assertEquals(listOf("restore", "goto", "settings"), mapStrip(onWatch = false, hasNext = false, minimized = true))
        assertEquals(listOf("goto", "settings"), mapStrip(onWatch = false, hasNext = false, minimized = false))
    }

    @Test
    fun `MP-03 on a video the side strip does not change`() {
        assertEquals(listOf("previous", "next", "settings"), mapStrip(onWatch = true, hasNext = true, minimized = true))
    }

    @Test
    fun `MP-04 the minimized window is 16 by 9 in the page's bottom end corner`() {
        // 1280x720 page: 38% wide (486), 273 high, 25 px from the right and bottom edges.
        assertEquals(listOf(1280 - 486 - 25, 720 - 273 - 25, 486, 273), miniBounds(0, 0, 1280, 720))
        // Offset page (a media card beside it): measured from the page's own edges.
        val (x, y, w, h) = miniBounds(100, 20, 900, 500)
        assertTrue(x >= 100 && y >= 20 && x + w <= 900 && y + h <= 500)
    }
}
