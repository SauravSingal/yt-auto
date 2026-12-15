package dev.begati.youtubeauto

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** REDESIGN-01..14 (spec aa-redesign): Android Auto 18.3's redesign, rects measured on the DHU as left, top, right, bottom. */
class AaRedesignTest {
    @Test
    fun `REDESIGN-10 every car list icon uses the host's default color`() {
        val src = File("src/main/java/dev/begati/youtubeauto/CarScreens.kt").readText()
        val icons = Regex("""CarIcon\.Builder\([^\n]*""").findAll(src).map { it.value }.toList()
        assertTrue(icons.size >= 5)
        assertEquals(emptyList<String>(), icons.filterNot { ".setTint(CarColor.DEFAULT).build()" in it })
    }

    @Test
    fun `REDESIGN-04 a playing video leaves the strips unpinned`() {
        // The redesign is detected from the widest area: the bottom bar (800x480), the vertical bar (1280x720, full
        // screen and split), also when the first area is the split with the media card.
        assertTrue(redesign(800, 480, listOf(8, 8, 788, 384)))
        assertTrue(redesign(800, 480, listOf(8, 20, 468, 372)))
        assertTrue(redesign(1280, 720, listOf(180, 8, 1272, 712)))
        assertTrue(redesign(1280, 720, listOf(96, 8, 860, 712)))
        // The old host: margins only, a media card, no area yet.
        assertFalse(redesign(800, 400, listOf(12, 12, 788, 388)))
        assertFalse(redesign(800, 400, listOf(12, 12, 788, 200)))
        assertFalse(redesign(800, 400, listOf(336, 12, 788, 388)))
        assertFalse(redesign(800, 480, null))
        assertFalse(stripsPinned(onWatch = true, playing = true, carApi = 7))
        assertFalse(stripsPinned(onWatch = false, playing = true, carApi = 7))
    }

    @Test
    fun `REDESIGN-09 a stopped video keeps the strips pinned`() {
        assertTrue(stripsPinned(onWatch = true, playing = false, carApi = 7))
        assertFalse(stripsPinned(onWatch = true, playing = false, carApi = 3))
    }
}
