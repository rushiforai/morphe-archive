// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import app.plus.patches.shared.GetPromoDataFingerprint
import app.plus.patches.shared.SponsoredMessageSendFingerprint
import app.plus.patches.shared.SponsoredMessagesResponseFingerprint
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction

/**
 * Remove ads.
 *
 * Две части:
 * 1. Отключает загрузку «промо»-данных: метод W(Z)V (getPromoData) в MessagesController
 *    (Luo8) переписывается в return-void — приложение не запрашивает
 *    спонсорские/промо-сообщения.
 * 2. Обработка ответа: в методе run(TLObject, TL_error) (dk8) — обработчике
 *    TL_messages_sponsoredMessages — проверка messages.isEmpty() заменяется на
 *    const/4 0x1. Список спонсорованных сообщений всегда считается пустым,
 *    рекламные посты игнорируются (ручная правка, проверена пользователем).
 *
 * Адаптировано из инструкции MT Manager: поиск .method public final W(Z)V,
 * замена тела метода на return-void.
 *
 * Автор: Айфона нет (4PDA).
 */
@Suppress("unused")
val telegramRemoveAdsPatch = bytecodePatch(
    name = "09 Remove ads",
    description = "Отключает загрузку и отправку спонсорских сообщений: getPromoData (to8.W) и отправка (to8.U3) переписываются в return-void, спонсорские сообщения не запрашиваются и не отправляются; ответ TL_messages_sponsoredMessages всегда игнорируется (проверка isEmpty → const 0x1).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        // getPromoData → return-void.
        GetPromoDataFingerprint.methodOrNull?.apply {
            addInstructions(0, "return-void")
        }

        // ─── Отправка спонсорского сообщения → return-void ────────────────
        // Lto8.U3(...) строит запрос TL_messages_sendSponsoredMessage.
        // Ручная правка мода удаляет тело метода — спонсорские сообщения
        // не отправляются. Защищён try/catch: часть 1 всё равно применяется.
        runCatching {
            SponsoredMessageSendFingerprint.methodOrNull?.apply {
                addInstructions(0, "return-void")
            }
        }

        // ─── Обработка ответа sponsored messages ─────────────────────────
        // В run(TLObject, TL_error) dk8: iget-object messages → invoke isEmpty
        // → move-result заменяется на const/4 0x1. Список всегда «пуст»,
        // рекламные посты игнорируются. Защищён try/catch: если指纹 не
        // совпал, часть 1 (getPromoData) всё равно применяется.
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
    }
}

private val IGET_RE = Regex("^iget-object\\s+[vp](\\d+),")

/** Регистр цели инструкции iget-object (первый регистр в smali-строке). */
private fun igetRegister(instruction: Instruction): Int? {
    if (instruction.opcode != Opcode.IGET_OBJECT) return null
    val m = IGET_RE.find(instruction.toString()) ?: return null
    return m.groupValues[1].toInt()
}
