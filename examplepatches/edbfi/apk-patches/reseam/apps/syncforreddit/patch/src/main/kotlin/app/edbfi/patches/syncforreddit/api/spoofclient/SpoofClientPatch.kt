// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit.api.spoofclient

import app.edbfi.behaviour.reddit.oauth.OAuthOptions
import app.edbfi.extension.syncforreddit.spoofclient.bindings.SpoofClient
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.syncForReddit
import app.reseam.patch.PointMatch
import app.reseam.patch.Type
import app.reseam.patch.after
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

// Send token POSTs directly to www because following the stock host's 301 redirect can turn them into GETs.
private const val STOCK_API = "https://ssl.reddit.com/api/v1"
private const val REDDIT_API = "https://www.reddit.com/api/v1"
private const val AUTHORIZE = "/authorize.compact?"
private const val TOKEN = "/access_token"
private const val AUTHORIZE_PREFIX = STOCK_API + AUTHORIZE + "client_id="
private const val STOCK_REDIRECT = "http://redditsync/auth"

private val loginHelper = klass("Sync OAuth login helper") { sourceFile("OAuthLoginHelper.java") }

private val authorize = method("Sync Reddit authorization URL") {
    inClass(loginHelper)
    flags(AccessFlags.STATIC)
    params("android.content.Context")
    returns(Type.String)
    strings("&redirect_uri=")
}

private val authorizeClient = authorize.points("authorization client ID prefix") {
    stringContains(AUTHORIZE_PREFIX)
}.single().captureAs("prefix", Type.String)

private val loginProgress = method("Sync OAuth authorization page progress") {
    inClass(klass("Sync OAuth WebChromeClient") {
        sourceFile("OAuthLoginFragment.java")
        extends("android.webkit.WebChromeClient")
    })
    name("onProgressChanged")
    params("android.webkit.WebView", Type.Int)
    returns(Type.Void)
    strings(STOCK_API + AUTHORIZE)
}

private val loginPagePrefix = loginProgress.points("authorization page checked by the WebView") {
    string(STOCK_API + AUTHORIZE)
}.single().captureAs("prefix", Type.String)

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

private val callbackEndpoint = webCallback.points("Sync callback endpoint check") {
    calls(callback)
}.single().next { resultOf(Type.Boolean) }.captureAs("atEndpoint", Type.Boolean)

private val callbackUri = webCallback.points("Sync OAuth callback state") {
    invokeVirtual { owner("android.net.Uri"); name("getQueryParameter"); params(Type.String) }
    argument(1) { string("state") }
}.single().captureArgumentAs("uri", 0)

private fun PointMatch.stateComparison() =
    invokeStatic { owner(loginHelper.descriptor); params("android.content.Context", Type.String); returns(Type.Boolean) }

// Sync checks the state before it reads the code or the error. Found after the state's URI, so that code there can
// read it.
private val callbackState = callbackUri.next { stateComparison() }.next { resultOf(Type.Boolean) }
    .captureAs("validState", Type.Boolean)
private val stateComparisons = webCallback.points("Sync native OAuth state comparison") { stateComparison() }

private val authHeader = method("Sync Reddit token Authorization header") {
    inClass(loginHelper)
    flags(AccessFlags.STATIC)
    params()
    returns(Type.String)
    strings("Basic ")
}

private val tokenHeaders = methods("Sync code exchange, guest token and both refresh headers") {
    name("getHeaders")
    params()
    returns("java.util.Map")
    strings("Authorization")
    calls(authHeader)
}

private val tokenBodies = methods("Sync Reddit token request forms") {
    name("getBody")
    params()
    returns("[B")
    stringsStartingWith("grant_type=")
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
        val oauthClientId = options[clientId]!!
        val oauthRedirect = options[redirectUri]!!
        val oauthUserAgent = OAuthOptions.userAgent(options[agent]!!)

        val prefix = checkNotNull(authorizeClient.instruction.stringValue)
        check(prefix.startsWith(AUTHORIZE_PREFIX) && prefix.endsWith("&response_type=code&state=")) {
            "Unexpected Sync authorization URL prefix."
        }
        authHeader.method
        redirect.method
        callbackEndpoint.instruction
        callbackUri.instruction
        callbackState.instruction
        check(stateComparisons.single().index + 1 == callbackState.index) { "Expected Sync's login callback to check one state." }
        exchangeCode.instruction
        val headers = tokenHeaders.all
        val forms = tokenBodies.all.filter { target ->
            target.method.instructions.any { instruction ->
                instruction.stringValue?.startsWith("grant_type=refresh_token&") == true ||
                    instruction.stringValue?.startsWith("grant_type=https://oauth.reddit.com/grants/installed_client&") == true
            }
        } + codeExchange
        check(headers.size == 4 && forms.size == 4 && headers.map { it.owner }.toSet() == forms.map { it.owner }.toSet()) {
            "Expected shared Sync OAuth headers for code exchange, guest and both refresh forms."
        }
        val tokenUrls = forms.map { form ->
            val constructor = method("Sync token request constructor for ${form.owner}") {
                inClass(klass(form.owner))
                name("<init>")
                strings(STOCK_API + TOKEN)
            }
            constructor.points("token endpoint in ${form.owner}") {
                string(STOCK_API + TOKEN)
            }.single().captureAs("url", Type.String).also { it.instruction }
        }
        loginPagePrefix.instruction
        userAgent.method

        val configuredPrefix = REDDIT_API + AUTHORIZE + "client_id=" + oauthClientId + "&response_type=code&state="
        authorizeClient.after { capture("prefix").assign(string(configuredPrefix)) }
        loginPagePrefix.after { capture("prefix").assign(string(REDDIT_API + AUTHORIZE)) }
        tokenUrls.forEach { point -> point.after { capture("url").assign(string(REDDIT_API + TOKEN)) } }
        exchangeCode.before {
            val encoded = callStatic("java.net.URLEncoder", "encode", "(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;",
                capture("code"), string("UTF-8"))
            capture("code").assign(encoded)
        }
        redirect.alwaysReturn(oauthRedirect)
        // The login WebView takes Reddit's answer at the redirect URI's address only, and ignores a navigation there
        // that isn't Reddit's answer.
        callback.replace { returnValue(SpoofClient.matchesEndpoint(param(0), string(oauthRedirect))) }
        callbackEndpoint.after {
            whenTrue(capture("atEndpoint")) {
                whenFalse(SpoofClient.validResponse(param(1))) { returnTrue() }
            }
        }
        // It ignores an error whose state isn't the login's, so a forged redirect can't end the login. A code with
        // another state still gets Sync's own error.
        callbackState.after {
            whenFalse(capture("validState")) {
                whenTrue(SpoofClient.hasError(capture("uri"))) { returnTrue() }
            }
        }
        authHeader.alwaysReturn(OAuthOptions.basicAuthorization(oauthClientId))
        // Sync's Reddit requests. The login WebView keeps the browser's own, as in Sync.
        userAgent.alwaysReturn(oauthUserAgent)
    }
}
