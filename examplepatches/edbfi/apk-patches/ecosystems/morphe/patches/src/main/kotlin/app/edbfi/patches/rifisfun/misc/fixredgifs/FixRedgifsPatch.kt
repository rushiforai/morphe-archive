// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.rifisfun.misc.fixredgifs

import app.edbfi.patches.rifisfun.OkHttpClientFactoryFingerprint
import app.edbfi.patches.rifisfun.RIF_IS_FUN
import app.edbfi.patches.rifisfun.misc.extension.EXTENSION
import app.edbfi.patches.rifisfun.misc.extension.extensionPatch
import app.edbfi.patches.shared.Edit
import app.edbfi.patches.shared.insert
import app.edbfi.patches.shared.one
import app.edbfi.patches.shared.prototype
import app.edbfi.patches.shared.replace
import app.edbfi.patches.shared.replaceBody
import app.edbfi.patches.shared.smali
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val REDGIFS = "$EXTENSION/Redgifs;"

@Suppress("unused")
val fixRedgifsPatch =
    patch(
        name = "Fix Redgifs",
        description = "Fixes Redgifs videos not loading.",
        default = true,
    ) {
        compatibleWith(RIF_IS_FUN)
        dependsOn(extensionPatch)

        execute {
            val tokenRequest = ClientTokenFingerprint.matchSingle().method
            val lookup = tokenRequest.definingClass
            // The class that builds the app's OkHttp clients, whose fingerprint must match one method.
            val factory = OkHttpClientFactoryFingerprint.matchSingle().originalClassDef.type
            val edits =
                listOf(
                    useTemporaryTokens(tokenRequest, lookup),
                    sendTheTokensUserAgent(lookup, factory),
                    lowercaseGifIds(lookup),
                    unpinRedgifs(factory),
                )
            edits.forEach { it.apply() }
        }
    }

/**
 * Makes the lookup's token getter hand out Redgifs' temporary tokens. The lookup tries again once with a new token
 * when Redgifs rejects one (400, 401, 403), unless its flag says the token was new already; the getter learns of a
 * rejection from the status the lookup kept, and sets that flag as the app's own token request does, so a rejected
 * new token ends the lookup instead of trying forever.
 */
private fun useTemporaryTokens(
    tokenRequest: MutableMethod,
    lookup: String,
): Edit {
    val getter = TokenGetterFingerprint(lookup).matchSingle().method
    val send = LookupFingerprint(lookup, getter).matchSingle().method
    val fields = classDefByOrNull(lookup)?.fields?.filter { !AccessFlags.STATIC.isSet(it.accessFlags) } ?: throw PatchException("No class $lookup")
    val status = fields.singleOrNull { it.type == "I" } ?: throw PatchException("Expected one int field, the last status, in $lookup")
    val renewed = fields.singleOrNull { it.type == "Z" } ?: throw PatchException("Expected one boolean field, the new-token flag, in $lookup")

    // The lookup keeps the status and reads the flag before trying again; the token request sets the flag.
    fun MutableMethod.accesses(
        opcode: Opcode,
        field: String,
    ) = instructions.any { it.opcode == opcode && it.getReference<FieldReference>()?.let { ref -> ref.name == field && ref.definingClass == lookup } == true }

    val keepsStatus = send.accesses(Opcode.IPUT, status.name)
    val readsFlag = send.accesses(Opcode.IGET_BOOLEAN, renewed.name)
    val setsFlag = tokenRequest.accesses(Opcode.IPUT_BOOLEAN, renewed.name)
    if (!keepsStatus || !readsFlag || !setsFlag) throw PatchException("The Redgifs lookup no longer keeps the status and new-token flag the token getter uses")

    return getter.replaceBody(
        """
            iget v0, p0, ${status.smali()}
            if-eqz v0, :first_try
            const/4 v1, 0x1
            iput-boolean v1, p0, ${renewed.smali()}
            :first_try
            invoke-static { v0 }, $REDGIFS->token(I)Ljava/lang/String;
            move-result-object v0
            return-object v0
        """,
        locals = 2,
    )
}

/** Temporary tokens are bound to the User-Agent they were issued to: the lookup sends that one, not Reddit's. */
private fun sendTheTokensUserAgent(
    lookup: String,
    factory: String,
): Edit {
    val setter = UserAgentSetterFingerprint(lookup).matchSingle().method
    // The app's User-Agent comes from the OkHttp client factory.
    val calls =
        setter.instructions.withIndex().filter { (_, instruction) ->
            val reference = instruction.getReference<MethodReference>()
            instruction.opcode == Opcode.INVOKE_STATIC && reference != null && reference.definingClass == factory &&
                reference.prototype == "()Ljava/lang/String;"
        }
    val index = calls.one("User-Agent call in ${setter.name}").index
    return setter.replace(index, "invoke-static { }, $REDGIFS->userAgent()Ljava/lang/String;")
}

/** The API knows gif IDs only in lowercase; the app keeps the case of the link it took one from. */
private fun lowercaseGifIds(lookup: String): Edit {
    val path = GifPathFingerprint.matchSingle().method
    if (classDefByOrNull(path.definingClass)?.superclass != lookup) throw PatchException("${path.definingClass} builds the gif path but doesn't extend $lookup")
    return path.insert(
        0,
        """
            invoke-static/range { p0 .. p0 }, $REDGIFS->gifId(Ljava/lang/String;)Ljava/lang/String;
            move-result-object p0
        """,
    )
}

/**
 * The app pins api.redgifs.com to keys Redgifs no longer uses, so every request there fails. Its host names are
 * scrambled and decoded at runtime, so OkHttp's method that adds a host's pins passes them all through the extension,
 * which drops only api.redgifs.com's. That host is still checked against the system's CAs.
 */
private fun unpinRedgifs(factory: String): Edit {
    val add = AddPinsFingerprint.matchSingle().method
    val caller = AddPinsCallerFingerprint(add).matchSingle().originalMethod
    if (caller.definingClass != factory) throw PatchException("${caller.definingClass} adds certificate pins, expected only $factory to")
    return add.insert(
        0,
        """
            invoke-static/range { p1 .. p2 }, $REDGIFS->pins(Ljava/lang/String;[Ljava/lang/String;)[Ljava/lang/String;
            move-result-object p2
        """,
    )
}
