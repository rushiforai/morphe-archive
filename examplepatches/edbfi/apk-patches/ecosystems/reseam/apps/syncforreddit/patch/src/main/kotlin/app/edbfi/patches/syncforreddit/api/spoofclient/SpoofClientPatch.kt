// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit.api.spoofclient

import app.edbfi.behaviour.reddit.oauth.OAuthOptions
import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.behaviour.syncforreddit.login.LoginUrls
import app.edbfi.extension.syncforreddit.bindings.SpoofClient
import app.edbfi.patches.shared.target
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.syncForReddit
import app.reseam.patch.Type
import app.reseam.patch.alwaysReturn
import app.reseam.patch.before
import app.reseam.patch.dex.stringValue
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.points
import app.reseam.patch.replace

private val exchangeCode = SyncMembers.CODE_EXCHANGE.target().points("code appended to the OAuth form") {
    invokeVirtual { owner("java.lang.StringBuilder"); name("append"); params(Type.String) }
    argument(1) { field { owner(SyncMembers.LOGIN_CODE.owner); name(SyncMembers.LOGIN_CODE.name); type(SyncMembers.LOGIN_CODE.type) } }
}.single().captureArgumentAs("code", 1)

val spoofClient = patch(SyncPatchStrings.spoofclient) {
    description(SyncPatchStrings.spoofclientDescription)
    compatibleWith(syncForReddit)

    val clientId = stringOption(
        "clientId", SyncPatchStrings.spoofclientClientid, SyncPatchStrings.spoofclientClientidDescription, default = OAuthOptions.DEFAULT_CLIENT_ID, required = true,
    )
    val redirectUri = stringOption(
        "redirectUri", SyncPatchStrings.spoofclientRedirecturi, SyncPatchStrings.spoofclientRedirecturiDescription, default = OAuthOptions.DEFAULT_REDIRECT_URI, required = true,
    )
    val agent = stringOption(
        "userAgent", SyncPatchStrings.spoofclientUseragent, SyncPatchStrings.spoofclientUseragentDescription, default = OAuthOptions.DEFAULT_USER_AGENT, required = true,
    )

    execute {
        OAuthOptions.check(options[clientId], options[redirectUri], options[agent])
        val oauthClientId = options[clientId]
        val oauthRedirect = options[redirectUri]
        val oauthUserAgent = OAuthOptions.userAgent(options[agent])

        SyncMembers.LOGIN_URLS.forEach { member ->
            val holder = member.target().method
            val url = holder.instructions.mapNotNull { it.stringValue }.single { it.startsWith(LoginUrls.STOCK) }
            check(holder.replaceAllStrings(url, LoginUrls.onWww(url, oauthClientId)) == 1)
        }
        exchangeCode.before { capture("code").assign(SpoofClient.encodeCode(capture("code"))) }
        // The login WebView takes Reddit's answer at the redirect URI's address only, and stays on the page when a
        // navigation can't be this login's answer.
        SyncMembers.IS_REDIRECT.target().replace { returnValue(SpoofClient.matchesEndpoint(param(0), string(oauthRedirect))) }
        SpoofClient.isLoginState.implement { returnValue(call(SyncMembers.IS_LOGIN_STATE.target(), param(0), param(1))) }
        SyncMembers.LOGIN_CALLBACK.target().before {
            whenTrue(SpoofClient.ignores(param(0), param(1), string(oauthRedirect))) { returnTrue() }
        }
        SyncMembers.REDIRECT_URI.target().alwaysReturn(oauthRedirect)
        SyncMembers.BASIC_AUTHORIZATION.target().alwaysReturn(OAuthOptions.basicAuthorization(oauthClientId))
        // Sync's Reddit requests. The login WebView keeps the browser's own, as in Sync.
        SyncMembers.USER_AGENT.target().alwaysReturn(oauthUserAgent)
    }
}
