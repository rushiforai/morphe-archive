// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.rifisfun.api.spoofclient

import app.edbfi.behaviour.reddit.oauth.OAuthOptions
import app.edbfi.patches.rifisfun.OkHttpClientFactoryFingerprint
import app.edbfi.patches.rifisfun.RIF_IS_FUN
import app.edbfi.patches.rifisfun.UserAgentFingerprint
import app.edbfi.patches.rifisfun.misc.extension.EXTENSION
import app.edbfi.patches.rifisfun.misc.extension.extensionPatch
import app.edbfi.patches.shared.Edit
import app.edbfi.patches.shared.checkKeeps
import app.edbfi.patches.shared.checkNoBranchTo
import app.edbfi.patches.shared.ignoreInvalidResponses
import app.edbfi.patches.shared.queryParameterRead
import app.edbfi.patches.shared.resultOfOneCall
import app.edbfi.patches.shared.returnEarlyEdit
import app.edbfi.patches.shared.rewriteStrings
import app.edbfi.patches.shared.string
import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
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
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SPOOF = "$EXTENSION/SpoofClient;"

// The app sent old.reddit.com's compact page, which now redirects to the full one; www.reddit.com serves Reddit's
// current login on the same page.
private const val AUTHORIZE_URL = "https://www.reddit.com/api/v1/authorize"

@Suppress("unused")
val spoofClientPatch =
    patch(
        name = "Spoof client",
        description = "Restores login and browsing by using another app's Reddit OAuth client.",
        default = true,
    ) {
        compatibleWith(RIF_IS_FUN)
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
            description = "The User-Agent of the app that owns the client ID, used for Reddit API requests.",
            required = true,
        ) { OAuthOptions.userAgentProblem(it) == null }

        execute {
            val id = clientId!!
            val redirect = redirectUri!!
            val agent = OAuthOptions.userAgent(userAgent!!)

            // The authorize URL: its host and, after the app decodes its own, the client ID.
            val authorize = AuthorizeUrlFingerprint.matchSingle().method
            val toAuthorizeUrl = authorize.rewriteStrings { if (it == APP_AUTHORIZE_URL) AUTHORIZE_URL else null }.expect(1, "authorize URL")
            val setClientId = authorize.setQueryParameter("client_id", id)

            // The redirect URI: in the authorize URL, where the login WebView catches the redirect, and in the code
            // exchange, which Reddit checks against the authorize request.
            val redirectMethods = RedirectUriFingerprint.matchAll().map { it.method }
            val redirectEdits = redirectMethods.map { method -> method.rewriteStrings { if (it == APP_REDIRECT_URI) redirect else null } }
            val catches = redirectMethods.count { it.name == "shouldOverrideUrlLoading" }
            val exchanges = redirectMethods.count { method -> method.instructions.any { it.string == "authorization_code" } }
            // Count the literals, not the edits: a redirect URI equal to the app's own changes none of them.
            val literals = redirectMethods.sumOf { method -> method.instructions.count { it.string == APP_REDIRECT_URI } }
            if (literals != 3 || catches != 1 || exchanges != 1 || redirectMethods.none { it.definingClass == authorize.definingClass && it.name == authorize.name }) {
                throw PatchException(
                    "Expected the redirect URI once each in the authorize URL, the WebView's redirect catch and the code exchange, " +
                        "found it in ${redirectMethods.map { "${it.definingClass}->${it.name}" }}",
                )
            }

            // The login WebView's callback: Reddit's answer at the redirect URI's address only, and an error only
            // with the login's state.
            val checkCallback = LoginCallbackFingerprint.matchSingle().method.checkCallback(authorize.definingClass)

            val basic = BasicAuthFingerprint.matchSingle().setBasicCredentials(OAuthOptions.basicCredentials(id))

            // Logged out, every Reddit API request takes the app-only token; see behaviour/app/reddit/api.
            val appTokenCheck = AppTokenCheckFingerprint.matchSingle().method
            if ((appTokenCheck.implementation?.registerCount ?: 0) < 1) throw PatchException("${appTokenCheck.name} has no register")
            val keepAppToken = AppTokenFingerprint.matchSingle().method.keepAppTokenOfThisClient()

            // Reddit blocks the login page when the WebView identifies itself as the API client.
            val loginSettings = LoginSettingsFingerprint.matchSingle().method
            val setters = loginSettings.instructions.withIndex().filter { it.value.isStringCall("Landroid/webkit/WebSettings;", "setUserAgentString") }
            val setter = setters.singleOrNull()?.index ?: throw PatchException("Expected one login User-Agent override, found ${setters.size}")
            val keepBrowserAgent = Edit(1) { loginSettings.removeInstruction(setter) }

            // The User-Agent method's class fingerprint must be unique too: the class fingerprint resolves to its first match.
            OkHttpClientFactoryFingerprint.matchSingle()
            val returns =
                listOf(
                    UserAgentFingerprint.matchSingle().method.returnEarlyEdit(agent),
                    ClientIdOptionFingerprint.matchSingle().method.returnEarlyEdit(id),
                )

            // String rewrites first: they hold indices that the inserts after them would move.
            (listOf(toAuthorizeUrl) + redirectEdits + setClientId + checkCallback + basic + keepAppToken + keepBrowserAgent + returns).forEach { it.apply() }
            appTokenCheck.addInstructions(
                0,
                """
                    invoke-static/range { p0 .. p0 }, $SPOOF->usesAppToken(Landroid/net/Uri;)Z
                    move-result p0
                    return p0
                """,
            )
        }
    }

/**
 * Sends [value] as the query parameter [name] of the URL the method builds: the value register of its
 * `appendQueryParameter(name, value)` call gets [value] just before the call.
 */
private fun MutableMethod.setQueryParameter(
    name: String,
    value: String,
): Edit {
    val calls =
        instructions.withIndex().filter { (index, instruction) ->
            instruction.isStringCall("Landroid/net/Uri\$Builder;", "appendQueryParameter") && index > 0 &&
                getInstruction<Instruction>(index - 1).let { it.string == name && (it as OneRegisterInstruction).registerA == (instruction as FiveRegisterInstruction).registerD }
        }
    val index = calls.singleOrNull()?.index ?: throw PatchException("Expected one $name parameter in ${this.name}, found ${calls.size}")
    val register = getInstruction<FiveRegisterInstruction>(index).registerE
    checkNoBranchTo(index)
    return Edit(1) { addInstructions(index, "const-string v$register, \"$value\"") }
}

/**
 * Makes the Basic authorization the matched method builds, `"Basic " + base64(id:secret)`, `"Basic " + [credentials]`.
 * The fingerprint's filters are the prefix and the two appends right after it.
 */
private fun Match.setBasicCredentials(credentials: String): Edit {
    val (prefix, appendPrefix, appendCredentials) = instructionMatches
    if (appendPrefix.getInstruction<FiveRegisterInstruction>().registerD != prefix.getInstruction<OneRegisterInstruction>().registerA) {
        throw PatchException("${method.name} doesn't append \"Basic \" right after loading it")
    }
    val register = appendCredentials.getInstruction<FiveRegisterInstruction>().registerD
    val target = method
    target.checkNoBranchTo(appendCredentials.index)
    return Edit(1) { target.addInstructions(appendCredentials.index, "const-string v$register, \"$credentials\"") }
}

/**
 * Makes the app-only token getter get a new token when the cached one wasn't issued to this client ID, and note each
 * token it hands out; see SpoofClient.appTokenExpiry.
 */
private fun MutableMethod.keepAppTokenOfThisClient(): Edit {
    // The first long it reads is the expiry; the time comes after.
    val expiry = instructions.indexOfFirst { it.opcode == Opcode.MOVE_RESULT_WIDE }
    val readToken = expiry - 2
    if (readToken < 0 ||
        getInstruction<Instruction>(expiry - 1).let { it.opcode != Opcode.INVOKE_VIRTUAL || it.getReference<MethodReference>()?.returnType != "J" } ||
        getInstruction<Instruction>(readToken).opcode != Opcode.MOVE_RESULT_OBJECT
    ) {
        throw PatchException("$name doesn't read the token right before its expiry")
    }
    val token = getInstruction<OneRegisterInstruction>(readToken).registerA
    val expiryRegister = getInstruction<OneRegisterInstruction>(expiry).registerA
    val returns = instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }.map { it.index }
    val returnIndex = returns.singleOrNull() ?: throw PatchException("Expected one return in $name, found ${returns.size}")
    val returned = getInstruction<OneRegisterInstruction>(returnIndex).registerA
    if (listOf(token, expiryRegister + 1, returned).any { it > 15 }) throw PatchException("$name uses registers above v15")
    // The expiry's move-result-wide writes both halves of the pair; the token must survive it to reach the hook.
    if (token == expiryRegister || token == expiryRegister + 1) throw PatchException("$name reads its expiry into the token's register")
    checkNoBranchTo(expiry + 1)
    checkNoBranchTo(returnIndex)
    return Edit(2) {
        addInstructions(returnIndex, "invoke-static { v$returned }, $SPOOF->appTokenIssued(Ljava/lang/String;)V")
        addInstructions(
            expiry + 1,
            """
                invoke-static { v$token, v$expiryRegister, v${expiryRegister + 1} }, $SPOOF->appTokenExpiry(Ljava/lang/String;J)J
                move-result-wide v$expiryRegister
            """,
        )
    }
}

/** Whether this is a virtual call to [definingClass]'s [name] that takes only strings. */
private fun Instruction.isStringCall(
    definingClass: String,
    name: String,
): Boolean {
    val reference = getReference<MethodReference>() ?: return false
    return opcode == Opcode.INVOKE_VIRTUAL && reference.definingClass == definingClass && reference.name == name &&
        reference.parameterTypes.all { it == "Ljava/lang/String;" }
}

/**
 * Makes the login WebView's callback take only Reddit's answer at the redirect URI's address: the prefix check becomes
 * SpoofClient.matchesEndpoint, a navigation there that isn't Reddit's answer is ignored, and so is an error whose state
 * isn't the login's. A code with another state still gets the app's own error: the app keeps its state only while its
 * process lives. [helper] is the OAuth helper class, which holds the login's state.
 */
private fun MutableMethod.checkCallback(helper: String): Edit {
    // The redirect URI, then url.startsWith(redirect).
    val endpoint =
        resultOfOneCall("redirect URI prefix check") { instruction, reference ->
            instruction.opcode == Opcode.INVOKE_VIRTUAL && reference.definingClass == "Ljava/lang/String;" && reference.name == "startsWith"
        }
    val prefixCheck = getInstruction<FiveRegisterInstruction>(endpoint - 1)
    val url = prefixCheck.registerC
    val redirect = prefixCheck.registerD
    if (getInstruction<Instruction>(endpoint - 2).let { it.string != APP_REDIRECT_URI || (it as OneRegisterInstruction).registerA != redirect } ||
        url != implementation!!.registerCount - 1
    ) {
        throw PatchException("$name doesn't check that its URL starts with the redirect URI")
    }
    val ignoreInvalid = ignoreInvalidResponses(endpoint, url, "$SPOOF->validResponse(Ljava/lang/String;)Z")

    // An error goes first, without a state check: TextUtils.isEmpty(error) falls through to it.
    val (stateRead, _) = queryParameterRead("state")
    val state = getInstruction<OneRegisterInstruction>(stateRead).registerA
    val (errorRead, _) = queryParameterRead("error")
    val error = getInstruction<OneRegisterInstruction>(errorRead).registerA
    val noError =
        resultOfOneCall("error check") { instruction, reference ->
            instruction.opcode == Opcode.INVOKE_STATIC && reference.definingClass == "Landroid/text/TextUtils;" &&
                reference.name == "isEmpty" && (instruction as FiveRegisterInstruction).registerC == error
        }
    if (stateRead >= noError) throw PatchException("$name reads its state after its error check")
    val scratch = getInstruction<OneRegisterInstruction>(noError).registerA
    if (scratch > 15 || state > 15) throw PatchException("$name keeps its state or error check above v15")
    checkKeeps(state, stateRead + 1..noError)
    val session = singleCall(Opcode.INVOKE_STATIC) { it.definingClass == helper && it.parameterTypes.isEmpty() && it.returnType == helper }
    val stateCheck =
        singleCall(Opcode.INVOKE_VIRTUAL) {
            it.definingClass == helper && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") && it.returnType == "Z"
        }
    val onError = noError + 1
    checkNoBranchTo(onError)
    if (onError <= endpoint) throw PatchException("$name checks its error before the endpoint")

    return Edit(3) {
        // The last insert first, so the earlier ones don't move it. The check's result register is 0 on the way to the
        // error, and goes back to 0 when the state is the login's.
        addInstructionsWithLabels(
            onError,
            """
                if-nez v$scratch, :stock
                invoke-static { }, $session
                move-result-object v$scratch
                invoke-virtual { v$scratch, v$state }, $stateCheck
                move-result v$scratch
                if-nez v$scratch, :login
                const/4 v$scratch, 0x1
                return v$scratch
                :login
                const/4 v$scratch, 0x0
            """,
            ExternalLabel("stock", getInstruction(onError)),
        )
        replaceInstruction(
            endpoint - 1,
            "invoke-static { v$url, v$redirect }, $SPOOF->matchesEndpoint(Ljava/lang/String;Ljava/lang/String;)Z",
        )
        ignoreInvalid.apply()
    }
}

/** The one call of [opcode] in the method whose reference [accepts], as smali. */
private fun MutableMethod.singleCall(
    opcode: Opcode,
    accepts: (MethodReference) -> Boolean,
): String {
    val references = instructions.filter { it.opcode == opcode }.mapNotNull { it.getReference<MethodReference>() }.filter(accepts).distinct()
    val reference = references.singleOrNull() ?: throw PatchException("Expected one such ${opcode.name} in $name, found ${references.size}")
    return "${reference.definingClass}->${reference.name}(${reference.parameterTypes.joinToString("")})${reference.returnType}"
}
