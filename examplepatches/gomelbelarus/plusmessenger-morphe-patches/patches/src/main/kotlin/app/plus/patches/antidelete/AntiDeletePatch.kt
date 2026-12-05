// Anti-delete — автор: ЕгорКрон EgorKron (4PDA)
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
 * `.method public (final )?NAME(Ljava/util/ArrayList;Ljava/util/ArrayList;Lorg/telegram/tgnet/TLRPC$EncryptedChat;JZIZJLorg/telegram/tgnet/TLObject;IZI)V`
 * (в этой сборке co8.l0)
 */
internal object DeleteMessagesFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Ljava/util/ArrayList;",
        "Ljava/util/ArrayList;",
        "Lorg/telegram/tgnet/TLRPC\$EncryptedChat;",
        "J", "Z", "I", "Z", "J",
        "Lorg/telegram/tgnet/TLObject;",
        "I", "Z", "I",
    ),
    custom = { method, _ -> method.isPublicNonStatic() }
)

/**
 * ШАГ 3. Regex:
 * `.method public (final )?NAME(JLjava/util/ArrayList;ZZII)Ljava/util/ArrayList;`
 * (в этой сборке qq8.R0)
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
private fun List<Instruction>.step4MatchAt(index: Int): Boolean {
    val sget = getOrNull(index)?.fieldRef(Opcode.SGET_OBJECT) ?: return false
    if (sget.type != "Landroid/text/TextPaint;") return false
    val igetInstruction = getOrNull(index + 1) ?: return false
    val iget = igetInstruction.fieldRef(Opcode.IGET_OBJECT) ?: return false
    if (iget.type != "Ljava/lang/CharSequence;") return false
    val ifNez = getOrNull(index + 2) ?: return false
    if (ifNez.opcode != Opcode.IF_NEZ) return false
    return (ifNez as OneRegisterInstruction).registerA == (igetInstruction as TwoRegisterInstruction).registerA
}

private fun List<Instruction>.hasStep4Match() = indices.any { step4MatchAt(it) }

@Suppress("unused")
val antiDeletePatch = patch(
    name = "Anti-delete",
    description = "Вечное анти-удаление (по AntiDelete_PlusMessenger.txt): удалённые собеседником " +
            "сообщения остаются в чате с красной пометкой «удалено · ». Лимит 3000 ID. " +
            "Собственное удаление работает как обычно. Автор: ЕгорКрон EgorKron (4PDA).",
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
            instructions.indices.filter { instructions.step4MatchAt(it) }.sortedDescending().forEach { index ->
                val sgetRegister = (instructions[index] as OneRegisterInstruction).registerA          // $2
                val iget = instructions[index + 1] as TwoRegisterInstruction
                val objectRegister = iget.registerB                                                    // $4
                val field = (instructions[index + 1] as ReferenceInstruction).reference as FieldReference // $5
                val fieldSmali = "${field.definingClass}->${field.name}:${field.type}"

                method.addInstructionsAtControlFlowLabel(
                    index,
                    """
                        iget-object v$sgetRegister, v$objectRegister, $fieldSmali
                        invoke-static {v$sgetRegister, v$objectRegister}, $ANTI_DELETE_HELPER->colorDeletedFromCell(Ljava/lang/CharSequence;Ljava/lang/Object;)Ljava/lang/CharSequence;
                        move-result-object v$sgetRegister
                        iput-object v$sgetRegister, v$objectRegister, $fieldSmali
                    """
                )
            }
        }

        if (count == 0) {
            throw PatchException("ШАГ 4: не найдено место для пометки «удалено · »")
        }
    }
}
