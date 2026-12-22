// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.api.spoofclient

import app.edbfi.behaviour.reddit.oauth.OAuthOptions
import app.edbfi.patches.shared.Edit
import app.edbfi.patches.shared.checkKeeps
import app.edbfi.patches.shared.checkNoBranchTo
import app.edbfi.patches.shared.ignoreInvalidResponses
import app.edbfi.patches.shared.isCallTo
import app.edbfi.patches.shared.queryParameterRead
import app.edbfi.patches.shared.resultOfOneCall
import app.edbfi.patches.shared.returnEarlyEdit
import app.edbfi.patches.shared.rewriteStrings
import app.edbfi.patches.syncforreddit.SYNC_FOR_REDDIT
import app.edbfi.patches.syncforreddit.misc.extension.EXTENSION
import app.edbfi.patches.syncforreddit.misc.extension.extensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val WWW_HOST = "https://www.reddit.com/"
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
            // The login WebView's callback: Reddit's answer at the redirect URI's address only, and an error only with
            // the login's state.
            val redirectCheck = RedirectCheckFingerprint.matchSingle().method
            val checkRedirect = redirectCheck.matchEndpoint(redirectMethod)
            val checkCallback = LoginCallbackFingerprint.matchSingle().method.checkCallback(redirectCheck, redirectMethod.definingClass)

            val edits =
                listOf(
                    checkRedirect,
                    checkCallback,
                    CodeExchangeFingerprint.matchSingle().method.encodeCode(),
                    redirectMethod.returnEarlyEdit(redirectUri!!),
                    BasicAuthFingerprint.matchSingle().method.returnEarlyEdit(basic),
                    UserAgentFingerprint.matchSingle().method.returnEarlyEdit(OAuthOptions.userAgent(userAgent!!)),
                )

            // The client ID is a literal in the authorize URL; the redirect URI is appended from the method above.
            val withClientId = AuthorizeUrlFingerprint.matchSingle().method.rewriteStrings { it.withClientId(id) }.expect(1, "authorize URL")

            // ssl.reddit.com answers 301 to www.reddit.com, which turns the token POSTs into GETs.
            val toWww = SslUrlFingerprint.matchAllOrNull().orEmpty().map { match -> match.method.rewriteStrings { it.onWwwHost() } }
            if (toWww.sumOf { it.count } == 0) throw PatchException("Found no ssl.reddit.com URLs to rewrite")

            // The authorize URL is an ssl.reddit.com URL too: its host is rewritten after its client ID. The returns go in
            // last, as they move the instructions the rewrites point at.
            (listOf(withClientId) + toWww + edits).forEach { it.apply() }
        }
    }

private fun String.withClientId(id: String) = if (startsWith(AUTHORIZE_PREFIX)) replace(Regex("client_id=[^&]*"), "client_id=$id") else null

private fun String.onWwwHost() = if (startsWith(SSL_HOST)) WWW_HOST + removePrefix(SSL_HOST) else null

/**
 * Replaces the redirect check's body, a prefix check, with SpoofClient.matchesEndpoint of the URL and the redirect URI
 * that [redirect] returns.
 */
private fun MutableMethod.matchEndpoint(redirect: MutableMethod): Edit {
    val registers = implementation?.registerCount ?: 0
    if (registers !in 2..16) throw PatchException("$name has no register to spare, or too many")
    val url = registers - 1
    return Edit(1) {
        addInstructions(
            0,
            """
                invoke-static { }, ${redirect.definingClass}->${redirect.name}()Ljava/lang/String;
                move-result-object v0
                invoke-static { v$url, v0 }, $SPOOF->matchesEndpoint(Ljava/lang/String;Ljava/lang/String;)Z
                move-result v0
                return v0
            """,
        )
    }
}

/**
 * Makes the login WebView's callback ignore a navigation to the redirect URI that isn't Reddit's answer, and an error
 * whose state isn't the login's. A code with another state still gets Sync's own error. [helper] is
 * `OAuthLoginHelper`, which holds the login's state and [redirectCheck].
 */
private fun MutableMethod.checkCallback(
    redirectCheck: MutableMethod,
    helper: String,
): Edit {
    val endpoint = resultOfOneCall("redirect URI check") { _, reference -> isCallTo(reference, redirectCheck) }
    val url = getInstruction<FiveRegisterInstruction>(endpoint - 1).registerC
    if (url != implementation!!.registerCount - 1) throw PatchException("$name doesn't check its URL")
    val ignoreInvalid = ignoreInvalidResponses(endpoint, url, "$SPOOF->validResponse(Ljava/lang/String;)Z")

    // OAuthLoginHelper compares the URL's state with the login's, before reading the code or the error.
    val (stateRead, uri) = queryParameterRead("state")
    val stateOk =
        resultOfOneCall("state check") { instruction, reference ->
            instruction.opcode == Opcode.INVOKE_STATIC && reference.definingClass == helper && reference.returnType == "Z" &&
                reference.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", "Ljava/lang/String;")
        }
    if (stateOk <= endpoint || stateRead >= stateOk) throw PatchException("$name doesn't check the state after the URL")
    checkKeeps(uri, stateRead..stateOk)
    val result = getInstruction<OneRegisterInstruction>(stateOk).registerA
    if (result > 15) throw PatchException("$name keeps its state check above v15")
    val onBadState = stateOk + 1
    checkNoBranchTo(onBadState)

    return Edit(2) {
        // The last insert first, so it doesn't move the other. The check's result register is 0 on the way to the error.
        addInstructionsWithLabels(
            onBadState,
            """
                if-nez v$result, :stock
                invoke-static/range { v$uri .. v$uri }, $SPOOF->hasError(Landroid/net/Uri;)Z
                move-result v$result
                if-eqz v$result, :stock
                const/4 v$result, 0x1
                return v$result
            """,
            ExternalLabel("stock", getInstruction(onBadState)),
        )
        ignoreInvalid.apply()
    }
}

/** Encodes the login code between the token form's one read of it, from the request's field, and its append. */
private fun MutableMethod.encodeCode(): Edit {
    val reads =
        instructions.withIndex().filter { (_, instruction) ->
            instruction.opcode == Opcode.IGET_OBJECT &&
                instruction.getReference<FieldReference>()?.let { it.definingClass == definingClass && it.type == "Ljava/lang/String;" } == true
        }
    val read = reads.singleOrNull()?.index ?: throw PatchException("Expected one read of the login code in $name, found ${reads.size}")
    val code = getInstruction<OneRegisterInstruction>(read).registerA
    val append = getInstruction<Instruction>(read + 1)
    val appended = append.getReference<MethodReference>()
    if (append.opcode != Opcode.INVOKE_VIRTUAL || appended?.definingClass != "Ljava/lang/StringBuilder;" || appended.name != "append" ||
        appended.parameterTypes.map(CharSequence::toString) != listOf("Ljava/lang/String;") ||
        (append as FiveRegisterInstruction).registerD != code
    ) {
        throw PatchException("$name doesn't append the login code it reads")
    }
    checkNoBranchTo(read + 1)
    return Edit(1) {
        addInstructions(
            read + 1,
            """
                invoke-static { v$code }, $SPOOF->encodeCode(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$code
            """,
        )
    }
}
