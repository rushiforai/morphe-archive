// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.signature

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import app.plus.patches.shared.forEachMethodMatching
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** invoke-virtual {vX, vY} — первый регистр в скобках (приёмник). */
private val receiverRegRe = Regex("""^invoke-virtual\s+\{([vp]\d+),""")

/** Ключевой хэш подписи клона/репака, с которым сравнивается подпись приложения. */
private const val CLONE_SIGNATURE_HASH = "7907B891941A"

/**
 * Signature Killer Hook.
 *
 * Удаляет проверку подписи приложения (как классический «Signature Killer» из MT Manager):
 * переписывает строку-подпись (приёмник String.contains) в пустую строку до вызова
 * contains, поэтому contains всегда ложна и «IsClone: True» никогда не добавляется —
 * приложение никогда не определяет себя как клон/репак.
 *
 * В сборке 13.4.6.0 проверка клона переехала из Lb5a.q() в несколько методов
 * (Lc5a; q(String)String и Lua1; j()String — оба содержат const-string
 * «7907B891941A» и вызов String.contains). Поэтому патч сканирует ВСЕ классы,
 * находит каждый const-string «7907B891941A», за которым следует String.contains,
 * и переписывает приёмник contains в пустую строку. Это робусно к дрейфу
 * имён классов и нейтрализует проверку клона во всех локациях.
 *
 * Имя патча начинается на «0», чтобы он сортировался и выполнялся самым первым
 * (патчи выполняются в порядке sortedBy { name }).
 */
@Suppress("unused")
val signatureKillerPatch = bytecodePatch(
    name = "01 Signature Killer",
    description = "Удаляет проверку подписи приложения (Signature Killer): строка-подпись " +
            "в String.contains переписывается в пустую строку, проверка клона «7907B891941A» " +
            "всегда ложна, IsClone: True никогда не появляется. Выполняется самым первым. " +
            "Автор: Айфона нет (4PDA).",
    default = true
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        // Сканируем все методы, содержащие const-string «7907B891941A».
        val patched = forEachMethodMatching(
            methodPredicate = { instructions ->
                instructions.any { instruction ->
                    instruction.opcode == Opcode.CONST_STRING &&
                        instruction.toString().contains(CLONE_SIGNATURE_HASH)
                }
            },
        ) { method ->
            val instructions = method.implementation!!.instructions

            // Индексы const-string «hash» в обратном порядке (вставка с конца
            // не сдвигает индексы предыдущих вставок).
            val hashIndices = instructions.withIndex()
                .filter { (_, instruction) ->
                    instruction.opcode == Opcode.CONST_STRING &&
                        instruction.toString().contains(CLONE_SIGNATURE_HASH)
                }
                .map { it.index }
                .sortedDescending()

            hashIndices.forEach { hashIndex ->
                // contains-вызов должен идти сразу после const-string с хэшем.
                val containsInstruction = instructions[hashIndex + 1]
                    ?: throw PatchException("Хэш подписи в конце метода (${method.definingClass})")
                if (containsInstruction.opcode != Opcode.INVOKE_VIRTUAL) {
                    throw PatchException("String.contains не найден после хэша подписи в ${method.definingClass}")
                }
                val reference = (containsInstruction as ReferenceInstruction).reference as MethodReference
                if (reference.definingClass != "Ljava/lang/String;" || reference.name != "contains") {
                    throw PatchException("После хэша подписи — не String.contains в ${method.definingClass}")
                }
                // Регистр-приёмника contains (строка-подпись): для invoke-virtual
                // {vX, vY} — первый регистр в скобках (vX или pX). Парсим из
                // строки, чтобы не зависеть от семантики registerC в конкретной
                // версии dexlib2. Регистр используем как есть (vN или pN).
                val receiver = receiverRegRe.find(containsInstruction.toString())?.groupValues?.get(1)
                    ?: throw PatchException("Не удалось определить регистр-приёмник contains в ${method.definingClass}")
                method.addInstruction(hashIndex + 1, "const-string $receiver, \"\"")
            }
        }

        if (patched == 0) {
            throw PatchException("Хэш подписи клона «$CLONE_SIGNATURE_HASH» не найден ни в одном методе")
        }
    }
}
