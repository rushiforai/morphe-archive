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

internal const val SSL_HOST = "https://ssl.reddit.com/"
internal const val AUTHORIZE_PREFIX = "${SSL_HOST}api/v1/authorize.compact?"

/** Whether the method loads a string literal that [predicate] accepts. */
private fun Method.holdsString(predicate: (String) -> Boolean) = implementation?.instructions?.any { it.string?.let(predicate) == true } == true

/** A public static `()String` of `OAuthLoginHelper` holding [string]. */
internal open class LoginHelperStringFingerprint(string: String) :
    Fingerprint(
        returnType = "Ljava/lang/String;",
        parameters = listOf(),
        strings = listOf(string),
        custom = declaredIn("OAuthLoginHelper.java") { it.hasFlags(AccessFlags.PUBLIC, AccessFlags.STATIC) },
    )

/** `OAuthLoginHelper` returns the redirect URI used by the authorize URL, the WebView catch and the token exchange. */
internal object RedirectUriFingerprint : LoginHelperStringFingerprint("http://redditsync/auth")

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

/** `OAuthLoginHelper` builds the Basic authorization header every token request sends. */
internal object BasicAuthFingerprint : LoginHelperStringFingerprint("Basic ")

/** `OAuthLoginHelper` builds the authorize URL that carries the client ID. */
internal object AuthorizeUrlFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("Landroid/content/Context;"),
    custom =
    declaredIn("OAuthLoginHelper.java") { method ->
        method.hasFlags(AccessFlags.STATIC) && method.holdsString { it.startsWith(AUTHORIZE_PREFIX) && "client_id=" in it }
    },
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

/** Every method holding an ssl.reddit.com URL. */
internal object SslUrlFingerprint : Fingerprint(
    strings = listOf(string(SSL_HOST, StringComparisonType.STARTS_WITH)),
)
