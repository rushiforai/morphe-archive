package app.morphe.extension.shared.requests

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.util.Locale

/** URL checks shared by authenticated downloads and the Photos WebView. */
object TrustedGoogleMedia {
    private const val MAX_REDIRECTS = 5
    private const val CONNECT_TIMEOUT_MS = 15_000
    private const val READ_TIMEOUT_MS = 60_000
    private const val USER_AGENT = "Mozilla/5.0 (Android; Mobile)"
    private val AUTH_CHALLENGES = setOf(401, 403)
    private val EXACT_MEDIA_HOSTS =
        setOf(
            "googleusercontent.com",
            "photos.google.com",
            "photos.googleapis.com",
            "lh3.google.com",
        )

    enum class Reason {
        UNTRUSTED_HOST,
        REDIRECT_BLOCKED,
        AUTH_FAILED,
        HTTP_ERROR,
        RATE_LIMITED,
    }

    class DownloadException(@JvmField val reason: Reason, message: String) :
        IOException("$reason: $message")

    private data class Request(
        val token: String?,
        val rangeStart: Long,
        val preAttachToken: Boolean,
        val credentialHost: String,
    )

    private sealed interface Hop {
        data class Arrived(val connection: HttpURLConnection) : Hop

        data class Redirected(val location: String) : Hop
    }

    @JvmStatic
    fun isHost(value: String?, host: String): Boolean =
        host.equals(parseStrictHttps(value)?.host, ignoreCase = true)

    @JvmStatic
    fun isMediaUrl(value: String?): Boolean =
        parseStrictHttps(value)?.host?.lowercase(Locale.ROOT)?.let(::isMediaHost) == true

    /**
     * Validates every redirect before opening a connection or attaching credentials. With
     * [preAttachToken], `Authorization: Bearer` goes out on the first request to the initial host
     * instead of after a 401/403; [rangeStart] above zero asks for a byte-range resume.
     */
    @JvmStatic
    @JvmOverloads
    @Throws(IOException::class)
    fun open(
        value: String?,
        token: String?,
        rangeStart: Long = 0L,
        preAttachToken: Boolean = false,
    ): HttpURLConnection {
        val request =
            Request(token, rangeStart, preAttachToken, parseStrictHttps(value)?.host.orEmpty())
        var current = value
        repeat(MAX_REDIRECTS + 1) {
            when (val hop = follow(trustedUri(current), request)) {
                is Hop.Arrived -> return hop.connection
                is Hop.Redirected -> current = hop.location
            }
        }
        throw DownloadException(Reason.REDIRECT_BLOCKED, "too many redirects")
    }

    private fun isMediaHost(host: String): Boolean =
        host in EXACT_MEDIA_HOSTS || host.endsWith(".googleusercontent.com")

    private fun trustedUri(value: String?): URI =
        parseStrictHttps(value)?.takeIf { isMediaHost(it.host.lowercase(Locale.ROOT)) }
            ?: throw DownloadException(
                Reason.UNTRUSTED_HOST,
                "update the patch if Google changed its media host",
            )

    private fun follow(uri: URI, request: Request): Hop {
        val canAttach =
            !request.token.isNullOrEmpty() &&
                request.credentialHost.equals(uri.host, ignoreCase = true)
        val connection = authenticated(uri, request, canAttach)
        return runCatching { hopFrom(uri, connection) }
            .onFailure { connection.disconnect() }
            .getOrThrow()
    }

    // Credentials go out only after the host asks for them, unless the caller pre-attaches.
    private fun authenticated(uri: URI, request: Request, canAttach: Boolean): HttpURLConnection {
        val first = openSingleConnection(uri, request, request.preAttachToken && canAttach)
        val challenged =
            !request.preAttachToken &&
                canAttach &&
                runCatching { first.responseCode }.onFailure { first.disconnect() }.getOrThrow() in
                    AUTH_CHALLENGES
        if (!challenged) return first
        first.disconnect()
        return openSingleConnection(uri, request, attachAuth = true)
    }

    private fun hopFrom(uri: URI, connection: HttpURLConnection): Hop {
        if (!isRedirectStatus(connection.responseCode)) return Hop.Arrived(connection)
        val location =
            connection.getHeaderField("Location")
                ?: throw DownloadException(Reason.REDIRECT_BLOCKED, "missing redirect location")
        val next =
            runCatching { uri.resolve(URI(location)).toString() }
                .getOrElse {
                    throw DownloadException(Reason.REDIRECT_BLOCKED, "invalid redirect location")
                }
        connection.disconnect()
        return Hop.Redirected(next)
    }

    private fun openSingleConnection(
        uri: URI,
        request: Request,
        attachAuth: Boolean,
    ): HttpURLConnection =
        (uri.toURL().openConnection() as HttpURLConnection).apply {
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            instanceFollowRedirects = false
            setRequestProperty("User-Agent", USER_AGENT)
            if (attachAuth && !request.token.isNullOrEmpty()) {
                setRequestProperty("Authorization", "Bearer ${request.token}")
            }
            if (request.rangeStart > 0L) {
                setRequestProperty("Range", "bytes=${request.rangeStart}-")
            }
        }
}
