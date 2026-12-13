package app.template.patches.telegram.content

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.TELEGRAM_COMPATIBILITY
import app.template.patches.shared.Constants.TELEGRAM_WEB_COMPATIBILITY
import app.template.patches.telegram.signature.telegramSpoofDependency
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Telegram 13.4.6 Android/Web action processors. Suppress only the
// TL_messages_sendScreenshotNotification dispatch; preserve other action handling.
private fun telegram1346ScreenshotDispatchIndex(method: Method): Int? {
    val instructions = method.implementation?.instructions?.toList() ?: return null
    val calls = instructions.indices.filter { index ->
        val reference = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
        reference?.name == "M" && reference.returnType == "V" &&
            reference.parameterTypes.map { it.toString() } == listOf(
                "Lorg/telegram/tgnet/TLObject;",
                if (method.definingClass == "Lh4a;") "Ls07;" else "Lw07;",
                "Ljava/lang/String;",
                if (method.definingClass == "Lh4a;") "Lt3a;" else "Lt4a;",
                "Ljava/lang/Object;",
                "Ljava/util/HashMap;",
                "Z",
            ) &&
            reference.definingClass == method.definingClass &&
            instructions[index].opcode.format.size == 6
    }
    return calls.singleOrNull()
}

private val telegram1346ScreenshotAndroidFingerprint = Fingerprint(
    definingClass = "Lh4a;",
    name = "j0",
    returnType = "Z",
    parameters = listOf("J", "Ls07;", "Z"),
    custom = { method, _ -> telegram1346ScreenshotDispatchIndex(method) != null },
)

private val telegram1346ScreenshotWebFingerprint = Fingerprint(
    definingClass = "Lh5a;",
    name = "j0",
    returnType = "Z",
    parameters = listOf("J", "Lw07;", "Z"),
    custom = { method, _ -> telegram1346ScreenshotDispatchIndex(method) != null },
)

@Suppress("unused")
val telegramAntiScreenshotNotificationPatch = patch(
    name = "Anti-screenshot notification",
    description = "Blocks screenshot notifications from being sent to the other user.",
    default = true,
) {
    compatibleWith(TELEGRAM_COMPATIBILITY, TELEGRAM_WEB_COMPATIBILITY)
    dependsOn(telegramSpoofDependency())

    execute {
        val methods = listOfNotNull(
            telegram1346ScreenshotAndroidFingerprint.methodOrNull,
            telegram1346ScreenshotWebFingerprint.methodOrNull,
        ).distinct()
        require(methods.size == 1) {
            "Expected exactly one Telegram 13.4.6 screenshot action processor, found ${methods.size}"
        }

        val method = methods.single()
        val index = requireNotNull(telegram1346ScreenshotDispatchIndex(method)) {
            "Telegram 13.4.6 screenshot notification request could not be isolated"
        }
        val instructions = requireNotNull(method.implementation) {
            "Telegram 13.4.6 screenshot action processor has no implementation"
        }.instructions.toList()
        require(instructions[index].opcode.format.size == 6) {
            "Telegram 13.4.6 screenshot notification invoke is not three code units"
        }

        // Replace the three-code-unit invoke in place. Keeping its width preserves
        // all subsequent branch offsets, try ranges and the unrelated action paths.
        method.addInstructions(index, "nop\nnop")
        method.replaceInstruction(index + 2, "nop")
        val verified = requireNotNull(method.implementation).instructions.toList()
        require(verified.drop(index).take(3).let { block ->
            block.size == 3 && block.all { it.opcode == Opcode.NOP } &&
                block.sumOf { it.opcode.format.size } == 6
        }) {
            "Telegram 13.4.6 screenshot notification suppression changed the DEX instruction width"
        }
    }
}
