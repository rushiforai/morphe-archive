// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.rifisfun.api.spoofclient

import app.edbfi.behaviour.reddit.oauth.OAuthOptions
import app.edbfi.extension.rifisfun.bindings.SpoofClient
import app.edbfi.patches.rifisfun.RifPatchStrings
import app.edbfi.patches.rifisfun.rifIsFun
import app.reseam.patch.Type
import app.reseam.patch.after
import app.reseam.patch.alwaysReturn
import app.reseam.patch.appEntry
import app.reseam.patch.before
import app.reseam.patch.classTarget
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.dex.methodRef
import app.reseam.patch.dex.stringValue
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.methods
import app.reseam.patch.patch
import app.reseam.patch.points
import app.reseam.patch.redirectTo
import app.reseam.patch.replace

private const val STOCK_REDIRECT = "redditisfun://auth"
private const val LOGIN = "com.andrewshu.android.reddit.login.oauth2.OAuth2Activity"
private const val URI = "android.net.Uri"
private const val URI_BUILDER = "android.net.Uri\$Builder"
private const val STOCK_AUTHORIZE = "https://old.reddit.com/api/v1/authorize.compact"

// rif sent old.reddit.com's compact page, which now redirects to the full one; www.reddit.com serves Reddit's current
// login on the same page.
private const val AUTHORIZE = "https://www.reddit.com/api/v1/authorize"

private val authorize = method("rif Reddit authorization URL") {
    params()
    returns(URI)
    strings(STOCK_AUTHORIZE, "client_id", STOCK_REDIRECT, "scope")
}

private val authorizeClient = authorize.points("authorization client ID query parameter") {
    invokeVirtual { owner(URI_BUILDER); name("appendQueryParameter"); params(Type.String, Type.String) }
    argument(1) { string("client_id") }
}.single().captureArgumentAs("clientId", 2)

/** The authorize URL, the login WebView's catch of the redirect, and the code exchange, which Reddit checks against the first. */
private val redirectHolders = methods("rif OAuth redirect URI") { strings(STOCK_REDIRECT) }

private val webCallback = method("rif login WebView callback") {
    name("shouldOverrideUrlLoading")
    params("android.webkit.WebView", Type.String)
    returns(Type.Boolean)
    strings(STOCK_REDIRECT, "state", "code", "error")
}

private val callbackPredicate = webCallback.points("rif WebView callback prefix check") {
    invokeVirtual { owner("java.lang.String"); name("startsWith"); params(Type.String); returns(Type.Boolean) }
    argument(1) { string(STOCK_REDIRECT) }
}.single()

private val stateCheck = webCallback.points("rif native OAuth state comparison") {
    invokeVirtual { returns(Type.Boolean); params(Type.String) }
    where { methodRef?.definingClass == authorize.owner }
}.single().callee()

private val loginSession = webCallback.points("rif OAuth login session") {
    invokeStatic { owner(authorize.owner); params(); returns(authorize.owner) }
}.single().callee()

// Every token request sets its Basic authorization here: apart from OkHttp, nothing else in rif makes one.
private val authHeader = method("rif Reddit token Authorization header") {
    strings("Basic ")
    custom { !owner.startsWith("Lokhttp3/") }
}

private val authHeaderSetter = authHeader.points("rif OAuth Authorization header setter") {
    invokeVirtual { params(Type.String, Type.String) }
    argument(1) { string("Authorization") }
}.single().callee()

// Whether a request takes the app-only token, which rif gave only to oauth.reddit.com/api/v1/.
private val appTokenCheck = method("rif app-only token request check") {
    flags(AccessFlags.PUBLIC or AccessFlags.STATIC)
    params(URI)
    returns(Type.Boolean)
    strings("oauth.reddit.com", "/api/v1/")
}

private val webUserAgent = method("rif OAuth WebView settings") {
    inClass(klass(LOGIN))
    params()
    returns(Type.Void)
    calls { owner("android.webkit.WebSettings"); name("setUserAgentString"); params(Type.String) }
}

private val loginUserAgent = webUserAgent.points("rif login User-Agent override") {
    invokeVirtual { owner("android.webkit.WebSettings"); name("setUserAgentString"); params(Type.String); returns(Type.Void) }
}.single().captureArgumentAs("agent", 1)

// rif gets the login override from the same provider as its API requests. The share links and load more
// comments patches also use this provider.
internal val userAgent = webUserAgent.points("rif User-Agent provider") {
    invokeStatic { returns(Type.String); params() }
}.single().callee()

private val oauthHelper = classTarget("rif OAuth helper") { klass(authorize.owner).classDef }

// rif hands out its cached app-only token, or gets a new one once it expires: it reads the token, then its expiry, and
// compares that with the time. (The method that gets a new one reads no time.)
private val appToken = method("rif cached app-only token") {
    inClass(oauthHelper)
    params()
    returns(Type.String)
    calls { owner("java.lang.System"); name("currentTimeMillis"); params() }
}

private val appTokenRead = appToken.points("rif cached app-only token read") {
    invokeVirtual { params(); returns(Type.String) }
    then { resultOf(Type.String) }
}.single().captureAs("token", Type.String)

private val appTokenExpiry = appTokenRead.next {
    invokeVirtual { params(); returns(Type.Long) }
    then { resultOf(Type.Long) }
}.captureAs("expiry", Type.Long)

val spoofClient = patch(RifPatchStrings.spoofClient) {
    description(RifPatchStrings.spoofClientDescription)
    compatibleWith(rifIsFun)

    val clientId = stringOption(
        "clientId", RifPatchStrings.oauthClientId, RifPatchStrings.oauthClientIdDescription, default = OAuthOptions.DEFAULT_CLIENT_ID, required = true,
    )
    val redirectUri = stringOption(
        "redirectUri", RifPatchStrings.oauthRedirectUri, RifPatchStrings.oauthRedirectUriDescription, default = OAuthOptions.DEFAULT_REDIRECT_URI, required = true,
    )
    val agent = stringOption(
        "userAgent", RifPatchStrings.oauthUserAgent, RifPatchStrings.oauthUserAgentDescription, default = OAuthOptions.DEFAULT_USER_AGENT, required = true,
    )

    execute {
        OAuthOptions.check(options[clientId], options[redirectUri], options[agent])
        val oauthClientId = options[clientId]
        val oauthRedirect = options[redirectUri]
        val oauthUserAgent = OAuthOptions.userAgent(options[agent])

        val holders = redirectHolders.all
        val literals = holders.flatMap { it.method.instructions }.count { it.stringValue == STOCK_REDIRECT }
        check(literals == 3 && holders.size == 3 && holders.map { it.descriptor }.containsAll(listOf(authorize.descriptor, webCallback.descriptor)) &&
            holders.any { holder -> holder.method.instructions.any { it.stringValue == "authorization_code" } }
        ) {
            "Expected the redirect URI once each in the authorize URL, the WebView's redirect catch and the code exchange, " +
                "found it in ${holders.map { it.descriptor }}"
        }
        check(authHeader.returnType == Type.Void && authHeader.parameterTypes.getOrNull(1) == authHeaderSetter.owner) {
            "Expected ${authHeader.descriptor} to only set the header on its request"
        }
        check(appTokenExpiry.index == appTokenRead.index + 2) { "rif no longer reads its app-only token right before its expiry." }

        check(authorize.method.replaceAllStrings(STOCK_AUTHORIZE, AUTHORIZE) == 1)
        authorizeClient.before { capture("clientId").assign(string(oauthClientId)) }
        // The login WebView takes Reddit's answer at the redirect URI's address only. This check is found by the literal the
        // next edit rewrites, so it goes first.
        callbackPredicate.redirectTo(SpoofClient.matchesEndpoint)
        holders.forEach { check(oauthRedirect == STOCK_REDIRECT || it.method.replaceAllStrings(STOCK_REDIRECT, oauthRedirect) == 1) }
        // It stays on the page when a navigation can't be this login's answer.
        SpoofClient.isLoginState.implement { returnValue(call(loginSession).call(stateCheck, param(0))) }
        webCallback.before {
            whenTrue(SpoofClient.ignores(param(1), string(oauthRedirect))) { returnTrue() }
        }
        authHeader.replace {
            param(1).call(authHeaderSetter, string("Authorization"), string(OAuthOptions.basicAuthorization(oauthClientId)))
            returnVoid()
        }
        // Logged out, every Reddit API request takes the app-only token; see AppToken in behaviour/.
        appTokenCheck.replace { returnValue(SpoofClient.usesAppToken(param(0))) }
        SpoofClient.clientId.implement { returnValue(string(oauthClientId)) }
        // A cached app-only token from another client would fail every logged-out request until it expired.
        appEntry { SpoofClient.init(application) }
        appTokenExpiry.after {
            capture("expiry").assign(SpoofClient.appTokenExpiry(capture("token"), capture("expiry")))
        }
        appToken.after { SpoofClient.appTokenIssued(result) }
        // Reddit blocks the login page with the API client's User-Agent. An empty string restores WebView's default.
        loginUserAgent.before { capture("agent").assign(string("")) }
        userAgent.alwaysReturn(oauthUserAgent)
    }
}
