// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.rifisfun.api.spoofclient

import app.edbfi.behaviour.reddit.oauth.OAuthOptions
import app.edbfi.behaviour.rifisfun.app.RifMembers
import app.edbfi.behaviour.rifisfun.app.RifUrls
import app.edbfi.patches.rifisfun.Catalog
import app.edbfi.patches.rifisfun.RIF_IS_FUN
import app.edbfi.patches.rifisfun.extensionPatch
import app.edbfi.patches.rifisfun.facade
import app.edbfi.patches.shared.alwaysReturn
import app.edbfi.patches.shared.catalogOption
import app.edbfi.patches.shared.catalogPatch
import app.edbfi.patches.shared.fillStandIn
import app.edbfi.patches.shared.insert
import app.edbfi.patches.shared.mutable
import app.edbfi.patches.shared.only
import app.edbfi.patches.shared.pass
import app.edbfi.patches.shared.registers
import app.edbfi.patches.shared.replace
import app.edbfi.patches.shared.replaceBody
import app.edbfi.patches.shared.returnIf
import app.edbfi.patches.shared.rewriteStrings
import app.edbfi.patches.shared.smali
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode

private val SPOOF = facade("SpoofClient")

@Suppress("unused")
val spoofClientPatch =
    catalogPatch(Catalog.SPOOFCLIENT) {
        compatibleWith(RIF_IS_FUN)
        dependsOn(extensionPatch)

        val clientId by catalogOption(Catalog.SPOOFCLIENT_CLIENTID, OAuthOptions.DEFAULT_CLIENT_ID) { OAuthOptions.clientIdProblem(it) == null }

        val redirectUri by catalogOption(Catalog.SPOOFCLIENT_REDIRECTURI, OAuthOptions.DEFAULT_REDIRECT_URI) { OAuthOptions.redirectUriProblem(it) == null }

        val userAgent by catalogOption(Catalog.SPOOFCLIENT_USERAGENT, OAuthOptions.DEFAULT_USER_AGENT) { OAuthOptions.userAgentProblem(it) == null }

        execute {
            val id = clientId!!
            val redirect = redirectUri!!
            val agent = OAuthOptions.userAgent(userAgent!!)

            // The authorize URL's host goes first, as the redirect URI could be the app's own authorize URL.
            val authorize = RifMembers.AUTHORIZE_URL.mutable()
            authorize.rewriteStrings(1, "authorize URL") { if (it == RifUrls.STOCK_AUTHORIZE) RifUrls.AUTHORIZE else null }
            // The redirect URI: in the authorize URL, where the login WebView catches the redirect, and in the code
            // exchange, which Reddit checks against the authorize request.
            val callback = RifMembers.LOGIN_CALLBACK.mutable()
            for (method in listOf(authorize, callback, RifMembers.CODE_EXCHANGE.mutable())) {
                method.rewriteStrings(1, "redirect URI") { if (it == RifUrls.STOCK_REDIRECT) redirect else null }
            }
            // The client ID, set after the app decodes its own.
            val setClientId = authorize.only(
                "client ID",
                string("client_id"),
                methodCall(definingClass = "Landroid/net/Uri\$Builder;", name = "appendQueryParameter"),
            ) + 1
            authorize.insert(setClientId, "const-string v${authorize.registers(setClientId)[2]}, \"$id\"")
            // The login WebView takes Reddit's answer at the redirect URI's address only.
            callback.checkCallback(redirect)
            RifMembers.TOKEN_HEADER.mutable().replaceBody(
                """
                    const-string v0, "Authorization"
                    const-string v1, "${OAuthOptions.basicAuthorization(id)}"
                    invoke-virtual { p2, v0, v1 }, ${RifMembers.SET_HEADER.smali()}
                    return-void
                """,
                locals = 2,
            )

            // Logged out, every Reddit API request takes the app-only token; see AppToken in behaviour/.
            RifMembers.TAKES_APP_TOKEN.mutable().replaceBody(
                """
                    invoke-static { p0 }, ${SPOOF["usesAppToken"]}
                    move-result p0
                    return p0
                """,
            )
            // The note of which client the token was issued to is kept in the app's preferences.
            RifMembers.APP_START.mutable().insert(0, "invoke-static/range { p0 .. p0 }, ${SPOOF["init"]}")
            RifMembers.APP_TOKEN.mutable().keepAppTokenOfThisClient()
            fillStandIn(SPOOF.method("clientId"), id)

            // Reddit blocks the login page when the WebView identifies itself as the API client.
            val settings = RifMembers.LOGIN_SETTINGS.mutable()
            settings.removeInstruction(settings.only("User-Agent override", methodCall(definingClass = "Landroid/webkit/WebSettings;", name = "setUserAgentString")))
            RifMembers.USER_AGENT.mutable().alwaysReturn(agent)
        }
    }

/**
 * Makes the app-only token getter get a new token when the cached one wasn't issued to this client ID, and note each
 * token it hands out; see SpoofClient.appTokenExpiry.
 */
private fun MutableMethod.keepAppTokenOfThisClient() {
    // It reads the token, then its expiry, a long.
    val read = only(
        "cached token and its expiry",
        methodCall(parameters = listOf(), returnType = "Ljava/lang/String;"),
        opcode(Opcode.MOVE_RESULT_OBJECT),
        methodCall(parameters = listOf(), returnType = "J"),
        opcode(Opcode.MOVE_RESULT_WIDE),
    )
    val token = registers(read + 1).first()
    val expiry = registers(read + 3).first()
    val end = only("return", opcode(Opcode.RETURN_OBJECT))
    insert(end, "invoke-static { v${registers(end).first()} }, ${SPOOF["appTokenIssued"]}")
    pass(read + 4, "v$expiry", SPOOF.method("appTokenExpiry"), "v$token, v$expiry, v${expiry + 1}")
}

/**
 * Makes the login WebView's callback take only Reddit's answer at the [redirect] URI's address: its prefix check becomes
 * SpoofClient.matchesEndpoint, and it stays on the page when SpoofClient says a navigation can't be this login's answer.
 */
private fun MutableMethod.checkCallback(redirect: String) {
    val check = only("prefix check", string(redirect), methodCall(definingClass = "Ljava/lang/String;", name = "startsWith")) + 1
    val (url, prefix) = registers(check)
    replace(check, "invoke-static { v$url, v$prefix }, ${SPOOF["matchesEndpoint"]}")
    fillStandIn(
        SPOOF.method("isLoginState"),
        locals = 1,
        """
            invoke-static { }, ${RifMembers.LOGIN_SESSION.smali()}
            move-result-object v0
            invoke-virtual { v0, p0 }, ${RifMembers.IS_LOGIN_STATE.smali()}
            move-result v0
            return v0
        """,
    )
    returnIf(
        0,
        locals = 1,
        """
            const-string v0, "$redirect"
            invoke-static { p2, v0 }, ${SPOOF["ignores"]}
        """,
    )
}
