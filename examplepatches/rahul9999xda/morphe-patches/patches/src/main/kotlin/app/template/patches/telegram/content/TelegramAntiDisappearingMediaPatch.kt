package app.template.patches.telegram.content

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import app.template.patches.shared.Constants.TELEGRAM_COMPATIBILITY
import app.template.patches.shared.Constants.TELEGRAM_WEB_COMPATIBILITY


private val telegram1346MessageObjectAndroidSecretMediaFingerprint = Fingerprint(
    definingClass = "Ls07;", name = "l4", returnType = "Z", parameters = emptyList(),
)
private val telegram1346MessageObjectWebSecretMediaFingerprint = Fingerprint(
    definingClass = "Lw07;", name = "l4", returnType = "Z", parameters = emptyList(),
)
private val telegram1346SecretMediaViewerCloseFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/SecretMediaViewer;", name = "c",
    returnType = "Z", parameters = listOf("Z", "Z"),
)

/**
 * The current MessageObject methods are classifiers used by the actual media
 * viewer, not safe expiry kill-switches. m5()/T7() gates opening SecretMediaViewer
 * and l4()/A6() participates in view-once callback setup. Returning false from
 * those methods blocks viewer behavior. Instead, the current R8 patch guards the
 * viewer's close-time Runnable invocation using the current MessageObject's
 * secret-media predicate. It skips only the expiry/delete callback for secret
 * media, clears the callback field normally, and leaves read-state/viewer setup
 * and non-media callbacks untouched.
 */
@Suppress("unused")
val telegramAntiDisappearingMediaPatch = patch(
    name = "Anti-disappearing media",
    description = "Keeps timed and view-once media locally after viewer close; pair with Anti-delete to retain the message after Telegram's server-side TTL deletion update.",
) {
    compatibleWith(
        TELEGRAM_COMPATIBILITY,
        TELEGRAM_WEB_COMPATIBILITY,
    )

    execute {
        val current1346Methods = listOf(
            telegram1346MessageObjectAndroidSecretMediaFingerprint,
            telegram1346MessageObjectWebSecretMediaFingerprint,
        ).mapNotNull { it.methodOrNull }.distinct()
        require(current1346Methods.size == 1) {
            "Expected exactly one Telegram 13.4.6 MessageObject.isSecretMedia()Z method, found ${current1346Methods.size}"
        }

        val messageClassifier = current1346Methods.single()
        val current1346Android = messageClassifier.definingClass == "Ls07;"
        val current1346Web = messageClassifier.definingClass == "Lw07;"
        require(current1346Android.xor(current1346Web)) {
            "Unexpected Telegram 13.4.6 secret-media classifier owner: ${messageClassifier.definingClass}"
        }

        val closeMethod = requireNotNull(telegram1346SecretMediaViewerCloseFingerprint.methodOrNull) {
            "Missing Telegram 13.4.6 SecretMediaViewer.c(ZZ)Z close method"
        }
        require(closeMethod.accessFlags and 0x8 == 0) {
            "Telegram 13.4.6 SecretMediaViewer close callback must be an instance method"
        }
        require(closeMethod.implementation!!.registerCount >= 4) {
            "Telegram 13.4.6 SecretMediaViewer close callback has insufficient scratch registers"
        }
        val instructions = requireNotNull(closeMethod.implementation) {
            "SecretMediaViewer close method has no implementation"
        }.instructions.toList()
        val runIndexes = instructions.indices.filter { index ->
            val reference = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
            reference?.definingClass == "Ljava/lang/Runnable;" &&
                reference.name == "run" && reference.parameterTypes.isEmpty() && reference.returnType == "V"
        }

        require(messageClassifier.accessFlags and 0x8 == 0) {
            "MessageObject secret-media classifier must be an instance method"
        }
        // Telegram/Web use SecretMediaViewer.g0 + o1 for the expiry callback.
        val callbackFieldName = "o1"
        val callbackIndex = run {
            // Verify the exact active message and expiry callback fields.
            val activeMessageFieldName = "g0"
            val activeMessageFieldIndexes = instructions.indices.filter { index ->
                val instruction = instructions[index]
                val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                instruction.opcode == Opcode.IGET_OBJECT &&
                    (instruction as? TwoRegisterInstruction)?.registerB == 0 &&
                    reference?.definingClass == "Lorg/telegram/ui/SecretMediaViewer;" &&
                    reference.name == activeMessageFieldName &&
                    reference.type == messageClassifier.definingClass
            }
            require(activeMessageFieldIndexes.isNotEmpty()) {
                "Could not verify SecretMediaViewer.$activeMessageFieldName as the active MessageObject field"
            }

            val callbackFieldIndexes = instructions.indices.filter { index ->
                val reference = (instructions[index] as? ReferenceInstruction)?.reference as? FieldReference
                val registers = instructions[index] as? TwoRegisterInstruction
                instructions[index].opcode == Opcode.IGET_OBJECT &&
                    registers?.registerA == 1 && registers?.registerB == 0 &&
                    reference?.definingClass == "Lorg/telegram/ui/SecretMediaViewer;" &&
                    reference.name == callbackFieldName && reference.type == "Ljava/lang/Runnable;"
            }
            require(callbackFieldIndexes.size == 1) {
                "Expected one SecretMediaViewer.$callbackFieldName close-callback read, found ${callbackFieldIndexes.size}"
            }
            val callbackFieldIndex = callbackFieldIndexes.single()
            val callbackReceiverRegister = (instructions[callbackFieldIndex] as TwoRegisterInstruction).registerA
            val closeCallbackRuns = runIndexes.filter { index ->
                val instruction = instructions[index]
                val receiver = when (instruction) {
                    is FiveRegisterInstruction -> instruction.registerC.takeIf { instruction.registerCount > 0 }
                    is RegisterRangeInstruction -> instruction.startRegister.takeIf { instruction.registerCount > 0 }
                    else -> null
                }
                index > callbackFieldIndex && receiver == callbackReceiverRegister
            }
            require(closeCallbackRuns.isNotEmpty()) {
                "No close callback Runnable.run() follows the active callback field register"
            }
            // Bind the run call to the exact callback field read so the expiry Runnable
            // is distinguished from unrelated viewer-transition callbacks.
            closeCallbackRuns.minByOrNull { it - callbackFieldIndex }!!
        }
        require(callbackIndex in runIndexes) { "Resolved callback index is not a Runnable.run() call" }

        val replacement = if (current1346Android) {
            "invoke-static {v0, v1}, Lapp/template/extension/telegram/TelegramAntiDisappearingRuntime;->runTelegramSecretMediaCloseCallback1346Android(Ljava/lang/Object;Ljava/lang/Runnable;)V"
        } else {
            "invoke-static {v0, v1}, Lapp/template/extension/telegram/TelegramAntiDisappearingRuntime;->runTelegramSecretMediaCloseCallback1346Web(Ljava/lang/Object;Ljava/lang/Runnable;)V"
        }
        // The 13.4.6 bridge preserves Telegram's timer/read lifecycle while retaining the media.
        closeMethod.replaceInstruction(callbackIndex, replacement)

        // 13.4.6 records the message before the stock timer/read lifecycle and filters only local DB deletion.
        if (current1346Android) {
            installTelegramTimedMediaRetentionHooks(true)
        } else {
            installTelegramTimedMediaRetentionHooks(false)
        }
    }
}
