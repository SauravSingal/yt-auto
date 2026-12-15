package dev.begati.youtubeauto

import java.io.File
import org.junit.Assert.assertEquals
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
}
