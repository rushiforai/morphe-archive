package app.neptune.diag

import android.util.Log
import java.io.ByteArrayInputStream
import java.io.IOException
import java.io.InputStream
import java.net.URLConnection

/**
 * Discord's native views load an icon given as a web link (what Icon packs hand them) with a bare connect() and
 * getInputStream() in a coroutine, so a link that answers 404, or no network at all, crashes Discord. Those two calls
 * come here instead: a failed fetch gives a transparent 1x1 PNG, so the icon is left empty and Discord keeps running.
 *
 * Parameters are nullable so the compiler adds no null checks: the host's Kotlin helpers are obfuscated.
 */
object RemoteIcons {
    private val EMPTY_PNG = byteArrayOf(
        -119, 80, 78, 71, 13, 10, 26, 10, 0, 0, 0, 13, 73, 72, 68, 82, 0, 0, 0, 1, 0, 0, 0, 1, 8, 6, 0, 0, 0, 31, 21, -60,
        -119, 0, 0, 0, 13, 73, 68, 65, 84, 120, -38, 99, 96, 96, 96, 96, 0, 0, 0, 5, 0, 1, 122, -88, 87, 80, 0, 0, 0, 0,
        73, 69, 78, 68, -82, 66, 96, -126)

    /** A failed connect is left for [inputStream], which tries again and then falls back. */
    @JvmStatic
    fun connect(connection: URLConnection?) {
        try {
            connection?.connect()
        } catch (_: IOException) {
        }
    }

    @JvmStatic
    fun inputStream(connection: URLConnection?): InputStream {
        try {
            val stream = connection?.getInputStream()
            if (stream != null) return stream
        } catch (e: IOException) {
            Log.w("Neptune", "Couldn't load icon " + connection?.url + ": " + e)
        }
        return ByteArrayInputStream(EMPTY_PNG)
    }
}
