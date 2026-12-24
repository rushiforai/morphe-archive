// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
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

/** A rewrite of [count] string literals. */
internal class StringRewrite(
    val count: Int,
    rewrite: Edit,
) : Edit by rewrite {
    /** This rewrite, once it changes [expected] literals, else a [PatchException] naming [what] it changes. */
    fun expect(
        expected: Int,
        what: String,
    ): StringRewrite = if (count == expected) this else throw PatchException("Expected $expected $what, found $count")
}

/**
 * Rewrites the method's string literals: [transform] returns the new value, or null to keep a literal. The edit holds
 * the literals' indices, so apply it before edits that insert instructions into the same method.
 */
internal fun MutableMethod.rewriteStrings(transform: (String) -> String?): StringRewrite {
    val indices = instructions.withIndex().filter { (_, instruction) -> instruction.rewritten(transform) != null }.map { it.index }
    return StringRewrite(indices.size) {
        for (index in indices) {
            val instruction = getInstruction<Instruction>(index)
            // Another edit to this method ran first, against the order above.
            val new = instruction.rewritten(transform) ?: throw PatchException("Instruction $index in $name no longer holds the literal to rewrite")
            val register = (instruction as OneRegisterInstruction).registerA
            replaceInstruction(index, constString(register, new, jumbo = instruction.opcode == Opcode.CONST_STRING_JUMBO))
        }
    }
}

private fun Instruction.rewritten(transform: (String) -> String?): String? {
    val old = string ?: return null
    return transform(old)?.takeIf { it != old }
}

/** Makes a void method return at once with Morphe's `returnEarly`. The original body stays behind the early return. */
internal fun MutableMethod.returnEarlyEdit(): Edit {
    if (returnType != "V") throw PatchException("$name returns $returnType, not void")
    return Edit { returnEarly() }
}

/** Makes a `Z` method return [value] with Morphe's `returnEarly`. The original body stays behind the early return. */
internal fun MutableMethod.returnEarlyEdit(value: Boolean): Edit {
    if (returnType != "Z") throw PatchException("$name returns $returnType, not a boolean")
    if ((implementation?.registerCount ?: 0) < 1) throw PatchException("$name has no register for a boolean")
    return Edit { returnEarly(value) }
}

/**
 * Makes a `String` method return [value]. The original body stays behind the early return. Unlike Morphe's
 * `returnEarly`, which writes the value into smali source, this builds the instruction, so any value is safe.
 */
internal fun MutableMethod.returnEarlyEdit(value: String): Edit {
    if (returnType != "Ljava/lang/String;") throw PatchException("$name returns $returnType, not a String")
    if ((implementation?.registerCount ?: 0) < 1) throw PatchException("$name has no register for a string")
    return Edit {
        addInstructions(0, listOf<BuilderInstruction>(constString(0, value, jumbo = false), BuilderInstruction11x(Opcode.RETURN_OBJECT, 0)))
    }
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
