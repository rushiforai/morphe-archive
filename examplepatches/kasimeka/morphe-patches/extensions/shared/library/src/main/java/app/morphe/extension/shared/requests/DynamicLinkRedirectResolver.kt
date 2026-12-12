package app.morphe.extension.shared.requests

import java.net.HttpURLConnection
import java.net.URI
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import java.util.Locale

/**
 * Resolves Google Photos short dynamic links (`photos.app.goo.gl`) to their `photos.google.com`
 * target, from an embedded `?link=` or by following HTTPS redirects. Never sends credentials or
 * cookies and refuses redirects to non-Google hosts.
 */
object DynamicLinkRedirectResolver {
    private const val MAX_REDIRECTS = 5
    private const val TIMEOUT_MS = 10_000
    private const val HTTP_PORT = 80
    private const val HTTPS_PORT = 443
    private const val DEFAULT_PORT = -1
    private const val SHORT_LINK_HOST = "photos.app.goo.gl"
    private val PHOTOS_TARGET_HOSTS = setOf("photos.google.com", "photos.sandbox.google.com")
    private val SHORT_LINK_HOSTS = setOf(SHORT_LINK_HOST, "goo.gl")

    /** Returns the resolved https target, or null if [rawUrl] is not a safely resolvable link. */
    @JvmStatic
    fun resolve(rawUrl: String?): String? =
        parseInitial(rawUrl)?.let { resolveFrom(it, hopsLeft = MAX_REDIRECTS) }

    private fun resolveFrom(uri: URI, hopsLeft: Int): String? {
        val host = uri.host.lowercase(Locale.ROOT)
        val target =
            when {
                host in PHOTOS_TARGET_HOSTS -> uri.toString()
                host == SHORT_LINK_HOST -> extractQueryLink(uri)
                else -> null
            }
        if (target != null || host !in SHORT_LINK_HOSTS || hopsLeft == 0) return target
        // At most MAX_REDIRECTS deep.
        return fetchRedirectLocation(uri)?.let { resolveFrom(it, hopsLeft - 1) }
    }

    // Accepts only the short-link host, upgrading plain http on its default port to https.
    private fun parseInitial(value: String?): URI? {
        if (value.isNullOrEmpty()) return null
        val uri = runCatching { URI(value) }.getOrNull() ?: return null
        if (uri.rawUserInfo != null || !SHORT_LINK_HOST.equals(uri.host, ignoreCase = true)) {
            return null
        }
        return when (uri.scheme?.lowercase(Locale.ROOT)) {
            "https" -> uri.takeIf { it.port == DEFAULT_PORT || it.port == HTTPS_PORT }
            "http" ->
                uri.takeIf { it.port == DEFAULT_PORT || it.port == HTTP_PORT }
                    ?.let {
                        runCatching {
                                URI(
                                    "https",
                                    null,
                                    it.host,
                                    DEFAULT_PORT,
                                    it.rawPath,
                                    it.rawQuery,
                                    it.rawFragment,
                                )
                            }
                            .getOrNull()
                    }
            else -> null
        }
    }

    private fun extractQueryLink(uri: URI): String? =
        uri.rawQuery
            .orEmpty()
            .split('&')
            .asSequence()
            .filter { it.indexOf('=') > 0 && it.substringBefore('=') == "link" }
            .map { pair ->
                runCatching {
                        URLDecoder.decode(pair.substringAfter('='), StandardCharsets.UTF_8.name())
                    }
                    .getOrNull()
            }
            .takeWhile { it != null }
            .mapNotNull { parseStrictHttps(it) }
            .firstOrNull { it.host.lowercase(Locale.ROOT) in PHOTOS_TARGET_HOSTS }
            ?.toString()

    private fun fetchRedirectLocation(uri: URI): URI? {
        val connection =
            runCatching { uri.toURL().openConnection() as HttpURLConnection }.getOrNull()
                ?: return null
        return try {
            connection.connectTimeout = TIMEOUT_MS
            connection.readTimeout = TIMEOUT_MS
            connection.instanceFollowRedirects = false
            connection.requestMethod = "GET"
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Android; Mobile)")
            runCatching { redirectTarget(uri, connection) }.getOrNull()
        } finally {
            connection.disconnect()
        }
    }

    private fun redirectTarget(uri: URI, connection: HttpURLConnection): URI? {
        if (!isRedirectStatus(connection.responseCode)) return null
        val location = connection.getHeaderField("Location").orEmpty()
        if (location.isEmpty()) return null
        return parseStrictHttps(uri.resolve(URI(location)).toString())?.takeIf {
            val host = it.host.lowercase(Locale.ROOT)
            host in PHOTOS_TARGET_HOSTS || host in SHORT_LINK_HOSTS
        }
    }
}
