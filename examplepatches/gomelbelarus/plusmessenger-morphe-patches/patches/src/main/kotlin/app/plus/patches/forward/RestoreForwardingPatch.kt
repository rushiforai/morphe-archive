// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.forward

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import app.plus.patches.shared.forEachMethodWithInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/**
 * Возврат пересылки и снятие ограничений.
 *
 * Переносит ключевую ручную правку из смолии мода: после КАЖДОго `iget-boolean`
 * для шести полей-ограничений вставляется `const/4 vX, 0x0` — значение поля
 * всегда считается ложным. Это восстанавливает пересылку сообщений
 * (noforwards), снимает ограничения чатов/пользователей (restricted),
 * убирает требование Премиум для переписки (contact_require_premium),
 * отключает спонсорские сообщения (sponsored_enabled, restricted_sponsored)
 * и требование Премиум (premium_required).
 *
 * Проверено: в моде после каждого `iget-boolean ...->FIELD:Z` стоит
 * `const/4 vX, 0x0` с тем же регистром-приёмником (100% для всех 6 полей,
 * но forwards 100, restricted 45, contact_require_premium 33,
 * sponsored_enabled 18, premium_required 5, restricted_sponsored 9).
 * В stock-смали счетчики `iget-boolean` для этих полей совпадают — правка
 * применяется к тем же местам.
 *
 * Дополнительно: `ag8.q4()Z` (проверка секретных сообщений при пересылке)
 * переписывается в `return 0` — секретные сообщения не блокируют пересылку.
 *
 * Автор: Айфона нет (4PDA).
 */
@Suppress("unused")
val restoreForwardingPatch = bytecodePatch(
    name = "11 Restore forwarding",
    description = "Восстанавливает пересылку сообщений и снимает ограничения: " +
            "поля noforwards, restricted, contact_require_premium, sponsored_enabled, " +
            "premium_required, restricted_sponsored всегда считаются ложными " +
            "(const/4 0x0 после каждого iget-boolean); секретные сообщения " +
            "не блокируют пересылку (ag8.q4 → 0).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        // ─── Часть 1: forced-false для 6 полей-ограничений ─────────────────
        val fields = setOf(
            "noforwards",
            "restricted",
            "contact_require_premium",
            "sponsored_enabled",
            "premium_required",
            "restricted_sponsored",
        )

        val igetRegRe = Regex("""^iget-boolean\s+([vp]\d+),""")

        val patched = forEachMethodWithInstruction(
            predicate = { instruction ->
                instruction.opcode == Opcode.IGET_BOOLEAN &&
                    (instruction as? ReferenceInstruction)?.reference is FieldReference &&
                    fields.contains(
                        ((instruction as ReferenceInstruction).reference as FieldReference).name
                    )
            },
        ) { method ->
            val instructions = method.implementation!!.instructions
            // Индексы iget-boolean для целевых полей, в обратном порядке
            // (вставка с конца не сдвигает индексы предыдущих вставок).
            val indices = instructions.withIndex()
                .filter { (_, instruction) ->
                    instruction.opcode == Opcode.IGET_BOOLEAN &&
                        (instruction as? ReferenceInstruction)?.reference is FieldReference &&
                        fields.contains(
                            ((instruction as ReferenceInstruction).reference as FieldReference).name
                        )
                }
                .map { it.index }
                .sortedDescending()

            indices.forEach { index ->
                val instruction = instructions[index]
                val reg = igetRegRe.find(instruction.toString())?.groupValues?.get(1)
                    ?: return@forEach
                // Вставляем const/4 vX, 0x0 сразу после iget-boolean — значение
                // поля всегда ложно. Регистр-приёмник iget перезаписывается.
                method.addInstruction(index + 1, "const/4 $reg, 0x0")
            }
        }

        // ─── Часть 2: ag8.q4()Z → return 0 ──────────────────────────────────
        // Проверка секретных сообщений при пересылке: всегда «не секретно»,
        // секретные сообщения не блокируют пересылку. Тело метода
        // переписывается в const/4 v0, 0x0; return v0 (старый код становится
        // недостижимым). Защищён try/catch: часть 1 всё равно применяется.
        runCatching {
            ForwardCheckFingerprint.methodOrNull?.apply {
                addInstructions(0, "const/4 v0, 0x0\nreturn v0")
            }
        }
    }
}

/**
 * Lag8; q4()Z — проверка, можно ли переслать сообщение (блокировка
 * секретных сообщений). Переписывается в return 0.
 */
internal object ForwardCheckFingerprint : Fingerprint(
    definingClass = "Lag8;",
    name = "q4",
    returnType = "Z",
    parameters = emptyList(),
)
