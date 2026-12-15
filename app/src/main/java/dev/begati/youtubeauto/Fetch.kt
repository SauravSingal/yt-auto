package dev.begati.youtubeauto

import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

// Offline downloads: one stream to a .part file, in Range chunks (YouTube cuts long plain GETs), resumable from
// whatever the .part already holds.

internal const val CHUNK = 10_000_000L

/** The next byte range to ask for, from the bytes already written; null when the file is complete. */
internal fun nextRange(have: Long, total: Long, chunk: Long = CHUNK): LongRange? =
    if (have >= total) null else have until minOf(have + chunk, total)

/** HTTP 403 mid-download: the stream link expired; the caller asks NewPipe for new links once and calls again. */
internal class LinkExpired : IOException("HTTP 403")

/**
 * Appends [url] to [file] until it is complete. [onProgress] gets (bytes written, total) and may throw to stop.
 * A dropped network throws IOException; calling again resumes from file.length().
 */
internal fun fetch(url: String, file: File, onProgress: (Long, Long) -> Unit) {
    var total = Long.MAX_VALUE // known after the first answer's Content-Range
    while (true) {
        val range = nextRange(file.length(), total) ?: return
        val c = URL(url).openConnection() as HttpURLConnection
        try {
            c.connectTimeout = 15_000
            c.readTimeout = 30_000
            c.setRequestProperty("Range", "bytes=${range.first}-${range.last}")
            when (c.responseCode) {
                206 -> {}
                416 -> return // asked past the end: the .part already holds everything
                403 -> throw LinkExpired()
                else -> throw IOException("HTTP ${c.responseCode}")
            }
            total = c.getHeaderField("Content-Range")?.substringAfterLast('/')?.toLongOrNull()
                ?: throw IOException("no Content-Range")
            var have = file.length()
            FileOutputStream(file, true).use { out ->
                c.inputStream.use { inp ->
                    val buf = ByteArray(64 * 1024)
                    while (true) {
                        val n = inp.read(buf)
                        if (n < 0) break
                        out.write(buf, 0, n)
                        have += n
                        onProgress(have, total)
                    }
                }
            }
        } finally {
            c.disconnect()
        }
    }
}
