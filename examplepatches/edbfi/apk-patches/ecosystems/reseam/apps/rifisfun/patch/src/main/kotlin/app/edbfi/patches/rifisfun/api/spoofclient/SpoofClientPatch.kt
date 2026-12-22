// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.rifisfun.api.spoofclient

import app.edbfi.behaviour.reddit.oauth.OAuthOptions
import app.edbfi.extension.rifisfun.guesttoken.bindings.GuestRequests
import app.edbfi.extension.rifisfun.spoofclient.bindings.SpoofClient
import app.edbfi.patches.rifisfun.RifPatchStrings
import app.edbfi.patches.rifisfun.rifIsFun
import app.reseam.patch.MethodTarget
import app.reseam.patch.PointMatch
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

private val authorizeHost = authorize.points("rif authorization URL host") {
    string(STOCK_AUTHORIZE)
}.single().captureAs("url", Type.String)

private val authorizeClient = authorize.points("authorization client ID query parameter") {
    invokeVirtual { owner(URI_BUILDER); name("appendQueryParameter"); params(Type.String, Type.String) }
    argument(1) { string("client_id") }
}.single().captureArgumentAs("clientId", 2)

private fun redirectIn(target: MethodTarget) = target.points("rif OAuth redirect literal") {
    string(STOCK_REDIRECT)
}.single().captureAs("redirect", Type.String)

private val codeExchange = method("rif authorization code form") {
    params()
    returns("[Landroidx/core/util/c;")
    strings("authorization_code", "redirect_uri", STOCK_REDIRECT)
}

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

private val callbackEndpoint = callbackPredicate.next { resultOf(Type.Boolean) }.captureAs("atEndpoint", Type.Boolean)

private val callbackState = webCallback.points("rif OAuth callback state") {
    invokeVirtual { owner(URI); name("getQueryParameter"); params(Type.String) }
    argument(1) { string("state") }
}.single().next { resultOf(Type.String) }.captureAs("state", Type.String)

private fun PointMatch.errorRead() {
    invokeVirtual { owner(URI); name("getQueryParameter"); params(Type.String) }
    argument(1) { string("error") }
}

// rif handles an error before it checks any state. Found after the state, so that code there can read it.
private val callbackError = callbackState.next { errorRead() }.next { resultOf(Type.String) }.captureAs("error", Type.String)
private val errorReads = webCallback.points("rif OAuth callback error") { errorRead() }

private val stateCheckCall = webCallback.points("rif native OAuth state comparison") {
    invokeVirtual { returns(Type.Boolean); params(Type.String) }
    where { methodRef?.definingClass == authorize.owner }
}.single()

private val stateCheck = stateCheckCall.callee()

private val loginSession = webCallback.points("rif OAuth login session") {
    invokeStatic { owner(authorize.owner); params(); returns(authorize.owner) }
}.single().callee()

private val tokenClassInit = method("rif Reddit token request base class initializer") {
    name("<clinit>")
    strings("https://www.reddit.com/api/v1/access_token")
}

private val authHeader = method("rif Reddit token Authorization header") {
    flags(AccessFlags.PROTECTED)
    paramCount(4)
    param(2, Type.String)
    param(3, URI)
    returns(Type.Void)
    strings("Authorization", "Basic ")
}

private val authHeaderSetter = authHeader.points("rif OAuth Authorization header setter") {
    invokeVirtual { params(Type.String, Type.String) }
    argument(1) { string("Authorization") }
}.single().callee()

private val tokenForms = methods("rif guest and refresh token forms") {
    params()
    returns("[Landroidx/core/util/c;")
    strings("grant_type")
}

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
        val oauthClientId = options[clientId]!!
        val oauthRedirect = options[redirectUri]!!
        val oauthUserAgent = OAuthOptions.userAgent(options[agent]!!)

        val authorizeRedirect = redirectIn(authorize)
        val exchangeRedirect = redirectIn(codeExchange)
        val callbackRedirect = redirectIn(webCallback)
        authorizeHost.instruction
        authorizeClient.instruction
        authorizeRedirect.instruction
        exchangeRedirect.instruction
        callbackRedirect.instruction
        callbackPredicate.instruction
        callbackEndpoint.instruction
        callbackState.instruction
        callbackError.instruction
        check(errorReads.single().index + 1 == callbackError.index) { "Expected rif's login callback to read one error." }
        stateCheck.method
        loginSession.method
        check(authHeader.owner == tokenClassInit.owner) { "Unexpected rif OAuth token header provider." }
        authHeaderSetter.method
        appTokenCheck.method
        check(appTokenExpiry.index == appTokenRead.index + 2) { "rif no longer reads its app-only token right before its expiry." }
        val forms = tokenForms.all.filter {
            it.method.instructions.any { insn ->
                insn.stringValue in setOf("authorization_code",
                    "https://oauth.reddit.com/grants/installed_client", "refresh_token")
            }
        }
        check(forms.size == 3 && forms.any { it.owner == codeExchange.owner } &&
            forms.all { form -> form.method.classDef.superclassChain.any { it.descriptor == authHeader.owner } }
        ) {
            "Expected the rif authorization code, guest and refresh forms."
        }
        loginUserAgent.instruction
        userAgent.method

        authorizeHost.after { capture("url").assign(string(AUTHORIZE)) }
        authorizeClient.before { capture("clientId").assign(string(oauthClientId)) }
        for (point in listOf(authorizeRedirect, exchangeRedirect, callbackRedirect)) {
            point.after { capture("redirect").assign(string(oauthRedirect)) }
        }
        // The login WebView takes Reddit's answer at the redirect URI's address only, and ignores a navigation there
        // that isn't Reddit's answer.
        callbackPredicate.redirectTo(SpoofClient.matchesEndpoint)
        callbackEndpoint.after {
            whenTrue(capture("atEndpoint")) {
                whenFalse(SpoofClient.validResponse(param(1))) { returnTrue() }
            }
        }
        // It ignores an error whose state isn't the login's, so a forged redirect can't end the login. A code with
        // another state still gets rif's own error: rif keeps its state only while its process lives.
        callbackError.after {
            val noError = callStatic("android.text.TextUtils", "isEmpty", "(Ljava/lang/CharSequence;)Z", capture("error"))
            whenFalse(noError) {
                whenFalse(call(loginSession).call(stateCheck, capture("state"))) { returnTrue() }
            }
        }
        authHeader.replace {
            param(1).call(authHeaderSetter, string("Authorization"), string(OAuthOptions.basicAuthorization(oauthClientId)))
            returnVoid()
        }
        // Logged out, every Reddit API request takes the app-only token; see behaviour/app/reddit/api.
        appTokenCheck.replace { returnValue(GuestRequests.usesAppToken(param(0))) }
        // A cached app-only token from another client would fail every logged-out request until it expired.
        appEntry { SpoofClient.init(application) }
        appTokenExpiry.after {
            capture("expiry").assign(SpoofClient.appTokenExpiry(capture("token"), capture("expiry"), string(oauthClientId)))
        }
        appToken.after { SpoofClient.appTokenIssued(result, string(oauthClientId)) }
        // Reddit blocks the login page with the API client's User-Agent. An empty string restores WebView's default.
        loginUserAgent.before { capture("agent").assign(string("")) }
        userAgent.alwaysReturn(oauthUserAgent)
    }
}
