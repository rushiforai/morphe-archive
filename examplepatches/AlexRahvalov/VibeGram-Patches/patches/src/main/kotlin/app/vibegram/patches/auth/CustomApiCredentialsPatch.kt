package app.vibegram.patches.auth

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import com.android.tools.smali.dexlib2.Opcode
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.newInstance
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * Supplies API credentials as local patcher options.
 *
 * No credential defaults are embedded in the patch bundle. Values are applied only
 * to the matching authentication request fields while the target APK is patched.
 */
@Suppress("unused")
val customApiCredentialsPatch = patch(
    name = "Custom API Credentials",
    description = "Set API credentials locally when patching the Telegram client.",
    default = false
) {
    compatibleWith(
        Compatibility(
            name = "Telegram Android",
            packageName = "org.telegram.messenger",
            targets = listOf(AppTarget(version = "13.4.6"))
        )
    )

    val apiId by intOption(
        key = "api_id",
        title = "API ID",
        description = "Positive API identifier supplied locally to the patcher.",
        required = true,
        validator = { value -> value != null && value > 0 }
    )
    val apiHash by stringOption(
        key = "api_hash",
        title = "API Hash",
        description = "32-character hexadecimal API hash supplied locally to the patcher.",
        required = true,
        validator = { value -> value?.matches(Regex("[0-9a-fA-F]{32}")) == true }
    )

    execute {
        val resolvedApiId = requireNotNull(apiId) { "API ID is required." }
        val resolvedApiHash = requireNotNull(apiHash) { "API Hash is required." }

        patchAuthRequest(
            requestType = "Lorg/telegram/tgnet/TLRPC\$TL_auth_sendCode;",
            apiId = resolvedApiId,
            apiHash = resolvedApiHash,
            hashFirst = true
        )
        patchAuthRequest(
            requestType = "Lorg/telegram/tgnet/TLRPC\$TL_auth_initFirebasePnvLogin;",
            apiId = resolvedApiId,
            apiHash = resolvedApiHash,
            hashFirst = false
        )
        patchAuthRequest(
            requestType = "Lorg/telegram/tgnet/tl/TL_account\$initPasskeyLogin;",
            apiId = resolvedApiId,
            apiHash = resolvedApiHash,
            hashFirst = false
        )
    }
}

private fun patchAuthRequest(
    requestType: String,
    apiId: Int,
    apiHash: String,
    hashFirst: Boolean
) {
    val hashLoad = fieldAccess(
        opcode = Opcode.SGET_OBJECT,
        type = "Ljava/lang/String;",
        location = InstructionLocation.MatchAfterWithin(3)
    )
    val hashStore = fieldAccess(
        opcode = Opcode.IPUT_OBJECT,
        definingClass = requestType,
        name = "api_hash",
        type = "Ljava/lang/String;",
        location = InstructionLocation.MatchAfterImmediately()
    )
    val idLoad = fieldAccess(
        opcode = Opcode.SGET_BYTE,
        type = "B",
        location = InstructionLocation.MatchAfterWithin(3)
    )
    val idStore = fieldAccess(
        opcode = Opcode.IPUT,
        definingClass = requestType,
        name = "api_id",
        type = "I",
        location = InstructionLocation.MatchAfterImmediately()
    )

    val filters = if (hashFirst) {
        listOf(newInstance(type = requestType), hashLoad, hashStore, idLoad, idStore)
    } else {
        listOf(newInstance(type = requestType), idLoad, idStore, hashLoad, hashStore)
    }
    val match = Fingerprint(filters = filters).matchAll(1..1).single()

    val hashIndex = if (hashFirst) 1 else 3
    val idIndex = if (hashFirst) 3 else 1

    val hashMatch = match.instructionMatches[hashIndex]
    val hashRegister = hashMatch.getInstruction<OneRegisterInstruction>().registerA
    match.method.replaceInstruction(
        hashMatch.index,
        "const-string v$hashRegister, \"$apiHash\""
    )

    val idMatch = match.instructionMatches[idIndex]
    val idRegister = idMatch.getInstruction<OneRegisterInstruction>().registerA
    match.method.replaceInstruction(
        idMatch.index,
        "const v$idRegister, 0x${apiId.toString(16)}"
    )
}
