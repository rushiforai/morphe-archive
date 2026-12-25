// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import app.plus.patches.shared.GetFeedSponsoredMessagesFingerprint
import app.plus.patches.shared.GetPromoDataFingerprint
import app.plus.patches.shared.SponsoredMessagesResponseFingerprint
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Remove ads.
 *
 * Три части:
 * 1. Отключает загрузку «промо»-данных: метод X(Z)V (getPromoData) в
 *    MessagesController (xo8) переписывается в return-void — приложение не
 *    запрашивает спонсорские/промо-сообщения.
 * 2. Обработка ответа: в методе run(TLObject, TL_error) (ik8) — обработчике
 *    TL_messages_sponsoredMessages — проверка messages.isEmpty() заменяется на
 *    const/4 0x1. Список спонсорованных сообщений всегда считается пустым,
 *    рекламные посты игнорируются.
 * 3. Реклама в ленте/каналах (снизу появляется): метод H1(I)V (w09) строит
 *    TL_feed_getSponsoredMessages и отправляет запрос через
 *    ConnectionsManager.sendRequestTyped. Нопится sendRequestTyped, идущий
 *    сразу за ним move-result и bindRequestToGuid — запрос на рекламу в ленте
 *    никогда не уходит. Обработчик ответа (cm8.a) не трогаем.
 *
 * Адаптировано из инструкции MT Manager: поиск .method public final X(Z)V,
 * замена тела метода на return-void.
 *
 * Якоря перепроверены непосредственно в stock-смали Plus Messenger 13.4.6.2
 * (v2.8.2): xo8.X(Z)V @24483, ik8.run isEmpty-проверка @1710,
 * w09.H1(I)V @3097.
 *
 * Автор: Айфона нет (4PDA).
 */
@Suppress("unused")
val telegramRemoveAdsPatch = bytecodePatch(
    name = "09 Remove ads",
    description = "Удаляет спонсорскую рекламу и рекламу в каналах: getPromoData (xo8.X) переписывается в return-void, ответ TL_messages_sponsoredMessages всегда игнорируется (проверка isEmpty → const 0x1), запрос TL_feed_getSponsoredMessages (w09.H1) не отправляется.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        // getPromoData → return-void.
        GetPromoDataFingerprint.methodOrNull?.apply {
            addInstructions(0, "return-void")
        }

        // ─── Обработка ответа sponsored messages ─────────────────────────
        // В run(TLObject, TL_error) gk8: iget-object messages → invoke isEmpty
        // → move-result заменяется на const/4 0x1. Список всегда «пуст»,
        // рекламные посты игнорируются. Защищён try/catch: если фингерпринт
        // не совпал, часть 1 (getPromoData) всё равно применяется.
        runCatching {
            val responseMethod = SponsoredMessagesResponseFingerprint.methodOrNull
                ?: return@runCatching
            val instructions = responseMethod.implementation?.instructions?.toList()
                ?: return@runCatching

            // Индекс iget-object ... ->messages:Ljava/util/ArrayList;.
            val igetIndex = instructions.indexOfFirst { instruction ->
                instruction.opcode == Opcode.IGET_OBJECT &&
                    instruction.toString().contains(
                        "Lorg/telegram/tgnet/TLRPC\$messages_SponsoredMessages;->messages:Ljava/util/ArrayList;"
                    )
            }
            if (igetIndex < 0) return@runCatching
            if (igetIndex + 2 >= instructions.size) return@runCatching

            // Следующие две инструкции: invoke isEmpty + move-result.
            val invokeInstruction = instructions[igetIndex + 1]
            val moveInstruction = instructions[igetIndex + 2]
            if (invokeInstruction.opcode != Opcode.INVOKE_VIRTUAL ||
                moveInstruction.opcode != Opcode.MOVE_RESULT
            ) {
                return@runCatching
            }

            // Регистр цели iget-object (первый регистр в инструкции).
            val register = igetRegister(instructions[igetIndex]) ?: return@runCatching

            responseMethod.replaceInstruction(igetIndex, "const/4 v$register, 0x1")
            responseMethod.replaceInstruction(igetIndex + 1, "nop")
            responseMethod.replaceInstruction(igetIndex + 2, "nop")
        }

        // ─── Реклама в ленте/каналах (TL_feed_getSponsoredMessages) ───────
        // В H1(I)V s09: ConnectionsManager.sendRequestTyped → move-result →
        // bindRequestToGuid. Нопим все три — запрос рекламы в ленте не
        // уходит, ответный обработчик (cm8.a) не трогаем. Защищён try/catch.
        runCatching {
            val feedMethod = GetFeedSponsoredMessagesFingerprint.methodOrNull
                ?: return@runCatching
            val instructions = feedMethod.implementation?.instructions?.toList()
                ?: return@runCatching

            val connectionCalls = instructions.indices.filter { index ->
                val instr = instructions[index]
                if (instr.opcode != Opcode.INVOKE_VIRTUAL) return@filter false
                val ref = (instr as? ReferenceInstruction)?.reference as? MethodReference
                ref != null &&
                    ref.definingClass == "Lorg/telegram/tgnet/ConnectionsManager;" &&
                    (ref.name == "sendRequestTyped" || ref.name == "bindRequestToGuid")
            }
            if (connectionCalls.isEmpty()) return@runCatching

            connectionCalls.sortedDescending().forEach { index ->
                feedMethod.replaceInstruction(index, "nop")
            }

            // move-result сразу после sendRequestTyped — иначе остаётся
            // мусорный результат после nop'а.
            val sendIndex = instructions.indexOfFirst { instruction ->
                instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                    (instruction as? ReferenceInstruction)?.reference is MethodReference &&
                    (instruction.reference as MethodReference).let {
                        it.definingClass == "Lorg/telegram/tgnet/ConnectionsManager;" &&
                            it.name == "sendRequestTyped"
                    }
            }
            if (sendIndex >= 0 && sendIndex + 1 < instructions.size &&
                instructions[sendIndex + 1].opcode == Opcode.MOVE_RESULT
            ) {
                feedMethod.replaceInstruction(sendIndex + 1, "nop")
            }
        }
    }
}

private val IGET_RE = Regex("^iget-object\\s+[vp](\\d+),")

/** Регистр цели инструкции iget-object (первый регистр в smali-строке). */
private fun igetRegister(instruction: Instruction): Int? {
    if (instruction.opcode != Opcode.IGET_OBJECT) return null
    val m = IGET_RE.find(instruction.toString()) ?: return null
    return m.groupValues[1].toInt()
}
