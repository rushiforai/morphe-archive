// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** Индексы инструкций const-string / const-string/jumbo со строкой [value]. */
internal fun MutableMethod.indicesOfString(value: String): List<Int> =
    implementation!!.instructions.withIndex().filter { (_, instruction) ->
        (instruction.opcode == Opcode.CONST_STRING || instruction.opcode == Opcode.CONST_STRING_JUMBO) &&
            ((instruction as ReferenceInstruction).reference as StringReference).string == value
    }.map { it.index }

/**
 * Заменяет в методе каждую строку [old] на [new] (тот же регистр).
 *
 * @throws PatchException если строка [old] в методе не найдена.
 */
internal fun MutableMethod.replaceStringConstant(old: String, new: String) {
    val indices = indicesOfString(old)
    if (indices.isEmpty()) throw PatchException("Строка \"$old\" не найдена в $definingClass->$name")
    val escaped = new.replace("\\", "\\\\").replace("\"", "\\\"")
    indices.forEach { index ->
        val register = (implementation!!.instructions[index] as OneRegisterInstruction).registerA
        replaceInstruction(index, "const-string v$register, \"$escaped\"")
    }
}
