// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.content

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.PatchException
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import app.plus.patches.shared.forEachMethodMatching
import app.plus.patches.shared.matchingIndicesDescending
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/**
 * No-forwards off.
 *
 * Подавление флага noforwards: после каждого чтения noforwards вставляется
 * const/4 0x0 — флаг «не пересылать» всегда читается как false.
 *
 * Затрагивается только 4 поля (в новой версии мода все их noforwards-read
 * переписываются в const/4 0x0):
 * - TLRPC Message->noforwards
 * - TL_stories StoryItem->noforwards
 * - TL_messages_sendMedia->noforwards
 * - TL_messages_sendMessage->noforwards
 *
 * Поле Lhmd->noforwards и другие не трогаем — в моде они оставлены без изменений.
 *
 * Автор: Айфона нет (4PDA).
 */
@Suppress("unused")
val noForwardsOffPatch = bytecodePatch(
    name = "12 No-forwards off",
    description = "Подавляет флаг noforwards: после каждого чтения полей TLRPC Message, " +
            "TL_stories StoryItem, TL_messages_sendMedia и TL_messages_sendMessage " +
            "вставляется const/4 0x0 — сообщения всегда считаются пересылаемыми.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        // Ровно 4 поля, которые переписывает мод.
        val dollar = '$'
        val targetFields = setOf(
            "Lorg/telegram/tgnet/TLRPC" + dollar + "Message",
            "Lorg/telegram/tgnet/tl/TL_stories" + dollar + "StoryItem",
            "Lorg/telegram/tgnet/TLRPC" + dollar + "TL_messages_sendMedia",
            "Lorg/telegram/tgnet/TLRPC" + dollar + "TL_messages_sendMessage",
        )

        val count = forEachMethodMatching(
            methodPredicate = { instructions ->
                instructions.any { instruction ->
                    instruction.opcode == Opcode.IGET_BOOLEAN &&
                        (instruction as? ReferenceInstruction)?.reference is FieldReference &&
                        (instruction.reference as FieldReference).let {
                            it.name == "noforwards" &&
                                it.type == "Z" &&
                                it.definingClass in targetFields
                        }
                }
            },
        ) { method ->
            val instructions = method.implementation?.instructions ?: return@forEachMethodMatching

            // Индексы noforwards-read в обратном порядке — вставки не сдвинут
            // индексы последующих совпадений.
            val indices = method.matchingIndicesDescending { instruction ->
                instruction.opcode == Opcode.IGET_BOOLEAN &&
                    (instruction as? ReferenceInstruction)?.reference is FieldReference &&
                    (instruction.reference as FieldReference).let {
                        it.name == "noforwards" &&
                            it.type == "Z" &&
                            it.definingClass in targetFields
                    }
            }

            if (indices.isEmpty()) return@forEachMethodMatching

            var inserted = 0
            indices.forEach { index ->
                val iget = instructions.elementAt(index) as OneRegisterInstruction
                val reg = iget.registerA
                try {
                    method.addInstructions(index + 1, "const/4 $reg, 0x0")
                    inserted++
                } catch (e: Exception) {
                    // Один метод не собрал smali — пропускаем, чтобы не срывала весь патч.
                }
            }
            if (inserted == 0) {
                throw PatchException(
                    "No-forwards off: не удалось вставить const/4 0x0 в метод " +
                            "${method.definingClass}->${method.name}"
                )
            }
        }

        if (count == 0) {
            throw PatchException("No-forwards off: не найдено ни одного noforwards-read на разрешённых полях")
        }
    }
}
