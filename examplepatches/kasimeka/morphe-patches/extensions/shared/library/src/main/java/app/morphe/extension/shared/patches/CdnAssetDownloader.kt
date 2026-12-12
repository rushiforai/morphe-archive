package app.morphe.extension.shared.patches

import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.requests.isRedirectStatus
import app.morphe.extension.shared.requests.parseStrictHttps
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.net.UnknownHostException
import java.security.MessageDigest
import java.util.Collections
import java.util.Locale

/**
 * Downloads Google Fonts and AI/MDD model files from Google's CDNs: trusted hosts only, atomic
 * `.tmp` then rename, length and SHA-1 checks, retries with backoff, one download per file.
 */
object CdnAssetDownloader {
    private const val TAG = "CdnAssetDownloader"
    private const val BUFFER_SIZE = 16_384
    private const val DEFAULT_MAX_RETRIES = 10
    private const val MAX_REDIRECTS = 5
    private const val CONNECT_TIMEOUT_MS = 15_000
    private const val READ_TIMEOUT_MS = 60_000
    private const val USER_AGENT = "Mozilla/5.0 (Android; Mobile)"
    private const val DATA_DOWNLOAD_PATH_PART = "datadownload"
    private const val BYTE_MASK = 0xff
    private const val HEX_RADIX = 16
    private const val MILLIS_PER_SECOND = 1000L

    // Router DNS drops typically last 30-90 s; other network errors need only a short wait.
    private const val DNS_BACKOFF_MS = 35_000L
    private const val NET_BACKOFF_MS = 3_000L
    private const val VERIFY_BACKOFF_MS = 1_500L
    private const val DNS_FAILURE_MESSAGE = "No address associated with hostname"

    private val EXACT_HOSTS =
        setOf("gvt1.com", "gstatic.com", "dl.google.com", "googleapis.com", "googleusercontent.com")
    private val HOST_SUFFIXES =
        listOf(".gvt1.com", ".gstatic.com", ".googleapis.com", ".googleusercontent.com")
    private val SUCCESS_STATUS = 200..299

    private val activeDownloads: MutableSet<String> = Collections.synchronizedSet(HashSet())

    private data class Job(
        val url: String,
        val dest: File,
        val temp: File,
        val expectedSha1: String?,
    )

    private sealed interface Outcome {
        data object Done : Outcome

        data object RetryNow : Outcome

        data class RetryAfter(val waitMs: Long) : Outcome
    }

    @JvmStatic
    fun isTrustedCdnUrl(urlStr: String?): Boolean {
        val host = parseStrictHttps(urlStr)?.host?.lowercase(Locale.ROOT) ?: return false
        return host in EXACT_HOSTS || HOST_SUFFIXES.any { host.endsWith(it) }
    }

    /** The SHA-1 hex digest of [file], or null when it is missing, empty or unreadable. */
    @JvmStatic
    fun calculateSha1(file: File?): String? {
        if (file == null || !file.exists() || file.length() <= 0) return null
        return runCatching {
                val digest = MessageDigest.getInstance("SHA-1")
                file.inputStream().buffered().use { input ->
                    val buffer = ByteArray(BUFFER_SIZE)
                    generateSequence { input.read(buffer).takeIf { it >= 0 } }
                        .forEach { digest.update(buffer, 0, it) }
                }
                digest.digest().joinToString("") {
                    (it.toInt() and BYTE_MASK).toString(HEX_RADIX).padStart(2, '0')
                }
            }
            .getOrNull()
    }

    @JvmStatic
    fun download(urlStr: String?, destFile: File?): Boolean =
        download(urlStr, destFile, DEFAULT_MAX_RETRIES, null)

    @JvmStatic
    fun download(urlStr: String?, destFile: File?, expectedSha1: String?): Boolean =
        download(urlStr, destFile, DEFAULT_MAX_RETRIES, expectedSha1)

    /** Returns true when [destFile] ends up present and, if [expectedSha1] is given, matching. */
    @JvmStatic
    fun download(
        urlStr: String?,
        destFile: File?,
        maxRetries: Int,
        expectedSha1: String?,
    ): Boolean {
        if (urlStr.isNullOrEmpty() || destFile == null) return false
        if (isValidExisting(destFile, expectedSha1?.ifEmpty { null })) return true
        val pathKey = destFile.absolutePath
        if (!activeDownloads.add(pathKey)) {
            Logger.printDebug { "$TAG: Download already in progress for ${destFile.name}" }
            return false
        }
        val job = Job(urlStr, destFile, File("$pathKey.tmp"), expectedSha1?.ifEmpty { null })
        return try {
            destFile.parentFile?.let {
                it.mkdirs()
                unlockDirectory(it)
            }
            job.temp.delete()
            runAttempts(job, maxRetries)
        } finally {
            job.temp.delete()
            activeDownloads.remove(pathKey)
        }
    }

    /** Opens [dir] and its children to the app owner only (0700 / 0600). */
    @JvmStatic
    fun unlockOwnerDirectory(dir: File?) {
        if (dir == null || !dir.exists()) return
        runCatching {
            dir.grant(ownerOnly = true, executable = true)
            dir.listFiles()?.forEach { it.grant(ownerOnly = true, executable = it.isDirectory) }
        }
    }

    /** Opens [dir] and its children so downloads can write into them. */
    @JvmStatic
    fun unlockDirectory(dir: File?) {
        if (dir == null || !dir.exists()) return
        runCatching {
            openDataDownloadAncestors(dir)
            dir.grant(ownerOnly = false, executable = true)
            dir.listFiles()?.forEach { it.grant(ownerOnly = false, executable = it.isDirectory) }
        }
    }

    /** Makes [dir] and its files read-only so GMS does not delete them. */
    @JvmStatic
    fun lockDirectory(dir: File?) {
        if (dir == null || !dir.exists()) return
        runCatching {
            openDataDownloadAncestors(dir)
            dir.listFiles()?.forEach { it.lockReadOnly() }
            dir.lockReadOnly()
        }
    }

    private fun File.grant(ownerOnly: Boolean, executable: Boolean) {
        setReadable(true, ownerOnly)
        setWritable(true, ownerOnly)
        if (executable) {
            setExecutable(true, ownerOnly)
        }
    }

    private fun File.lockReadOnly() {
        setWritable(false, false)
        setReadable(true, false)
        setExecutable(true, false)
    }

    private fun openDataDownloadAncestors(dir: File) {
        generateSequence(dir) { it.parentFile }
            .takeWhile { DATA_DOWNLOAD_PATH_PART in it.absolutePath }
            .forEach { it.setExecutable(true, false) }
    }

    private fun isValidExisting(destFile: File, expectedSha1: String?): Boolean {
        if (!destFile.exists() || destFile.length() <= 0) return false
        if (expectedSha1 == null) return true
        val existingSha = calculateSha1(destFile)
        if (expectedSha1.equals(existingSha, ignoreCase = true)) return true
        Logger.printInfo {
            "$TAG: Corrupted file on disk: ${destFile.name} (expected $expectedSha1, got " +
                "$existingSha). Purging and re-downloading..."
        }
        destFile.delete()
        return false
    }

    private fun runAttempts(job: Job, maxRetries: Int): Boolean {
        for (attempt in 1..maxRetries) {
            val outcome =
                runCatching { attemptOnce(job, attempt, maxRetries) }
                    .getOrElse { failure ->
                        Logger.printInfo {
                            "$TAG: Error downloading ${job.dest.name} on attempt $attempt: ${failure.message}"
                        }
                        job.temp.delete()
                        Outcome.RetryAfter(backoffFor(failure, attempt))
                    }
            when (outcome) {
                Outcome.Done -> return true
                Outcome.RetryNow -> Unit
                is Outcome.RetryAfter ->
                    if (attempt < maxRetries) {
                        runCatching { Thread.sleep(outcome.waitMs) }
                    }
            }
        }
        return job.dest.exists() && job.dest.length() > 0
    }

    private fun backoffFor(failure: Throwable, attempt: Int): Long {
        val isDnsFailure =
            failure is UnknownHostException ||
                failure.message?.contains(DNS_FAILURE_MESSAGE) == true
        if (!isDnsFailure) return NET_BACKOFF_MS * attempt
        Logger.printInfo {
            "$TAG: DNS failure detected, waiting ${DNS_BACKOFF_MS / MILLIS_PER_SECOND}s before retry..."
        }
        return DNS_BACKOFF_MS
    }

    private fun attemptOnce(job: Job, attempt: Int, maxRetries: Int): Outcome {
        Logger.printDebug {
            "$TAG: Downloading ${job.dest.name} from ${job.url} (attempt $attempt/$maxRetries)"
        }
        val connection = openTrustedCdnConnection(job.url)
        return try {
            val status = connection.responseCode
            if (status in SUCCESS_STATUS) {
                verifyAndCommit(job, saveBody(connection, job.temp), connection.contentLengthLong)
            } else {
                Logger.printInfo {
                    "$TAG: HTTP $status while downloading ${job.dest.name} from ${job.url}"
                }
                Outcome.RetryNow
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun saveBody(connection: HttpURLConnection, target: File): Long =
        connection.inputStream.buffered().use { input ->
            FileOutputStream(target).use { input.copyTo(it, BUFFER_SIZE) }
        }

    private fun verifyAndCommit(job: Job, bytesRead: Long, expectedLength: Long): Outcome {
        val actualSha = job.expectedSha1?.let { calculateSha1(job.temp) }
        val problem =
            when {
                expectedLength > 0 && bytesRead != expectedLength ->
                    "Incomplete download for ${job.dest.name} (read $bytesRead of $expectedLength bytes)"
                job.expectedSha1 != null &&
                    !job.expectedSha1.equals(actualSha, ignoreCase = true) ->
                    "SHA-1 mismatch for ${job.dest.name} (expected ${job.expectedSha1}, got $actualSha)"
                else -> null
            }
        if (problem != null) {
            Logger.printInfo { "$TAG: $problem. Retrying..." }
            job.temp.delete()
            return Outcome.RetryAfter(VERIFY_BACKOFF_MS)
        }
        return commit(job)
    }

    private fun commit(job: Job): Outcome {
        if (!job.temp.exists() || job.temp.length() <= 0) return Outcome.RetryNow
        job.dest.delete()
        if (!job.temp.renameTo(job.dest)) {
            Logger.printInfo { "$TAG: Failed to rename temp file to ${job.dest.absolutePath}" }
            return Outcome.RetryNow
        }
        job.dest.setReadable(true, true)
        job.dest.setWritable(true, true)
        Logger.printInfo {
            "$TAG: Successfully downloaded ${job.dest.name} (${job.dest.length()} bytes)"
        }
        return Outcome.Done
    }

    private fun openTrustedCdnConnection(url: String): HttpURLConnection {
        var current = url
        repeat(MAX_REDIRECTS + 1) {
            if (!isTrustedCdnUrl(current)) {
                throw IOException("Blocked untrusted CDN URL or redirect")
            }
            val uri = URI.create(current)
            val connection =
                (uri.toURL().openConnection() as HttpURLConnection).apply {
                    setRequestProperty("User-Agent", USER_AGENT)
                    connectTimeout = CONNECT_TIMEOUT_MS
                    readTimeout = READ_TIMEOUT_MS
                    instanceFollowRedirects = false
                }
            val next =
                runCatching { redirectLocation(uri, connection) }
                    .onFailure { connection.disconnect() }
                    .getOrThrow()
            if (next == null) return connection
            connection.disconnect()
            current = next
        }
        throw IOException("Too many CDN redirects")
    }

    private fun redirectLocation(uri: URI, connection: HttpURLConnection): String? {
        if (!isRedirectStatus(connection.responseCode)) return null
        val location = connection.getHeaderField("Location")
        if (location.isNullOrEmpty()) throw IOException("Missing CDN redirect Location")
        return runCatching { uri.resolve(URI(location)).toString() }
            .getOrElse { throw IOException("Invalid CDN redirect Location", it) }
    }
}
