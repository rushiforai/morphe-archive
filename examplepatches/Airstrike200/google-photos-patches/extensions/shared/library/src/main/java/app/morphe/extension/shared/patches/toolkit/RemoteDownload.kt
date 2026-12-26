package app.morphe.extension.shared.patches.toolkit

import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.requests.TrustedGoogleMedia
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.HttpURLConnection

/** One HTTP response for a media download. */
internal interface MediaResponse {
    @get:Throws(IOException::class) val code: Int
    val contentLength: Long

    fun header(name: String): String?

    @Throws(IOException::class) fun body(): InputStream

    fun disconnect()
}

/** A [MediaResponse] over a real connection. */
internal class HttpMediaResponse(private val connection: HttpURLConnection) : MediaResponse {
    override val code: Int
        get() = connection.responseCode

    override val contentLength: Long
        get() = connection.contentLengthLong

    override fun header(name: String): String? = connection.getHeaderField(name)

    override fun body(): InputStream = connection.inputStream

    override fun disconnect() = connection.disconnect()
}

/** Which token a download request carries. */
internal enum class DownloadAuth {
    /** The current token, refreshed when stale, attached up front while that keeps working. */
    USUAL,

    /** A newly fetched token, attached up front. */
    REFRESHED,

    /** No token. */
    NONE,
}

/** What a download needs from the engine: requests, pacing, progress and the stop flag. */
internal interface DownloadLink {
    val stopRequested: Boolean
    val hasToken: Boolean

    @Throws(IOException::class)
    fun open(url: String, offset: Long, auth: DownloadAuth): MediaResponse

    /** Requests without the token up front worked where ones with it did not. */
    fun dropPreAuth()

    fun throttled(retryAfter: String?)

    fun succeeded()

    fun received(bytes: Int)

    /** Throws once a download may no longer use the connection it is on. */
    @Throws(IOException::class) fun checkConnection() = Unit

    /** A pass moved real data, so earlier stalls no longer count. */
    fun steady()

    fun pause(millis: Long)
}

/**
 * Downloads one cloud item's original into its stage file, resuming with a range request after a
 * dropped connection and starting over once when the server will not resume.
 */
internal class RemoteDownload(
    private val link: DownloadLink,
    private val entry: ExportSessionLedger.Entry,
    private val stage: File,
) {
    private enum class Step {
        DONE,
        STOPPED,
        AGAIN,
    }

    /** What one pass over a response body did. */
    private sealed interface Pass {
        data class Copied(val bytes: Long) : Pass

        /** A stop was requested part way. */
        data object Stopped : Pass
    }

    private val url = downloadUrl(entry.item.remoteUrl, entry.isVideo)
    private val buffer = ByteArray(BUFFER_BYTES)
    private var written = 0L
    private var resumedFrom = 0L
    // The item's full length as the server stated it; null until a response states one.
    private var serverTotal: Long? = null
    private var resumes = 0
    private var restarts = 0
    private var refreshedAuth = false

    /** True once the stage file holds the whole item; false when stopped. */
    @Throws(IOException::class)
    fun run(): Boolean {
        if (alreadyStaged()) {
            return true
        }
        var step = Step.AGAIN
        while (step == Step.AGAIN && !link.stopRequested) {
            step = attempt()
        }
        return step == Step.DONE
    }

    private fun alreadyStaged(): Boolean {
        var existing = if (stage.exists()) stage.length() else 0L
        val expected = entry.expectedBytes
        if (expected != null && existing > expected) {
            stage.delete()
            existing = 0L
        }
        written = existing
        resumedFrom = existing
        entry.progressed(existing)
        return existing == expected
    }

    private fun attempt(): Step =
        try {
            val response = respond()
            try {
                receive(response)
            } finally {
                response.disconnect()
            }
        } catch (e: IOException) {
            recover(e)
        }

    private fun respond(): MediaResponse {
        var response = link.open(url, written, DownloadAuth.USUAL)
        if (response.code in AUTH_REJECTED && !refreshedAuth && link.hasToken) {
            response.disconnect()
            refreshedAuth = true
            response = link.open(url, written, DownloadAuth.REFRESHED)
        }
        if (response.code in TOKEN_REJECTED && link.hasToken) {
            response.disconnect()
            response = link.open(url, written, DownloadAuth.NONE)
            if (response.code < HTTP_BAD_REQUEST) {
                link.dropPreAuth()
            }
        }
        return response
    }

    private fun receive(response: MediaResponse): Step {
        val code = response.code
        val afterRange =
            if (written > 0L && code == HTTP_RANGE_NOT_SATISFIABLE) {
                rangeNotSatisfiable(response)
            } else {
                null
            }
        return afterRange ?: stream(response, code)
    }

    private fun rangeNotSatisfiable(response: MediaResponse): Step? {
        // Either the stage already holds everything, or it is stale: start over once.
        val total = ToolkitBatchPlanner.parseContentRangeTotal(response.header("Content-Range"))
        return when {
            total != null && written >= total -> {
                entry.sizeKnown(written)
                Step.DONE
            }
            restarts < 1 -> {
                restarts++
                stage.delete()
                startOver()
                serverTotal = null
                Step.AGAIN
            }
            else -> {
                null
            }
        }
    }

    private fun stream(response: MediaResponse, code: Int): Step {
        failOnError(response, code)
        link.succeeded()
        val append = written > 0L && code == HTTP_PARTIAL
        if (written > 0L && !append) {
            if (restarts >= 1) {
                throw IOException("Server did not support range resume (HTTP $code)")
            }
            restarts++
            startOver()
        }
        updateTotal(response, append)
        return when (val pass = copy(response.body(), append)) {
            Pass.Stopped -> Step.STOPPED
            is Pass.Copied ->
                if (ToolkitBatchPlanner.isTransferComplete(written, serverTotal)) {
                    entry.sizeKnown(written)
                    Step.DONE
                } else {
                    retryTruncated(pass.bytes)
                    Step.AGAIN
                }
        }
    }

    private fun failOnError(response: MediaResponse, code: Int) {
        if (code == HTTP_TOO_MANY_REQUESTS || code == HTTP_UNAVAILABLE) {
            val retryAfter = response.header("Retry-After")
            Logger.printInfo { "Throttled by Google: HTTP $code, Retry-After $retryAfter" }
            link.throttled(retryAfter)
            throw TrustedGoogleMedia.DownloadException(
                TrustedGoogleMedia.Reason.RATE_LIMITED,
                "HTTP $code",
            )
        }
        if (code >= HTTP_BAD_REQUEST) {
            val reason =
                if (code in AUTH_REJECTED) {
                    TrustedGoogleMedia.Reason.AUTH_FAILED
                } else {
                    TrustedGoogleMedia.Reason.HTTP_ERROR
                }
            throw TrustedGoogleMedia.DownloadException(reason, "HTTP $code")
        }
    }

    private fun updateTotal(response: MediaResponse, append: Boolean) {
        val length = response.contentLength
        if (!append) {
            serverTotal = length.takeIf { it > 0L }
            if (length > 0L) {
                entry.sizeKnown(length)
            }
            return
        }
        val rangeTotal =
            ToolkitBatchPlanner.parseContentRangeTotal(response.header("Content-Range"))
        if (rangeTotal != null) {
            serverTotal = rangeTotal
            entry.sizeKnown(rangeTotal)
        } else if (length > 0L && serverTotal == null) {
            serverTotal = written + length
        }
    }

    private fun copy(body: InputStream, append: Boolean): Pass = body.use { input ->
        FileOutputStream(stage, append).use { output -> pump(input, output) }
    }

    private fun pump(input: InputStream, output: OutputStream): Pass {
        var pass = 0L
        var read = input.read(buffer)
        while (read > 0) {
            if (link.stopRequested) {
                entry.progressed(written)
                return Pass.Stopped
            }
            output.write(buffer, 0, read)
            written += read
            pass += read
            entry.progressed(written)
            link.received(read)
            link.checkConnection()
            read = input.read(buffer)
        }
        return Pass.Copied(pass)
    }

    private fun retryTruncated(pass: Long) {
        if (pass >= STEADY_PASS_BYTES) {
            resumes = 0
            link.steady()
        }
        if (resumes >= MAX_RESUMES) {
            throw IOException("Truncated download at $written / ${serverTotal ?: "unknown"} bytes")
        }
        resumes++
        link.pause(minOf(MAX_TRUNCATED_PAUSE_MS, TRUNCATED_PAUSE_STEP_MS * resumes))
    }

    private fun recover(e: IOException): Step {
        // A dropped connection that still made progress resumes from where it stopped.
        val resumable =
            e !is TrustedGoogleMedia.DownloadException &&
                NetworkErrors.isTransient(e) &&
                resumes < MAX_RESUMES &&
                written > resumedFrom
        return when {
            link.stopRequested -> {
                Step.STOPPED
            }
            !resumable -> {
                throw e
            }
            else -> {
                resumes++
                resumedFrom = written
                link.pause(DROPPED_PAUSE_MS)
                Step.AGAIN
            }
        }
    }

    private fun startOver() {
        written = 0L
        resumedFrom = 0L
        entry.progressed(0L)
    }

    companion object {
        private const val BUFFER_BYTES = 256 * 1024
        private const val MAX_RESUMES = 8
        private const val STEADY_PASS_BYTES = 64L * 1024L
        private const val TRUNCATED_PAUSE_STEP_MS = 1000L
        private const val MAX_TRUNCATED_PAUSE_MS = 4000L
        private const val DROPPED_PAUSE_MS = 1500L
        private const val HTTP_PARTIAL = 206
        private const val HTTP_BAD_REQUEST = 400
        private const val HTTP_RANGE_NOT_SATISFIABLE = 416
        private const val HTTP_TOO_MANY_REQUESTS = 429
        private const val HTTP_UNAVAILABLE = 503
        private val AUTH_REJECTED = setOf(401, 403)
        private val TOKEN_REJECTED = setOf(400, 401, 403, 404)

        /** Photos' original-quality download URL: `=d` for photos, `=dv` for videos. */
        @JvmStatic
        fun downloadUrl(remoteUrl: String, isVideo: Boolean): String =
            remoteUrl.substringBefore('=') + if (isVideo) "=dv" else "=d"
    }
}
