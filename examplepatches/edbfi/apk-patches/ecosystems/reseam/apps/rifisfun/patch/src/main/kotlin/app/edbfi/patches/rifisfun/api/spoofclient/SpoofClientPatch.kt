// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.rifisfun.api.spoofclient

import app.edbfi.behaviour.reddit.oauth.OAuthOptions
import app.edbfi.behaviour.rifisfun.app.RifMembers
import app.edbfi.behaviour.rifisfun.app.RifUrls
import app.edbfi.extension.rifisfun.bindings.SpoofClient
import app.edbfi.patches.rifisfun.RifPatchStrings
import app.edbfi.patches.rifisfun.rifIsFun
import app.edbfi.patches.shared.target
import app.reseam.patch.Type
import app.reseam.patch.after
import app.reseam.patch.alwaysReturn
import app.reseam.patch.appEntry
import app.reseam.patch.before
import app.reseam.patch.patch
import app.reseam.patch.points
import app.reseam.patch.redirectTo
import app.reseam.patch.replace

private val authorize = RifMembers.AUTHORIZE_URL.target()

private val authorizeClient = authorize.points("authorization client ID query parameter") {
    invokeVirtual { owner("android.net.Uri\$Builder"); name("appendQueryParameter"); params(Type.String, Type.String) }
    argument(1) { string("client_id") }
}.single().captureArgumentAs("clientId", 2)

private val webCallback = RifMembers.LOGIN_CALLBACK.target()

private val callbackPredicate = webCallback.points("rif WebView callback prefix check") {
    invokeVirtual { owner("java.lang.String"); name("startsWith"); params(Type.String); returns(Type.Boolean) }
    argument(1) { string(RifUrls.STOCK_REDIRECT) }
}.single()

private val loginUserAgent = RifMembers.LOGIN_SETTINGS.target().points("rif login User-Agent override") {
    invokeVirtual { owner("android.webkit.WebSettings"); name("setUserAgentString"); params(Type.String); returns(Type.Void) }
}.single().captureArgumentAs("agent", 1)

private val appToken = RifMembers.APP_TOKEN.target()

// It reads the token, then its expiry.
private val appTokenRead = appToken.points("rif cached app-only token read") {
    invokeVirtual { params(); returns(Type.String) }
    then { resultOf(Type.String) }
}.single().captureAs("token", Type.String)

private val appTokenExpiry = appTokenRead.next {
    invokeVirtual { params(); returns(Type.Long) }
    then { resultOf(Type.Long) }
}.captureAs("expiry", Type.Long)

val spoofClient = patch(RifPatchStrings.spoofclient) {
    description(RifPatchStrings.spoofclientDescription)
    compatibleWith(rifIsFun)

    val clientId = stringOption(
        "clientId", RifPatchStrings.spoofclientClientid, RifPatchStrings.spoofclientClientidDescription, default = OAuthOptions.DEFAULT_CLIENT_ID, required = true,
    )
    val redirectUri = stringOption(
        "redirectUri", RifPatchStrings.spoofclientRedirecturi, RifPatchStrings.spoofclientRedirecturiDescription, default = OAuthOptions.DEFAULT_REDIRECT_URI, required = true,
    )
    val agent = stringOption(
        "userAgent", RifPatchStrings.spoofclientUseragent, RifPatchStrings.spoofclientUseragentDescription, default = OAuthOptions.DEFAULT_USER_AGENT, required = true,
    )

    execute {
        OAuthOptions.check(options[clientId], options[redirectUri], options[agent])
        val oauthClientId = options[clientId]
        val oauthRedirect = options[redirectUri]
        val oauthUserAgent = OAuthOptions.userAgent(options[agent])

        check(authorize.method.replaceAllStrings(RifUrls.STOCK_AUTHORIZE, RifUrls.AUTHORIZE) == 1)
        authorizeClient.before { capture("clientId").assign(string(oauthClientId)) }
        // The login WebView takes Reddit's answer at the redirect URI's address only. This check is found by the literal the
        // next edit rewrites, so it goes first.
        callbackPredicate.redirectTo(SpoofClient.matchesEndpoint)
        // The redirect URI: in the authorize URL, the WebView's catch of the redirect, and the code exchange, which Reddit
        // checks against the first.
        listOf(authorize, webCallback, RifMembers.CODE_EXCHANGE.target()).forEach {
            check(oauthRedirect == RifUrls.STOCK_REDIRECT || it.method.replaceAllStrings(RifUrls.STOCK_REDIRECT, oauthRedirect) == 1)
        }
        // It stays on the page when a navigation can't be this login's answer.
        SpoofClient.isLoginState.implement { returnValue(call(RifMembers.LOGIN_SESSION.target()).call(RifMembers.IS_LOGIN_STATE.target(), param(0))) }
        webCallback.before {
            whenTrue(SpoofClient.ignores(param(1), string(oauthRedirect))) { returnTrue() }
        }
        RifMembers.TOKEN_HEADER.target().replace {
            param(1).call(RifMembers.SET_HEADER.target(), string("Authorization"), string(OAuthOptions.basicAuthorization(oauthClientId)))
            returnVoid()
        }
        // Logged out, every Reddit API request takes the app-only token; see AppToken in behaviour/.
        RifMembers.TAKES_APP_TOKEN.target().replace { returnValue(SpoofClient.usesAppToken(param(0))) }
        SpoofClient.clientId.implement { returnValue(string(oauthClientId)) }
        // A cached app-only token from another client would fail every logged-out request until it expired.
        appEntry { SpoofClient.init(application) }
        appTokenExpiry.after {
            capture("expiry").assign(SpoofClient.appTokenExpiry(capture("token"), capture("expiry")))
        }
        appToken.after { SpoofClient.appTokenIssued(result) }
        // Reddit blocks the login page with the API client's User-Agent. An empty string restores WebView's default.
        loginUserAgent.before { capture("agent").assign(string("")) }
        RifMembers.USER_AGENT.target().alwaysReturn(oauthUserAgent)
    }
}
