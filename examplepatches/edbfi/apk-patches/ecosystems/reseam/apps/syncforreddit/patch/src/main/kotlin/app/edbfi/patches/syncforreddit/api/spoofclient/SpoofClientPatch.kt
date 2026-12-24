// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit.api.spoofclient

import app.edbfi.behaviour.reddit.oauth.OAuthOptions
import app.edbfi.extension.syncforreddit.bindings.SpoofClient
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.syncForReddit
import app.reseam.patch.Type
import app.reseam.patch.alwaysReturn
import app.reseam.patch.before
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.dex.stringValue
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.methods
import app.reseam.patch.patch
import app.reseam.patch.points
import app.reseam.patch.replace

// The stock host answers 301 to www.reddit.com, which turns the token POSTs into GETs.
private const val STOCK_API = "https://ssl.reddit.com/api/v1/"
private const val REDDIT_API = "https://www.reddit.com/api/v1/"
private const val STOCK_REDIRECT = "http://redditsync/auth"

private val loginHelper = klass("Sync OAuth login helper") { sourceFile("OAuthLoginHelper.java") }

/** The login's methods holding a URL on that host: four token requests, the authorize URL and the login page's check for it. */
private val apiUrls = methods("Sync login URLs") { stringsStartingWith(STOCK_API) }

private val redirect = method("Sync Reddit redirect URI") {
    inClass(loginHelper)
    flags(AccessFlags.STATIC)
    params()
    returns(Type.String)
    strings(STOCK_REDIRECT)
}

private val callback = method("Sync OAuth redirect predicate") {
    inClass(loginHelper)
    flags(AccessFlags.STATIC)
    params(Type.String)
    returns(Type.Boolean)
    calls(redirect)
    calls { owner("java.lang.String"); name("startsWith"); params(Type.String) }
}

private val webCallback = method("Sync login WebView callback") {
    inClass(klass("Sync OAuth WebViewClient") {
        sourceFile("OAuthLoginFragment.java")
        extends("android.webkit.WebViewClient")
    })
    name("shouldOverrideUrlLoading")
    params("android.webkit.WebView", Type.String)
    returns(Type.Boolean)
    calls(callback)
    strings("state", "code", "error")
}

/** Sync's comparison of the callback's state with the login's. */
private val stateCheck = webCallback.points("Sync native OAuth state comparison") {
    invokeStatic { owner(loginHelper.descriptor); params("android.content.Context", Type.String); returns(Type.Boolean) }
}.single().callee()

// The header every token request sends: apart from OkHttp, nothing else in Sync makes a Basic authorization.
private val authHeader = method("Sync Reddit token Authorization header") {
    strings("Basic ")
    custom { !owner.startsWith("Lokhttp3/") }
}

private val codeExchange = method("Sync authorization code form") {
    inClass(klass("Sync OAuth access-token request") { sourceFile("OAuthAccessTokenRequest.java") })
    name("getBody")
    params()
    returns("[B")
    strings("grant_type=authorization_code&code=", "&redirect_uri=")
    calls(redirect)
    calls { owner("java.net.URLEncoder"); name("encode"); params(Type.String) }
}

private val exchangeCode = codeExchange.points("code appended to the OAuth form") {
    invokeVirtual { owner("java.lang.StringBuilder"); name("append"); params(Type.String) }
    argument(1) { field { type(Type.String) } }
}.single().captureArgumentAs("code", 1)

private val userAgent = method("Sync Reddit User-Agent") {
    inClass(klass("Sync account singleton") {
        sourceFile("AccountSingleton.java")
        strings("Logged out")
    })
    flags(AccessFlags.STATIC)
    params()
    returns(Type.String)
    stringsStartingWith("android:com.laurencedawson.reddit_sync:")
}

val spoofClient = patch(SyncPatchStrings.spoofClient) {
    description(SyncPatchStrings.spoofClientDescription)
    compatibleWith(syncForReddit)

    val clientId = stringOption(
        "clientId", SyncPatchStrings.oauthClientId, SyncPatchStrings.oauthClientIdDescription, default = OAuthOptions.DEFAULT_CLIENT_ID, required = true,
    )
    val redirectUri = stringOption(
        "redirectUri", SyncPatchStrings.oauthRedirectUri, SyncPatchStrings.oauthRedirectUriDescription, default = OAuthOptions.DEFAULT_REDIRECT_URI, required = true,
    )
    val agent = stringOption(
        "userAgent", SyncPatchStrings.oauthUserAgent, SyncPatchStrings.oauthUserAgentDescription, default = OAuthOptions.DEFAULT_USER_AGENT, required = true,
    )

    execute {
        OAuthOptions.check(options[clientId], options[redirectUri], options[agent])
        val oauthClientId = options[clientId]
        val oauthRedirect = options[redirectUri]
        val oauthUserAgent = OAuthOptions.userAgent(options[agent])

        check(authHeader.parameterTypes.isEmpty() && authHeader.returnType == Type.String) { "Expected ${authHeader.descriptor} to only make the header" }
        val urls = apiUrls.all.flatMap { holder ->
            holder.method.instructions.mapNotNull { it.stringValue }.filter { it.startsWith(STOCK_API) }.map { holder to it }
        }
        check(urls.size == 6 && urls.distinctBy { it.first.descriptor to it.second }.size == 6 && urls.count { "client_id=" in it.second } == 1) {
            "Expected 6 ssl.reddit.com API URLs, one with the client ID, found ${urls.map { it.second }}"
        }

        urls.forEach { (holder, url) ->
            val ours = REDDIT_API + url.removePrefix(STOCK_API).replace(Regex("client_id=[^&]*"), "client_id=$oauthClientId")
            check(holder.method.replaceAllStrings(url, ours) == 1)
        }
        exchangeCode.before { capture("code").assign(SpoofClient.encodeCode(capture("code"))) }
        // The login WebView takes Reddit's answer at the redirect URI's address only, and stays on the page when a
        // navigation can't be this login's answer.
        callback.replace { returnValue(SpoofClient.matchesEndpoint(param(0), string(oauthRedirect))) }
        SpoofClient.isLoginState.implement { returnValue(call(stateCheck, param(0), param(1))) }
        webCallback.before {
            whenTrue(SpoofClient.ignores(param(0), param(1), string(oauthRedirect))) { returnTrue() }
        }
        // After the methods found by their calls of it.
        redirect.alwaysReturn(oauthRedirect)
        authHeader.alwaysReturn(OAuthOptions.basicAuthorization(oauthClientId))
        // Sync's Reddit requests. The login WebView keeps the browser's own, as in Sync.
        userAgent.alwaysReturn(oauthUserAgent)
    }
}
