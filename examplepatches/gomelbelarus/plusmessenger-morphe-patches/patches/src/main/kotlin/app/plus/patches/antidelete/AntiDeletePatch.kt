// Anti-delete — автор: EgorKon (4PDA)
// Сборка патчей Plus Messenger для Morphe: Айфона нет (4PDA)

package app.plus.patches.antidelete

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.plus.patches.shared.Constants.ANTI_DELETE_HELPER
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import app.plus.patches.shared.forEachMethodMatching
import app.plus.patches.shared.helpersPatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/*
 * Реализация инструкции AntiDelete_PlusMessenger.txt один в один:
 *
 * ШАГ 1 — класс org.telegram.messenger.AntiDeleteHelper (smali из инструкции без изменений,
 *         см. patches/src/main/smali/AntiDeleteHelper.smali) добавляется через helpersPatch.
 * ШАГ 2 — MessagesController.deleteMessages(...) ставит allowDelete = true.
 * ШАГ 3 — MessagesStorage.markMessagesAsDeleted(...) перехватывает удаление.
 * ШАГ 4 — красная пометка «удалено · » в ChatMessageCell.
 *
 * Поиск методов — те же условия, что и в регулярных выражениях инструкции.
 */

/**
 * ШАГ 2. Regex:
 * `.method public (final )?NAME(Ljava/util/ArrayList;Ljava/util/ArrayList;Lorg/telegram/tgnet/TLRPC$EncryptedChat;JZIZJLorg/telegram/tgnet/TLMethod;IZI)V`
 * (в этой сборке xp8.m0)
 */
internal object DeleteMessagesFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Ljava/util/ArrayList;",
        "Ljava/util/ArrayList;",
        "Lorg/telegram/tgnet/TLRPC\$EncryptedChat;",
        "J", "Z", "I", "Z", "J",
        "Lorg/telegram/tgnet/TLMethod;",
        "I", "Z", "I",
    ),
    custom = { method, _ -> method.isPublicNonStatic() }
)

/**
 * ШАГ 3. Regex:
 * `.method public (final )?NAME(JLjava/util/ArrayList;ZZII)Ljava/util/ArrayList;`
 * (в этой сборке T0)
 */
internal object MarkMessagesAsDeletedFingerprint : Fingerprint(
    returnType = "Ljava/util/ArrayList;",
    parameters = listOf("J", "Ljava/util/ArrayList;", "Z", "Z", "I", "I"),
    custom = { method, _ -> method.isPublicNonStatic() }
)

private fun com.android.tools.smali.dexlib2.iface.Method.isPublicNonStatic() =
    AccessFlags.PUBLIC.isSet(accessFlags) && !AccessFlags.STATIC.isSet(accessFlags)

private fun Instruction.fieldRef(opcode: Opcode): FieldReference? =
    if (this.opcode == opcode) (this as ReferenceInstruction).reference as? FieldReference else null

/**
 * ШАГ 4. Regex:
 * `sget-object vA, L...;->...:Landroid/text/TextPaint;`
 * `iget-object vB, vC, L...;->...:Ljava/lang/CharSequence;`
 * `if-nez vB,`
 */
// Находит sget-object TextPaint, затем (возможно через промежуточные инструкции,
// например iput-object TextPaint) iget-object CharSequence, за которым следует
// if-nez по тому же регистру. Возвращает индекс iget (место вставки красной пометки).
private fun List<Instruction>.step4IgetIndexAt(index: Int): Int? {
    val sget = getOrNull(index)?.fieldRef(Opcode.SGET_OBJECT) ?: return null
    if (sget.type != "Landroid/text/TextPaint;") return null
    // Ищем iget-object CharSequence после sget (с пропуском промежуточных инструкций).
    for (j in index + 1 until size) {
        val instr = get(j)
        val iget = instr.fieldRef(Opcode.IGET_OBJECT) ?: continue
        if (iget.type != "Ljava/lang/CharSequence;") continue
        val igetInstruction = instr as TwoRegisterInstruction
        val ifNez = getOrNull(j + 1) ?: return null
        if (ifNez.opcode != Opcode.IF_NEZ) return null
        if ((ifNez as OneRegisterInstruction).registerA != igetInstruction.registerA) return null
        return j
    }
    return null
}

private fun List<Instruction>.hasStep4Match() = indices.any { step4IgetIndexAt(it) != null }

@Suppress("unused")
val antiDeletePatch = patch(
    name = "02 Anti-delete",
    description = "Вечное анти-удаление (по AntiDelete_PlusMessenger.txt): удалённые собеседником " +
            "сообщения остаются в чате с красной пометкой «удалено · » на сером фоне. " +
            "Лимит 3000 ID. " +
            "Собственное удаление работает как обычно. Автор: EgorKon (4PDA).",
    default = true
) {
    compatibleWith(COMPATIBILITY_PLUS)

    // ШАГ 1: класс AntiDeleteHelper.
    dependsOn(helpersPatch)

    execute {
        // ШАГ 2. Разрешаем собственное удаление через флаг.
        DeleteMessagesFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                sput-boolean v0, $ANTI_DELETE_HELPER->allowDelete:Z
            """
        )

        // ШАГ 3. Перехватываем удаление в БД с мгновенным сбросом.
        MarkMessagesAsDeletedFingerprint.method.addInstructions(
            0,
            """
                sget-boolean v0, $ANTI_DELETE_HELPER->allowDelete:Z
                if-nez v0, :allow_del_k7
                invoke-static {p1, p2, p3}, $ANTI_DELETE_HELPER->addDeleted(JLjava/util/ArrayList;)V
                const/4 v0, 0x0
                return-object v0
                :allow_del_k7
                const/4 v0, 0x0
                sput-boolean v0, $ANTI_DELETE_HELPER->allowDelete:Z
            """
        )

        // ШАГ 4. Красная пометка «удалено · » до расчёта ширины.
        val count = forEachMethodMatching(
            methodPredicate = { instructions -> instructions.hasStep4Match() }
        ) { method ->
            val instructions = method.implementation!!.instructions
            // Пары (sgetIndex, igetIndex); сортируем по igetIndex убывающе, чтобы
            // вставки не сдвигали индексы последующих совпадений.
            val matches = instructions.indices
                .mapNotNull { sgetIndex -> instructions.step4IgetIndexAt(sgetIndex)?.let { igetIndex -> sgetIndex to igetIndex } }
                .sortedByDescending { it.second }
            // Используем временные регистры (t0, t1): TemporaryRegisters распределит
            // их по свободным регистрам метода и перепишет invoke-static в range-формат
            // при необходимости — это избегаем отказа InlineSmaliCompiler (пустая
            // коллекция) на методах с высокими регистрами object.
            var inserted = 0
            matches.forEach { (_, igetIndex) ->
                try {
                    val iget = instructions[igetIndex] as TwoRegisterInstruction
                    val objectRegister = iget.registerB                                                    // $4
                    val field = (instructions[igetIndex] as ReferenceInstruction).reference as FieldReference // $5
                    val fieldSmali = "${field.definingClass}->${field.name}:${field.type}"

                    method.addInstructionsAtControlFlowLabel(
                        igetIndex,
                        """
                            iget-object t0, v$objectRegister, $fieldSmali
                            move-object t1, v$objectRegister
                            invoke-static {t0, t1}, $ANTI_DELETE_HELPER->colorDeletedFromCell(Ljava/lang/CharSequence;Ljava/lang/Object;)Ljava/lang/CharSequence;
                            move-result-object t0
                            iput-object t0, t1, $fieldSmali
                        """
                    )
                    inserted++
                } catch (e: Exception) {
                    // Один метод не собрал smali — пропускаем его, чтобы не срывала
                    // весь патч. Пометка применится к оставшимся совпадениям.
                }
            }
            if (inserted == 0) {
                throw PatchException(
                    "ШАГ 4: не удалось вставить пометку «удалено · » в метод " +
                            "${method.definingClass}->${method.name}"
                )
            }
        }

        if (count == 0) {
            throw PatchException("ШАГ 4: не найдено место для пометки «удалено · »")
        }
    }
}
