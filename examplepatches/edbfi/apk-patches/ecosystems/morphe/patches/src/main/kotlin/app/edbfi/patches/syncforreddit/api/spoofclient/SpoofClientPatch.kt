// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.api.spoofclient

import app.edbfi.behaviour.reddit.oauth.OAuthOptions
import app.edbfi.patches.shared.Edit
import app.edbfi.patches.shared.callee
import app.edbfi.patches.shared.fillStandIn
import app.edbfi.patches.shared.insert
import app.edbfi.patches.shared.isCallTo
import app.edbfi.patches.shared.one
import app.edbfi.patches.shared.parameterList
import app.edbfi.patches.shared.prototype
import app.edbfi.patches.shared.replaceBody
import app.edbfi.patches.shared.returnEarlyEdit
import app.edbfi.patches.shared.rewriteStrings
import app.edbfi.patches.shared.smali
import app.edbfi.patches.shared.string
import app.edbfi.patches.syncforreddit.SYNC_FOR_REDDIT
import app.edbfi.patches.syncforreddit.misc.extension.EXTENSION
import app.edbfi.patches.syncforreddit.misc.extension.extensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val WWW_API = "https://www.reddit.com/api/v1/"
private const val SPOOF = "$EXTENSION/SpoofClient;"

@Suppress("unused")
val spoofClientPatch =
    patch(
        name = "Spoof client",
        description = "Restores login and browsing by using another app's Reddit OAuth client.",
        default = true,
    ) {
        compatibleWith(SYNC_FOR_REDDIT)
        dependsOn(extensionPatch)

        val clientId by stringOption(
            key = "OAuth client ID",
            default = OAuthOptions.DEFAULT_CLIENT_ID,
            description =
            "The Reddit OAuth client ID of an installed app. The default is RedReader's. " +
                "Change the redirect URI and User-Agent with it.",
            required = true,
        ) { OAuthOptions.clientIdProblem(it) == null }

        val redirectUri by stringOption(
            key = "Redirect URI",
            default = OAuthOptions.DEFAULT_REDIRECT_URI,
            description = "The redirect URI registered for the client ID, without characters that need URL encoding.",
            required = true,
        ) { OAuthOptions.redirectUriProblem(it) == null }

        val userAgent by stringOption(
            key = "User-Agent",
            default = OAuthOptions.DEFAULT_USER_AGENT,
            description = "The User-Agent sent to Reddit: that of the app the client ID belongs to.",
            required = true,
        ) { OAuthOptions.userAgentProblem(it) == null }

        execute {
            val id = clientId!!
            val basic = OAuthOptions.basicAuthorization(id)

            val redirectMethod = RedirectUriFingerprint.matchSingle().method
            // The login WebView's callback takes Reddit's answer at the redirect URI's address only.
            val redirectCheck = RedirectCheckFingerprint.matchSingle().method
            val checkRedirect = redirectCheck.replaceBody(
                """
                    invoke-static { }, ${redirectMethod.smali()}
                    move-result-object v0
                    invoke-static { p0, v0 }, $SPOOF->matchesEndpoint(Ljava/lang/String;Ljava/lang/String;)Z
                    move-result p0
                    return p0
                """,
                locals = 1,
            )
            val callback = LoginCallbackFingerprint.matchSingle().method
            callback.callee("redirect URI check", Opcode.INVOKE_STATIC) { isCallTo(it, redirectCheck) }
            val ignoreForged = callback.ignoreForgedAnswers(redirectMethod, redirectMethod.definingClass)

            val edits =
                listOf(
                    checkRedirect,
                    CodeExchangeFingerprint.matchSingle().method.encodeCode(),
                    redirectMethod.returnEarlyEdit(redirectUri!!),
                    BasicAuthFingerprint.matchSingle().method.returnEarlyEdit(basic),
                    UserAgentFingerprint.matchSingle().method.returnEarlyEdit(OAuthOptions.userAgent(userAgent!!)),
                ) + ignoreForged

            // ssl.reddit.com answers 301 to www.reddit.com, which turns the token POSTs into GETs. The client ID is a literal
            // in one of its URLs, the authorize URL; the redirect URI is appended from the method above.
            val apiMethods = SslApiFingerprint.matchAllOrNull().orEmpty().map { it.method }
            val urls = apiMethods.flatMap { method -> method.instructions.mapNotNull { it.string }.filter { it.startsWith(SSL_API) } }
            val clientIdUrl = urls.singleOrNull { "client_id=" in it }
            if (urls.size != 6 || clientIdUrl?.startsWith("${SSL_API}authorize.compact?") != true) {
                throw PatchException("Expected 6 ssl.reddit.com API URLs, only the authorize URL with a client ID, found $urls")
            }
            val toWww = apiMethods.map { method -> method.rewriteStrings { it.onWwwApi(id) } }

            // The returns go in last, as they move the instructions the rewrites point at.
            (toWww + edits).forEach { it.apply() }
        }
    }

private fun String.onWwwApi(clientId: String) = if (startsWith(SSL_API)) {
    WWW_API + removePrefix(SSL_API).replace(Regex("client_id=[^&]*"), "client_id=$clientId")
} else {
    null
}

/**
 * Makes the login WebView's callback stay on the page when [redirect], the redirect URI's method, and SpoofClient say a
 * navigation can't be this login's answer. [helper] is `OAuthLoginHelper`, which holds the login's state.
 */
private fun MutableMethod.ignoreForgedAnswers(
    redirect: MethodReference,
    helper: String,
): List<Edit> {
    val stateCheck = callee("state check", Opcode.INVOKE_STATIC) { it.definingClass == helper && it.prototype == "(Landroid/content/Context;Ljava/lang/String;)Z" }
    return listOf(
        fillStandIn(
            "$SPOOF->isLoginState(Landroid/content/Context;Ljava/lang/String;)Z",
            locals = 0,
            """
                invoke-static { p0, p1 }, ${stateCheck.smali()}
                move-result p0
                return p0
            """,
        ),
        insert(
            0,
            """
                invoke-static { }, ${redirect.smali()}
                move-result-object v0
                invoke-static { p1, p2, v0 }, $SPOOF->ignores(Landroid/webkit/WebView;Ljava/lang/String;Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :original
                return v0
            """,
            locals = 1,
        ),
    )
}

/** Encodes the login code between the token form's one read of it, from the request's field, and its append. */
private fun MutableMethod.encodeCode(): Edit {
    val reads =
        instructions.withIndex().filter { (_, instruction) ->
            instruction.opcode == Opcode.IGET_OBJECT &&
                instruction.getReference<FieldReference>()?.let { it.definingClass == definingClass && it.type == "Ljava/lang/String;" } == true
        }
    val read = reads.one("read of the login code in $name").index
    val code = getInstruction<OneRegisterInstruction>(read).registerA
    val append = getInstruction<Instruction>(read + 1)
    val appended = append.getReference<MethodReference>()
    if (append.opcode != Opcode.INVOKE_VIRTUAL || appended?.definingClass != "Ljava/lang/StringBuilder;" || appended.name != "append" ||
        appended.parameterList != "Ljava/lang/String;" ||
        (append as FiveRegisterInstruction).registerD != code
    ) {
        throw PatchException("$name doesn't append the login code it reads")
    }
    return insert(
        read + 1,
        """
            invoke-static { v$code }, $SPOOF->encodeCode(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v$code
        """,
    )
}
