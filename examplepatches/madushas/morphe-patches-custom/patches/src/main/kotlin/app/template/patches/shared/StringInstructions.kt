package app.template.patches.shared

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

/**
 * Shared `const-string` / `const-string/jumbo` helpers.
 *
 * DEX has two encodings for a string constant: `const-string` (Instruction21c,
 * 16-bit string index) and `const-string/jumbo` (Instruction31c, 32-bit index).
 * The assembler emits `const-string/jumbo` once a string pool passes 0xFFFF
 * entries, so scanning only Instruction21c or rebuilding every rewrite as
 * CONST_STRING silently drops or mis-encodes strings in large APKs.
 */
internal fun Opcode.isStringConstant(): Boolean =
    this == Opcode.CONST_STRING || this == Opcode.CONST_STRING_JUMBO

/** String literal carried by a `const-string`/`const-string/jumbo`, else null. */
internal fun Instruction.stringConstantOrNull(): String? {
    if (!opcode.isStringConstant()) return null
    return ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
}

/**
 * Build a replacement constant instruction that preserves the original encoding.
 * A jumbo instruction stays jumbo; a normal instruction stays normal.
 */
internal fun Instruction.stringConstantReplacement(value: String): BuilderInstruction {
    val register = (this as? OneRegisterInstruction)?.registerA
        ?: throw IllegalArgumentException("Expected a one-register constant instruction, got $opcode")
    val reference = ImmutableStringReference(value)
    return when (opcode) {
        Opcode.CONST_STRING_JUMBO ->
            BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, register, reference)
        Opcode.CONST_STRING ->
            BuilderInstruction21c(Opcode.CONST_STRING, register, reference)
        else -> throw IllegalArgumentException(
            "Expected const-string or const-string/jumbo, got $opcode",
        )
    }
}
