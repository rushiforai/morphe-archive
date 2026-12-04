// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.shared.oauth

import java.net.URI
import java.net.URLEncoder
import java.util.Base64

internal class OAuthConfig private constructor(val clientId: String, val redirect: String, val userAgent: String) {
    val basicAuthorization: String
        get() = "Basic " + Base64.getEncoder().encodeToString("$clientId:".toByteArray(Charsets.US_ASCII))

    val encodedRedirect: String
        get() = URLEncoder.encode(redirect, Charsets.UTF_8.name())

    companion object {
        // RedReader's public installed-app client, its registered redirect URI and the User-Agent it sends: the Spoof
        // client defaults, as in the Morphe bundle.
        const val DEFAULT_CLIENT_ID = "yH0aTnJEt6qUgGn835B4vg"
        const val DEFAULT_REDIRECT_URI = "redreader://rr_oauth_redir"
        const val DEFAULT_USER_AGENT = "org.quantumbadger.redreader/1.27"

        fun read(clientId: String?, redirect: String?, userAgent: String?): OAuthConfig {
            require(!clientId.isNullOrBlank() && !redirect.isNullOrBlank() && !userAgent.isNullOrBlank()) {
                "Enter OAuth client ID, Redirect URI and User-Agent."
            }
            require(clientId.matches(Regex("[A-Za-z0-9_-]+"))) { "OAuth client ID must be a public Reddit client ID." }
            val parsed = runCatching { URI(redirect) }.getOrNull()
            val scheme = parsed?.scheme?.lowercase()
            val web = scheme == "http" || scheme == "https"
            // Only a web callback names a DNS host. An app callback's authority is the app's own, and may hold an
            // underscore, as RedReader's rr_oauth_redir does, which a server authority can't.
            val uri = if (web) runCatching { parsed!!.parseServerAuthority() }.getOrNull() else parsed
            require(
                uri != null && scheme != null && !uri.isOpaque && uri.rawFragment == null &&
                    uri.rawUserInfo == null && uri.rawAuthority?.contains('@') != true &&
                    scheme !in setOf("about", "blob", "content", "data", "file", "intent", "javascript") &&
                    (if (web) uri.host != null else !uri.rawAuthority.isNullOrEmpty() || !uri.rawPath.isNullOrEmpty()) &&
                    redirect.all { it in '!'..'~' }
            ) {
                "Redirect URI must be an absolute HTTP(S) or app callback URI without user info or a fragment."
            }
            require(uri.rawQuery?.split('&')?.all { parameter ->
                val name = parameter.substringBefore('=')
                name.isNotEmpty() && '%' !in name && name !in setOf("state", "code", "error")
            } != false) { "The registered redirect query must leave state, code and error available for OAuth." }
            require(userAgent == userAgent.trim() && userAgent.all { it in ' '..'~' }) {
                "User-Agent must be printable ASCII without leading or trailing spaces."
            }
            return OAuthConfig(clientId, redirect, userAgent)
        }
    }
}
