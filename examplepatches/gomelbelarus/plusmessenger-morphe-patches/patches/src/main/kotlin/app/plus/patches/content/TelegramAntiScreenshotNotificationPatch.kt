// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.content

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import app.plus.patches.shared.ScreenshotNotificationSenderFingerprint
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/**
 * Anti-screenshot notification.
 *
 * В Lwzb.l0 — диспетчере действий сообщений — при TL_messageActionScreenshotTaken
 * в ветке «пользователь иной, не я» строится запрос
 * TL_messages_sendScreenshotNotification (уведомление автора сообщения о снимке).
 * Патч переключает поток сразу в общий хвост (сборка локального
 * TL_messageService + TL_messageActionScreenshotTaken),跳过 уведомления:
 * снимок регистрируется локально, но уведомление автору не отправляется.
 */
@Suppress("unused")
val telegramAntiScreenshotNotificationPatch = bytecodePatch(
    name = "Anti-screenshot notification",
    description = "Прекращает отправку уведомлений об снимке автору сообщения: " +
            "ветка TL_messages_sendScreenshotNotification в Lwzb.l0 обходится через общий хвост.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        val method = requireNotNull(ScreenshotNotificationSenderFingerprint.methodOrNull) {
            "Не найден Lwzb.l0 (диспетчер действий сообщений с sendScreenshotNotification)"
        }
        val instructions = requireNotNull(method.implementation) {
            "Lwzb.l0 не имеет кода"
        }.instructions.toList()

        // Инструкция NEW_INSTANCE TL_messages_sendScreenshotNotification — начало
        // ветки уведомления.
        val notificationIndex = instructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.NEW_INSTANCE &&
                ((instruction as ReferenceInstruction).reference as TypeReference).type ==
                    "Lorg/telegram/tgnet/TLRPC\$TL_messages_sendScreenshotNotification;"
        }
        require(notificationIndex >= 0) {
            "NEW_INSTANCE TL_messages_sendScreenshotNotification не найден"
        }

        // Общий хвост — следующая NEW_INSTANCE TL_messageService после ветки уведомления.
        val tailIndex = (notificationIndex + 1 until instructions.size).firstOrNull { index ->
            val instruction = instructions[index]
            instruction.opcode == Opcode.NEW_INSTANCE &&
                ((instruction as ReferenceInstruction).reference as TypeReference).type ==
                    "Lorg/telegram/tgnet/TLRPC\$TL_messageService;"
        } ?: throw PatchException("Общий хвост (TL_messageService) не найден после ветки уведомления")
        val tailInstruction = instructions[tailIndex]

        method.addInstructionsWithLabels(
            notificationIndex,
            "goto :morphe_skip_screenshot_notification",
            ExternalLabel("morphe_skip_screenshot_notification", tailInstruction),
        )
    }
}
