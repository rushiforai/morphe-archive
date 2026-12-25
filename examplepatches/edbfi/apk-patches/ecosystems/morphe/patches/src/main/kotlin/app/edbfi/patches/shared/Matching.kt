// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.shared

import app.morphe.patcher.InstructionFilter
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.numberOfParameterRegisters
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** The one element, else a [PatchException] with how many of [what] there are. */
internal fun <T> Collection<T>.one(what: String): T = singleOrNull() ?: throw PatchException("Expected one $what, found $size")

/**
 * Where the method holds these instructions, one right after the other: the index of the first, for each time it does.
 * Only what the filters say of an instruction counts, not their location.
 */
internal fun Method.each(vararg filters: InstructionFilter): List<Int> {
    val code = implementation?.instructions?.toList().orEmpty()
    return (0..code.size - filters.size).filter { start -> filters.indices.all { filters[it].matches(this, code[start + it]) } }
}

/** Where the method holds these instructions, which it must exactly once, else a [PatchException] naming [what]. */
internal fun Method.only(
    what: String,
    vararg filters: InstructionFilter,
): Int = each(*filters).one("$what in $definingClass->$name")

/** The registers the instruction at [index] names, in smali's order. */
internal fun Method.registers(index: Int): List<Int> = implementation!!.instructions.elementAt(index).registersUsed

/** Registers before p0. The patcher counts the receiver and both halves of long and double parameters. */
internal fun Method.localRegisters(): Int {
    val registers = implementation?.registerCount ?: throw PatchException("$definingClass->$name has no implementation")
    return registers - numberOfParameterRegisters
}

/** The method's parameter types as smali writes them: `Landroid/content/Context;I`. */
internal val MethodReference.parameterList: String
    get() = parameterTypes.joinToString("")

/** The method's parameter types and return type as smali writes them: `(Landroid/content/Context;I)Z`. */
internal val MethodReference.prototype: String
    get() = "($parameterList)$returnType"

/** The method as smali names it in a call. */
internal fun MethodReference.smali() = "$definingClass->$name$prototype"

/** The field as smali names it in a read or write. */
internal fun FieldReference.smali() = "$definingClass->$name:$type"
