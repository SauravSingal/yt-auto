package dev.begati.youtubeauto

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** DL-08 (spec offline-download). */
class FetchTest {
    @Test
    fun `DL-08 the next range starts at the bytes already written`() {
        val total = 25_000_000L
        // Nothing yet: the first 10 MB.
        assertEquals(0L..9_999_999L, nextRange(0, total))
        // Network dropped after 12,345 bytes: resume there, 10 MB on.
        assertEquals(12_345L..10_012_344L, nextRange(12_345, total))
        // The last chunk stops at the end of the file.
        assertEquals(20_000_000L..24_999_999L, nextRange(20_000_000, total))
        // Complete: nothing left to ask.
        assertNull(nextRange(total, total))
        // Size not known yet (before the first answer): a full chunk from where the file is.
        assertEquals(5L..10_000_004L, nextRange(5, Long.MAX_VALUE))
        assertEquals(10_000_000L, CHUNK)
    }
}
