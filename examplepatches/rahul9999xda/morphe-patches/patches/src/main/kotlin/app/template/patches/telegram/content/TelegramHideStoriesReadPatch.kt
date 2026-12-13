package app.template.patches.telegram.content

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.TELEGRAM_COMPATIBILITY
import app.template.patches.shared.Constants.TELEGRAM_WEB_COMPATIBILITY
import app.template.patches.telegram.Telegram1346StoriesReadReceiptAndroidFingerprint
import app.template.patches.telegram.Telegram1346StoriesReadReceiptWebFingerprint
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val telegramHideStoriesReadPatch = patch(
    name = "Hide Stories read status",
    description = "Prevents the client from processing and sending Stories read receipts.",
    default = true,
) {
    compatibleWith(
        TELEGRAM_COMPATIBILITY,
        TELEGRAM_WEB_COMPATIBILITY,
    )

    execute {
        // Telegram 13.4.6: suppress only the network request. X() also updates local
        // max_read_id and story notification state; an early return would break those
        // local updates. Both supplied APKs contain exactly one readStories sendRequest.
        val telegram1346Methods = listOf(
            Telegram1346StoriesReadReceiptAndroidFingerprint,
            Telegram1346StoriesReadReceiptWebFingerprint,
        ).mapNotNull { it.methodOrNull }.distinct()
        require(telegram1346Methods.size == 1) {
            "Expected exactly one Telegram 13.4.6 Stories receipt sender, found ${telegram1346Methods.size}"
        }
        run {
            require(telegram1346Methods.size == 1) {
                "Expected exactly one Telegram 13.4.6 Stories receipt sender, found ${telegram1346Methods.size}"
            }
            val method = telegram1346Methods.single()
            val instructions = requireNotNull(method.implementation) {
                "Telegram 13.4.6 Stories receipt sender has no implementation"
            }.instructions.toList()
            val sendIndexes = instructions.mapIndexedNotNull { index, instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                if (instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                    reference?.definingClass == "Lorg/telegram/tgnet/ConnectionsManager;" &&
                    reference.name == "sendRequest" &&
                    reference.returnType == "I" &&
                    reference.parameterTypes.map { it.toString() } == listOf(
                        "Lorg/telegram/tgnet/TLObject;",
                        "Lorg/telegram/tgnet/RequestDelegate;",
                    )
                ) index else null
            }
            require(sendIndexes.size == 1) {
                "Telegram 13.4.6 Stories sender must contain exactly one matching sendRequest, found ${sendIndexes.size}"
            }
            val index = sendIndexes.single()
            require(instructions[index].opcode.format.size == 6) {
                "Telegram 13.4.6 Stories sendRequest is not the expected three-code-unit invoke"
            }
            // Three NOP code units preserve all subsequent branch/try offsets.
            method.addInstructions(index, "nop\nnop")
            method.replaceInstruction(index + 2, "nop")
            val verified = requireNotNull(method.implementation).instructions.toList()
            require(verified.drop(index).take(3).let { block ->
                block.size == 3 && block.all { it.opcode == Opcode.NOP } &&
                    block.sumOf { it.opcode.format.size } == 6
            }) {
                "Telegram 13.4.6 Stories request suppression did not preserve invoke width"
            }
        }
    }
}
