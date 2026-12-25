// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

/** The literal a `const-string` loads, else null. */
internal val Instruction.string: String?
    get() = if (opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO) getReference<StringReference>()?.string else null

/**
 * Rewrites the method's string literals: [transform] returns the new value, or null to keep a literal. Returns how many
 * literals it took, those that stay the same included.
 */
internal fun MutableMethod.rewriteStrings(transform: (String) -> String?): Int {
    var count = 0
    instructions.toList().forEachIndexed { index, instruction ->
        val new = instruction.string?.let(transform) ?: return@forEachIndexed
        val register = (instruction as OneRegisterInstruction).registerA
        replaceInstruction(index, constString(register, new, jumbo = instruction.opcode == Opcode.CONST_STRING_JUMBO))
        count++
    }
    return count
}

/** [rewriteStrings] that must take [expected] literals, named [what] in the error. */
internal fun MutableMethod.rewriteStrings(
    expected: Int,
    what: String,
    transform: (String) -> String?,
) {
    val count = instructions.count { it.string?.let(transform) != null }
    if (count != expected) throw PatchException("Expected $expected $what in $definingClass->$name, found $count")
    rewriteStrings(transform)
}

// Named as Reseam's alwaysReturn. That replaces the body; here the original stays behind the early return.

/** Makes a void method return at once. */
internal fun MutableMethod.alwaysReturn() {
    if (returnType != "V") throw PatchException("$name returns $returnType, not void")
    returnEarly()
}

/** Makes a `Z` method return [value]. */
internal fun MutableMethod.alwaysReturn(value: Boolean) {
    checkReturns("Z")
    returnEarly(value)
}

/**
 * Makes a `String` method return [value]. Unlike Morphe's `returnEarly`, which writes the value into smali source, this
 * builds the instruction, so any value is safe.
 */
internal fun MutableMethod.alwaysReturn(value: String) {
    checkReturns("Ljava/lang/String;")
    addInstructions(0, listOf<BuilderInstruction>(constString(0, value, jumbo = false), BuilderInstruction11x(Opcode.RETURN_OBJECT, 0)))
}

/** Checks that the method returns a [type] and has a register to return it from. */
private fun MutableMethod.checkReturns(type: String) {
    if (returnType != type) throw PatchException("$name returns $returnType, not $type")
    if ((implementation?.registerCount ?: 0) < 1) throw PatchException("$name has no register for its result")
}

private fun constString(
    register: Int,
    value: String,
    jumbo: Boolean,
): BuilderInstruction = if (jumbo) {
    BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, register, ImmutableStringReference(value))
} else {
    BuilderInstruction21c(Opcode.CONST_STRING, register, ImmutableStringReference(value))
}
