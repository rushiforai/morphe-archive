// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.rifisfun.api.spoofclient

import app.edbfi.patches.rifisfun.APPLICATION
import app.edbfi.patches.shared.hasFlags
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags

internal const val APP_REDIRECT_URI = "redditisfun://auth"
internal const val APP_AUTHORIZE_URL = "https://old.reddit.com/api/v1/authorize.compact"

// R8 renamed the app's login classes and methods, so these match on the literals they hold and their signatures.

/** The OAuth helper builds the authorize URL; the client ID in it is scrambled and decoded at runtime. */
internal object AuthorizeUrlFingerprint : Fingerprint(
    returnType = "Landroid/net/Uri;",
    parameters = listOf(),
    strings = listOf(APP_AUTHORIZE_URL, "client_id", APP_REDIRECT_URI),
)

/** The login activity configures its WebView in a no-argument method renamed by R8. */
internal object LoginSettingsFingerprint : Fingerprint(
    definingClass = "Lcom/andrewshu/android/reddit/login/oauth2/OAuth2Activity;",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(methodCall(definingClass = "Landroid/webkit/WebSettings;", name = "setUserAgentString", parameters = listOf("Ljava/lang/String;"))),
)

/** The login WebView's callback, which takes Reddit's answer to the login: a navigation to the redirect URI. */
internal object LoginCallbackFingerprint : Fingerprint(
    name = "shouldOverrideUrlLoading",
    returnType = "Z",
    parameters = listOf("Landroid/webkit/WebView;", "Ljava/lang/String;"),
    strings = listOf(APP_REDIRECT_URI, "state", "code", "error"),
)

/** Every method that holds the app's redirect URI. */
internal object RedirectUriFingerprint : Fingerprint(
    strings = listOf(APP_REDIRECT_URI),
)

/**
 * Every token request (code exchange, refresh, app-only) sets its Basic authorization, of the scrambled client ID and
 * secret, here: apart from OkHttp, nothing else in the app makes one.
 */
internal object TokenHeaderFingerprint : Fingerprint(
    strings = listOf("Basic "),
    custom = { _, owner -> !owner.type.startsWith("Lokhttp3/") },
)

/**
 * The OAuth helper hands out the cached app-only token, or gets a new one once it expires: it reads the token, then
 * its expiry, a long, and compares that with the time. (The method that gets a new one reads no time.)
 */
internal object AppTokenFingerprint : Fingerprint(
    classFingerprint = AuthorizeUrlFingerprint,
    isStatic = false,
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(methodCall(definingClass = "Ljava/lang/System;", name = "currentTimeMillis")),
)

/** Whether a request takes the app-only token, which the app gave only to oauth.reddit.com/api/v1/. */
internal object AppTokenCheckFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroid/net/Uri;"),
    strings = listOf("oauth.reddit.com", "/api/v1/"),
    custom = { method, _ -> method.hasFlags(AccessFlags.PUBLIC, AccessFlags.STATIC) },
)

/** Runs before any request does. */
internal object ApplicationOnCreateFingerprint : Fingerprint(
    definingClass = APPLICATION,
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)
