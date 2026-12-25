// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.api.spoofclient

import app.edbfi.behaviour.reddit.oauth.OAuthOptions
import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.behaviour.syncforreddit.login.LoginUrls
import app.edbfi.patches.shared.alwaysReturn
import app.edbfi.patches.shared.catalogOption
import app.edbfi.patches.shared.catalogPatch
import app.edbfi.patches.shared.fillStandIn
import app.edbfi.patches.shared.mutable
import app.edbfi.patches.shared.only
import app.edbfi.patches.shared.pass
import app.edbfi.patches.shared.registers
import app.edbfi.patches.shared.replaceBody
import app.edbfi.patches.shared.returnIf
import app.edbfi.patches.shared.rewriteStrings
import app.edbfi.patches.shared.smali
import app.edbfi.patches.syncforreddit.Catalog
import app.edbfi.patches.syncforreddit.SYNC_FOR_REDDIT
import app.edbfi.patches.syncforreddit.extensionPatch
import app.edbfi.patches.syncforreddit.facade
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

private val SPOOF = facade("SpoofClient")

@Suppress("unused")
val spoofClientPatch =
    catalogPatch(Catalog.SPOOFCLIENT) {
        compatibleWith(SYNC_FOR_REDDIT)
        dependsOn(extensionPatch)

        val clientId by catalogOption(Catalog.SPOOFCLIENT_CLIENTID, OAuthOptions.DEFAULT_CLIENT_ID) { OAuthOptions.clientIdProblem(it) == null }

        val redirectUri by catalogOption(Catalog.SPOOFCLIENT_REDIRECTURI, OAuthOptions.DEFAULT_REDIRECT_URI) { OAuthOptions.redirectUriProblem(it) == null }

        val userAgent by catalogOption(Catalog.SPOOFCLIENT_USERAGENT, OAuthOptions.DEFAULT_USER_AGENT) { OAuthOptions.userAgentProblem(it) == null }

        execute {
            val id = clientId!!
            // The login's URLs, to a host that still takes them, with the client ID. The redirect URI is appended to the
            // authorize URL from REDIRECT_URI.
            for (method in SyncMembers.LOGIN_URLS) method.mutable().rewriteStrings(1, "login URL") { LoginUrls.onWww(it, id) }

            // The login WebView's callback takes Reddit's answer at the redirect URI's address only.
            val redirect = SyncMembers.REDIRECT_URI.smali()
            SyncMembers.IS_REDIRECT.mutable().replaceBody(
                """
                    invoke-static { }, $redirect
                    move-result-object v0
                    invoke-static { p0, v0 }, ${SPOOF["matchesEndpoint"]}
                    move-result p0
                    return p0
                """,
                locals = 1,
            )
            // It stays on the page when a navigation can't be this login's answer.
            fillStandIn(SPOOF.method("isLoginState"), SyncMembers.IS_LOGIN_STATE)
            SyncMembers.LOGIN_CALLBACK.mutable().returnIf(
                0,
                locals = 1,
                """
                    invoke-static { }, $redirect
                    move-result-object v0
                    invoke-static { p1, p2, v0 }, ${SPOOF["ignores"]}
                """,
            )
            // The code is encoded between the token form's read of it and its append.
            val exchange = SyncMembers.CODE_EXCHANGE.mutable()
            val read = exchange.only(
                "append of the login code",
                fieldAccess(smali = SyncMembers.LOGIN_CODE.smali(), opcode = Opcode.IGET_OBJECT),
                methodCall(smali = "Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;"),
            )
            val code = "v${exchange.registers(read).first()}"
            exchange.pass(read + 1, code, SPOOF.method("encodeCode"), code)
            SyncMembers.REDIRECT_URI.mutable().alwaysReturn(redirectUri!!)
            SyncMembers.BASIC_AUTHORIZATION.mutable().alwaysReturn(OAuthOptions.basicAuthorization(id))
            SyncMembers.USER_AGENT.mutable().alwaysReturn(OAuthOptions.userAgent(userAgent!!))
        }
    }
