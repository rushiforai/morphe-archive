// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.content

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import app.plus.patches.shared.IsChatNoForwardsFingerprint
import app.plus.patches.shared.IsUserNoForwardsFingerprint
import app.plus.patches.shared.MessageObjectNoForwardsV5Fingerprint
import app.plus.patches.shared.MessageObjectNoForwardsWFingerprint
import app.plus.patches.shared.MessageNoForwardsReaderFingerprint
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/**
 * Bypass content restrictions.
 *
 * Убирает ограничения запрета пересылки (no-forwards): все предикаты, определяющие
 * запрет пересылки сообщений, принудительно возвращают false, а прямые чтения
 * поля Message.noforwards заменяются на const/4 0x0.
 * Автор: Айфона нет (4PDA).
 */
@Suppress("unused")
val telegramBypassContentRestrictionsPatch = bytecodePatch(
    name = "07 Bypass content restrictions",
    description = "Убирает ограничения запрета пересылки (no-forwards): предикаты isChatNoForwards, " +
            "isUserNoForwards, MessageObject.v5/w и прямые чтения Message.noforwards фиксируются в false.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        // Предикаты no-forwards → false.
        IsChatNoForwardsFingerprint.methodOrNull?.apply {
            addInstructions(0, """
                const/4 v0, 0x0
                return v0
            """)
        }
        IsUserNoForwardsFingerprint.methodOrNull?.apply {
            addInstructions(0, """
                const/4 v0, 0x0
                return v0
            """)
        }
        MessageObjectNoForwardsV5Fingerprint.methodOrNull?.apply {
            addInstructions(0, """
                const/4 v0, 0x0
                return v0
            """)
        }
        MessageObjectNoForwardsWFingerprint.methodOrNull?.apply {
            addInstructions(0, """
                const/4 v0, 0x0
                return v0
            """)
        }
        // Прямые чтения Message.noforwards → false.
        MessageNoForwardsReaderFingerprint.methodOrNull?.apply {
            val instructions = implementation!!.instructions.toList()
            // Итерируем в обратном порядке: вставка addInstructions сдвигает индексы,
            // поэтому при прямом обходе последующие индексы становятся неверными.
            instructions.indices.sortedDescending().forEach { index ->
                if (instructions[index].opcode != Opcode.IGET_BOOLEAN) return@forEach
                val ref = (instructions[index] as ReferenceInstruction).reference as FieldReference
                if (ref.definingClass != "Lorg/telegram/tgnet/TLRPC\$Message;" ||
                    ref.name != "noforwards"
                ) {
                    return@forEach
                }
                val register = (instructions[index] as OneRegisterInstruction).registerA
                addInstructions(index, "const/4 v$register, 0x0")
            }
        }
    }
}
