// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.signature

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import app.plus.patches.shared.forEachMethodMatching
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

/** invoke-virtual {vX, vY} — первый регистр в скобках (приёмник). */
private val receiverRegRe = Regex("""^invoke-virtual\s+\{([vp]\d+),""")

/** Ключевой хэш подписи клона/репака, с которым сравнивается подпись приложения. */
private const val CLONE_SIGNATURE_HASH = "7907B891941A"

/** Маркер строки «клон» в диагностическом выводе (IsClone: True). */
private const val CLONE_MARKER = "IsClone"

/**
 * const-string со строкой-хэшем подписи (12+ hex символов). Хэш клона
 * обновляется Telegram между сборками, поэтому ищем не жёстко по значению,
 * а по структуре строки.
 */
private val HEX_HASH_RE = Regex("""[0-9A-Fa-f]{12,}""")

/** Значение константной строки (const-string), или null. */
private fun Instruction.constStringValue(): String? {
    if (opcode != Opcode.CONST_STRING) return null
    val m = Regex("""^const-string\s+[vp]\d+,\s*"(.*)"""").find(toString()) ?: return null
    return m.groupValues[1]
}

/** const-string со строкой-хэшем подписи (старый «7907B891941A» или обновлённый). */
private fun Instruction.isHexHashConstString(): Boolean =
    constStringValue()?.matches(HEX_HASH_RE) == true

/**
 * Signature Killer Hook.
 *
 * Удаляет проверку подписи приложения (как классический «Signature Killer» из MT Manager):
 * переписывает строку-подпись (приёмник String.contains) в пустую строку до вызова
 * contains, поэтому contains всегда ложна и «IsClone: True» никогда не добавляется —
 * приложение никогда не определяет себя как клон/репак.
 *
 * Робустная логика поиска (не по жёсткому хэшу — хэш клона обновляется Telegram):
 * 1. Методы, содержащие маркер «IsClone» (строку вывода «\\nIsClone: True») —
 *    это методы, собирающие диагностику клона (в 13.4.6.2: Ln5a.q(String)String).
 *    В таких методах нейтрализуются ВСЕ пары const-string → String.contains.
 * 2. Во всех методах — пары const-string со строкой-хэшем (12+ hex символов,
 *    старый «7907B891941A» или обновлённый) → String.contains (в 13.4.6.2:
 *    Ln5a.j()String). Нейтрализуется приёмник contains.
 * Если проверка клона вообще отсутствует в smali (переехала в native), патч
 * логирует предупреждение и не падает — не блокирует остальные патчи.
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
            "Робустно к обновлению хэша клона. Автор: Айфона нет (4PDA).",
    default = true
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        var patched = 0

        forEachMethodMatching(
            methodPredicate = { instructions ->
                instructions.any { instruction ->
                    instruction.opcode == Opcode.CONST_STRING &&
                        instruction.toString().contains(CLONE_MARKER)
                } || instructions.any { instruction ->
                    instruction.isHexHashConstString()
                }
            },
        ) { method ->
            val instructions = method.implementation!!.instructions.toList()
            val hasCloneMarker = instructions.any {
                it.opcode == Opcode.CONST_STRING && it.toString().contains(CLONE_MARKER)
            }
            // В методах с маркером IsClone — все пары const-string → contains;
            // в остальных — только пары со строкой-хэшем.
            patched += method.neutralizeContainsPairs(onlyHexHashPairs = !hasCloneMarker)
        }

        if (patched == 0) {
            Logger.getLogger("SignatureKiller").warning(
                "Проверка подписи клона не найдена в smali (хэш «$CLONE_SIGNATURE_HASH») — " +
                    "Signature Killer не применён"
            )
        }
    }
}

/** invoke-virtual String.contains. */
private fun Instruction.isStringContains(): Boolean {
    if (opcode != Opcode.INVOKE_VIRTUAL) return false
    val ref = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return ref.definingClass == "Ljava/lang/String;" && ref.name == "contains"
}

/**
 * Нейтрализует пары «const-string → String.contains»: перед каждым contains,
 * следующим сразу за const-string (со строкой-хэшем, если onlyHexHashPairs),
 * вставляет const-string с пустой строкой в регистр-приёмник contains.
 * contains всегда ложна — проверка клона никогда не срабатывает.
 *
 * @return Количество изменённых contains-вызовов.
 */
private fun app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.neutralizeContainsPairs(
    onlyHexHashPairs: Boolean,
): Int {
    val instructions = implementation!!.instructions.toList()

    val containsIndices = instructions.indices.filter { index ->
        val instr = instructions[index]
        if (!instr.isStringContains() || index == 0) return@filter false
        val prev = instructions[index - 1]
        if (prev.opcode != Opcode.CONST_STRING) return@filter false
        if (onlyHexHashPairs && !prev.isHexHashConstString()) return@filter false
        true
    }.sortedDescending()

    var count = 0
    containsIndices.forEach { index ->
        val receiver = receiverRegRe.find(instructions[index].toString())?.groupValues?.get(1)
            ?: return@forEach
        addInstruction(index, "const-string $receiver, \"\"")
        count++
    }
    return count
}
