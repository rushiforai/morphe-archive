package app.template.patches.telegram.auth

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.TELEGRAM_1344_COMPATIBILITY
import app.template.patches.shared.Constants.TELEGRAM_WEB_1344_COMPATIBILITY
import app.template.patches.telegram.Telegram1344LoginCodeSettingsAndroidFingerprint
import app.template.patches.telegram.Telegram1344LoginCodeSettingsWebFingerprint
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val CODE_SETTINGS = "Lorg/telegram/tgnet/TLRPC\$TL_codeSettings;"
private const val ALLOW_FIREBASE = "allow_firebase"
private const val LOGOUT_TOKENS = "logout_tokens"

/**
 * Telegram 13.3.1: af0.h(String) builds the initial auth.sendCode CodeSettings.
 * Its stock logic sets allow_firebase from Google Play Services availability and
 * may clear it for other conditions. We replace only the value register used by the
 * first allow_firebase write with a known zero register. The original hasServices()
 * result remains intact for allow_app_hash, and logout_tokens remain untouched.
 */
private val Telegram1331LoginCodeSettingsFingerprint = Fingerprint(
    parameters = listOf("Ljava/lang/String;"),
    returnType = "V",
    custom = { method, classDef ->
        if (classDef.type != "Lorg/telegram/ui/af0;" || method.name != "h") {
            false
        } else {
            val instructions = method.implementation?.instructions?.toList().orEmpty()
            val firebaseWrites = instructions.mapIndexedNotNull { index, instruction ->
                val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                index.takeIf {
                    instruction.opcode == Opcode.IPUT_BOOLEAN &&
                        field?.definingClass == CODE_SETTINGS && field.name == ALLOW_FIREBASE && field.type == "Z"
                }
            }
            firebaseWrites.size == 2 && instructions.any { instruction ->
                val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                field?.definingClass == CODE_SETTINGS && field.name == LOGOUT_TOKENS
            }
        }
    },
)

/** Telegram Web 13.3.1: equivalent R8 method, independently verified in its DEX. */
private val TelegramWeb1331LoginCodeSettingsFingerprint = Fingerprint(
    parameters = listOf("Ljava/lang/String;"),
    returnType = "V",
    custom = { method, classDef ->
        if (classDef.type != "Lorg/telegram/ui/ye0;" || method.name != "h") {
            false
        } else {
            val instructions = method.implementation?.instructions?.toList().orEmpty()
            val firebaseWrites = instructions.mapIndexedNotNull { index, instruction ->
                val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                index.takeIf {
                    instruction.opcode == Opcode.IPUT_BOOLEAN &&
                        field?.definingClass == CODE_SETTINGS && field.name == ALLOW_FIREBASE && field.type == "Z"
                }
            }
            firebaseWrites.size == 2 && instructions.any { instruction ->
                val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                field?.definingClass == CODE_SETTINGS && field.name == LOGOUT_TOKENS
            }
        }
    },
)


@Suppress("unused")
val telegramPreferInAppLoginCodePatch = bytecodePatch(
    name = "Prefer in-app login codes",
    description = "Disables Firebase SMS eligibility in the initial login request so Telegram can select another supported method, including a code in an existing Telegram session when its servers permit it. Does not force server-side delivery or bypass email, 2-step verification, or other authentication requirements.",
    default = false,
) {
    compatibleWith(TELEGRAM_1344_COMPATIBILITY, TELEGRAM_WEB_1344_COMPATIBILITY)

    execute {
        val android1344 = Telegram1344LoginCodeSettingsAndroidFingerprint.methodOrNull
        val web1344 = Telegram1344LoginCodeSettingsWebFingerprint.methodOrNull
        val android1331 = Telegram1331LoginCodeSettingsFingerprint.methodOrNull
        val web1331 = TelegramWeb1331LoginCodeSettingsFingerprint.methodOrNull
        val matched = listOfNotNull(android1344, web1344, android1331, web1331)
        if (matched.size != 1) {
            throw PatchException("Expected exactly one Telegram/Web 13.4.4 or Telegram/Web 13.3.1 login CodeSettings fingerprint; found Android1344=${android1344 != null}, Web1344=${web1344 != null}, Android1331=${android1331 != null}, Web1331=${web1331 != null}.")
        }
        val target: String
        val zeroRegister: Int
        val method = when {
            android1344 != null -> {
                target = "Telegram 13.4.4"
                zeroRegister = 8
                android1344
            }
            web1344 != null -> {
                target = "Telegram Web 13.4.4"
                zeroRegister = 8
                web1344
            }
            android1331 != null -> {
                target = "Telegram 13.3.1"
                zeroRegister = 8
                android1331
            }
            else -> {
                target = "Telegram Web 13.3.1"
                zeroRegister = 9
                requireNotNull(web1331)
            }
        }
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
