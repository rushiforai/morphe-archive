// SPDX-License-Identifier: AGPL-3.0-or-later
// Named like every patch's fingerprint file, however many it holds.
@file:Suppress("ktlint:standard:filename")

package app.edbfi.patches.syncforreddit.api.spoofclient

import app.edbfi.patches.shared.hasFlags
import app.edbfi.patches.shared.string
import app.edbfi.patches.syncforreddit.declaredIn
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method

internal const val SSL_API = "https://ssl.reddit.com/api/v1/"

/** Whether the method loads a string literal that [predicate] accepts. */
private fun Method.holdsString(predicate: (String) -> Boolean) = implementation?.instructions?.any { it.string?.let(predicate) == true } == true

/** `OAuthLoginHelper` returns the redirect URI used by the authorize URL, the WebView catch and the token exchange. */
internal object RedirectUriFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("http://redditsync/auth"),
    custom = declaredIn("OAuthLoginHelper.java") { it.hasFlags(AccessFlags.PUBLIC, AccessFlags.STATIC) },
)

/** `OAuthLoginHelper` checks whether a URL the login WebView loads is the redirect URI: whether it starts with it. */
internal object RedirectCheckFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(methodCall(definingClass = "Ljava/lang/String;", name = "startsWith")),
    custom = declaredIn("OAuthLoginHelper.java") { it.hasFlags(AccessFlags.PUBLIC, AccessFlags.STATIC) },
)

/**
 * The login WebView's callback, which takes Reddit's answer to the login: it checks the URL with `OAuthLoginHelper`,
 * then the state, then reads the code and the error.
 */
internal object LoginCallbackFingerprint : Fingerprint(
    name = "shouldOverrideUrlLoading",
    returnType = "Z",
    parameters = listOf("Landroid/webkit/WebView;", "Ljava/lang/String;"),
    strings = listOf("state", "code", "error"),
    custom = declaredIn("OAuthLoginFragment.java"),
)

/** `OAuthAccessTokenRequest` builds the form that exchanges the login code for tokens. */
internal object CodeExchangeFingerprint : Fingerprint(
    name = "getBody",
    returnType = "[B",
    parameters = listOf(),
    strings = listOf("grant_type=authorization_code&code=", "&redirect_uri="),
    custom = declaredIn("OAuthAccessTokenRequest.java"),
)

/** `OAuthLoginHelper` builds the Basic authorization header every token request sends: apart from OkHttp, nothing else makes one. */
internal object BasicAuthFingerprint : Fingerprint(
    strings = listOf("Basic "),
    custom = { _, owner -> !owner.type.startsWith("Lokhttp3/") },
)

/** `AccountSingleton` returns the User-Agent every Reddit request sends. */
internal object UserAgentFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    custom =
    declaredIn("AccountSingleton.java") { method ->
        method.hasFlags(AccessFlags.PUBLIC, AccessFlags.STATIC) && method.holdsString { it.startsWith("android:com.laurencedawson.reddit_sync") }
    },
)

/** The login's methods holding an ssl.reddit.com URL: four token requests, the authorize URL and the login page's check for it. */
internal object SslApiFingerprint : Fingerprint(
    strings = listOf(string(SSL_API, StringComparisonType.STARTS_WITH)),
)
