package app.template.patches.telegram.auth

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.TELEGRAM_COMPATIBILITY
import app.template.patches.shared.Constants.TELEGRAM_WEB_COMPATIBILITY
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val CODE_SETTINGS = "Lorg/telegram/tgnet/TLRPC\$TL_codeSettings;"
private const val ALLOW_FIREBASE = "allow_firebase"
private const val LOGOUT_TOKENS = "logout_tokens"

private val Telegram1346LoginCodeSettingsAndroidFingerprint = Fingerprint(
    definingClass = "Lmd6;", name = "h", parameters = listOf("Ljava/lang/String;"), returnType = "V",
    custom = { method, _ ->
        val instructions = method.implementation?.instructions?.toList().orEmpty()
        val firebaseWrites = instructions.count { instruction ->
            val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            instruction.opcode == Opcode.IPUT_BOOLEAN &&
                field?.definingClass == CODE_SETTINGS && field.name == ALLOW_FIREBASE && field.type == "Z"
        }
        firebaseWrites == 2 && instructions.any { instruction ->
            val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            field?.definingClass == CODE_SETTINGS && field.name == LOGOUT_TOKENS
        }
    },
)
private val Telegram1346LoginCodeSettingsWebFingerprint = Fingerprint(
    definingClass = "Lrd6;", name = "h", parameters = listOf("Ljava/lang/String;"), returnType = "V",
    custom = { method, _ ->
        val instructions = method.implementation?.instructions?.toList().orEmpty()
        val firebaseWrites = instructions.count { instruction ->
            val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            instruction.opcode == Opcode.IPUT_BOOLEAN &&
                field?.definingClass == CODE_SETTINGS && field.name == ALLOW_FIREBASE && field.type == "Z"
        }
        firebaseWrites == 2 && instructions.any { instruction ->
            val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            field?.definingClass == CODE_SETTINGS && field.name == LOGOUT_TOKENS
        }
    },
)

/**
 * Telegram 13.4.6: Lmd6;->h(String) / Lrd6;->h(String) builds the initial auth.sendCode CodeSettings.
 * Its stock logic sets allow_firebase from Google Play Services availability and
 * may clear it for other conditions. We replace only the value register used by the
 * first allow_firebase write with a known zero register. The original hasServices()
 * result remains intact for allow_app_hash, and logout_tokens remain untouched.
 */
@Suppress("unused")
val telegramPreferInAppLoginCodePatch = patch(
    name = "Prefer in-app login codes",
    description = "Disables Firebase SMS eligibility in the initial login request so Telegram can select another supported method, including a code in an existing Telegram session when its servers permit it. Does not force server-side delivery or bypass email, 2-step verification, or other authentication requirements.",
    default = false,
) {
    compatibleWith(
        TELEGRAM_COMPATIBILITY, TELEGRAM_WEB_COMPATIBILITY,
    )

    execute {
        val android1346 = Telegram1346LoginCodeSettingsAndroidFingerprint.methodOrNull
        val web1346 = Telegram1346LoginCodeSettingsWebFingerprint.methodOrNull
        val matched = listOfNotNull(android1346, web1346)
        if (matched.size != 1) {
            throw PatchException("Expected exactly one Telegram 13.4.6 login CodeSettings fingerprint; found Android=${android1346 != null}, Web=${web1346 != null}.")
        }
        val target = if (android1346 != null) "Telegram 13.4.6" else "Telegram Web 13.4.6"
        val zeroRegister = 8
        val method = matched.single()
        val instructions = method.implementation?.instructions?.toList()
            ?: throw PatchException("$target login CodeSettings builder has no implementation.")
        val firebaseWriteIndexes = instructions.mapIndexedNotNull { index, instruction ->
            val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            index.takeIf {
                instruction.opcode == Opcode.IPUT_BOOLEAN &&
                    field?.definingClass == CODE_SETTINGS && field.name == ALLOW_FIREBASE && field.type == "Z"
            }
        }
        if (firebaseWriteIndexes.size != 2) {
            throw PatchException("Unexpected $target allow_firebase write count: ${firebaseWriteIndexes.size}.")
        }
        val firstFirebaseWrite = firebaseWriteIndexes.first()
        val firebaseInstruction = instructions[firstFirebaseWrite] as? TwoRegisterInstruction
            ?: throw PatchException("Unexpected $target allow_firebase instruction format.")
        val settingsRegister = firebaseInstruction.registerB
        val zeroInitialized = instructions.take(firstFirebaseWrite).any { instruction ->
            instruction.opcode == Opcode.CONST_4 &&
                (instruction as? OneRegisterInstruction)?.registerA == zeroRegister &&
                (instruction as? NarrowLiteralInstruction)?.narrowLiteral == 0
        }
        if (!zeroInitialized) {
            throw PatchException("The verified zero register v$zeroRegister is not initialized in $target.")
        }
        if (firebaseInstruction.registerA == zeroRegister) {
            throw PatchException("Unexpected $target register alias between allow_firebase value and zero register.")
        }
        method.replaceInstruction(
            firstFirebaseWrite,
            "iput-boolean v$zeroRegister, v$settingsRegister, $CODE_SETTINGS->$ALLOW_FIREBASE:Z",
        )
    }
}
