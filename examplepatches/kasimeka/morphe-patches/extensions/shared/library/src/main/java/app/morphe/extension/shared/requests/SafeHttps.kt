@file:JvmName("SafeHttps")

package app.morphe.extension.shared.requests

import java.net.URI

private const val HTTPS_PORT = 443
private const val DEFAULT_PORT = -1
private val REDIRECT_STATUS_CODES = setOf(301, 302, 303, 307, 308)

/** Parses [value] as an https URL on the default port without user info, or returns null. */
fun parseStrictHttps(value: String?): URI? {
    if (value.isNullOrEmpty()) return null
    val uri = runCatching { URI(value) }.getOrNull() ?: return null
    val safe =
        uri.scheme.equals("https", ignoreCase = true) &&
            uri.host != null &&
            uri.rawUserInfo == null &&
            (uri.port == DEFAULT_PORT || uri.port == HTTPS_PORT)
    return if (safe) uri else null
}

fun isRedirectStatus(status: Int): Boolean = status in REDIRECT_STATUS_CODES
