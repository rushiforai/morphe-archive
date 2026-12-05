// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.shared

import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction

private val defaultClassFilter: (ClassDef) -> Boolean = { !it.type.startsWith(Constants.HELPERS_PACKAGE) }

/**
 * Проходит по всем классам приложения и вызывает [action] для каждого метода,
 * список инструкций которого подходит под [methodPredicate].
 * Изменяемыми (mutable) делаются только классы с совпадениями.
 *
 * @return Количество изменённых методов.
 */
internal fun forEachMethodMatching(
    classFilter: (ClassDef) -> Boolean = defaultClassFilter,
    methodPredicate: (List<Instruction>) -> Boolean,
    action: (MutableMethod) -> Unit,
): Int {
    val classTypes = LinkedHashSet<String>()

    classDefForEach { classDef ->
        if (!classFilter(classDef)) return@classDefForEach
        val hasMatch = classDef.methods.any { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@any false
            methodPredicate(instructions)
        }
        if (hasMatch) classTypes += classDef.type
    }

    var count = 0
    classTypes.forEach { type ->
        mutableClassDefBy(type).methods.forEach { method ->
            val instructions = method.implementation?.instructions ?: return@forEach
            if (methodPredicate(instructions)) {
                action(method)
                count++
            }
        }
    }
    return count
}

/** То же, но для методов, где есть хотя бы одна инструкция, подходящая под [predicate]. */
internal fun forEachMethodWithInstruction(
    classFilter: (ClassDef) -> Boolean = defaultClassFilter,
    predicate: (Instruction) -> Boolean,
    action: (MutableMethod) -> Unit,
): Int = forEachMethodMatching(classFilter, { instructions -> instructions.any(predicate) }, action)

/** Индексы подходящих инструкций в обратном порядке (удобно для вставок). */
internal fun MutableMethod.matchingIndicesDescending(predicate: (Instruction) -> Boolean): List<Int> =
    implementation!!.instructions.withIndex()
        .filter { (_, instruction) -> predicate(instruction) }
        .map { it.index }
        .sortedDescending()
