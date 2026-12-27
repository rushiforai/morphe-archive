package tw.pamogug.manager.microg

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

enum class Problem {
    NO_SPACE,
    /** The connection broke; what has arrived is kept and the next try goes on from there. */
    CONNECTION,
    /** An address, or one it led to, is not HTTPS. */
    INSECURE,
    /** The server does not have the file, or refuses it. */
    REFUSED,
    /** Not the pinned file: size or SHA-256 differ. */
    CORRUPT,
    /** The pinned file, but not the app, version or signer that was expected. */
    WRONG_APP,
}

class DownloadException(val problem: Problem, cause: Throwable? = null) : Exception(problem.name, cause)

/** Fetches one [Release] into [part] and goes on where an earlier attempt stopped. Runs on the calling thread. */
class Downloader(
    private val release: Release,
    private val part: File,
    private val retryDelayMs: Long = 2000,
    private val timeoutMs: Int = 20_000,
    private val connect: (URL) -> HttpURLConnection = { it.openConnection() as HttpURLConnection },
) {
    @Volatile private var open: HttpURLConnection? = null
    @Volatile private var closed = false

    /** Ends a read that is waiting for data, after the job was cancelled. No new connection is opened. */
    fun close() {
        closed = true
        open?.disconnect()
    }

    /** Returns when [part] has the full size; what it holds is for [verify] to judge. */
    suspend fun run(progress: (Long) -> Unit) {
        var failures = 0
        while (part.length() < release.size) {
            val before = part.length()
            try {
                attempt(progress)
                if (part.length() < release.size) throw IOException("Ended early")
            } catch (e: IOException) {
                currentCoroutineContext().ensureActive()
                failures = if (part.length() > before) 1 else failures + 1
                if (failures >= ATTEMPTS) throw DownloadException(Problem.CONNECTION, e)
                delay(retryDelayMs * failures)
            } finally {
                open?.disconnect()
                open = null
            }
        }
        if (part.length() > release.size) throw DownloadException(Problem.CORRUPT)
    }

    private suspend fun attempt(progress: (Long) -> Unit) {
        val have = part.length()
        val connection = follow(have)
        val resumed = when (val code = connection.responseCode) {
            HttpURLConnection.HTTP_OK -> false
            HttpURLConnection.HTTP_PARTIAL -> connection.getHeaderField("Content-Range").orEmpty().startsWith("bytes $have-")
                .also { if (!it) throw DownloadException(Problem.REFUSED) }
            // What is there does not fit the server's file, so the next attempt starts over.
            416 -> { part.delete(); throw IOException("Range refused") }
            408, 429, in 500..599 -> throw IOException("HTTP $code")
            else -> throw DownloadException(Problem.REFUSED)
        }
        var total = if (resumed) have else 0
        progress(total)
        val context = currentCoroutineContext()
        connection.inputStream.use { from ->
            FileOutputStream(part, resumed).use { to ->
                val buffer = ByteArray(1 shl 16)
                while (true) {
                    val n = from.read(buffer)
                    if (n < 0 || !context.isActive) break
                    to.write(buffer, 0, n)
                    total += n
                    if (total > release.size) throw DownloadException(Problem.CORRUPT)
                    progress(total)
                }
            }
        }
        context.ensureActive()
    }

    /** Java follows redirects from HTTPS to HTTPS by itself, but would not tell of a refused one. */
    private fun follow(have: Long): HttpURLConnection {
        var url = URL(release.url)
        repeat(REDIRECTS) {
            if (url.protocol != "https") throw DownloadException(Problem.INSECURE)
            val connection = connect(url)
            open = connection
            if (closed) throw IOException("Closed")
            connection.instanceFollowRedirects = false
            connection.connectTimeout = timeoutMs
            connection.readTimeout = timeoutMs
            // Android's own names the phone's model and build.
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 10; K)")
            connection.setRequestProperty("Accept-Encoding", "identity")
            if (have > 0) connection.setRequestProperty("Range", "bytes=$have-")
            if (connection.responseCode !in REDIRECT_CODES) return connection
            val location = connection.getHeaderField("Location") ?: throw DownloadException(Problem.REFUSED)
            connection.disconnect()
            url = URL(url, location)
        }
        throw DownloadException(Problem.REFUSED)
    }

    private companion object {
        const val ATTEMPTS = 4
        const val REDIRECTS = 6
        val REDIRECT_CODES = setOf(301, 302, 303, 307, 308)
    }
}
