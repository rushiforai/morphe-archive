/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Ported from Hushfeed (https://github.com/SysAdminDoc/hushfeed) at b05529fe9: util/BytecodeUtils.kt
 * and util/FreeRegisterProvider.kt, the helpers Automatic video advance needs.
 */
package app.czyeru.util

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode.MOVE_RESULT
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

internal val Instruction.touchesWideRegisters: Boolean
    get() = opcode.name.let { name ->
        name.contains("wide") || name.contains("long") || name.contains("double")
    }

/** The result types that fit in one register, named after the last "-to-" of a conversion. */
private val NARROW_RESULT_TYPES = setOf("int", "float", "byte", "char", "short")

/**
 * Whether the register this instruction writes is the low half of a pair.
 *
 * <p>[touchesWideRegisters] is deliberately over-wide, which is right where the cost is one
 * register wrongly called busy and wrong where the cost is refusing to patch. Two families
 * mention a wide value and answer in a single register: a conversion away from one, where the
 * destination type is whatever follows the last "-to-", and a comparison of two, which answers
 * with -1, 0 or 1. Reading long-to-int as a wide write made the literal walk give up on a
 * method where nothing had touched the literal at all.
 */
internal val Instruction.writesAWideRegister: Boolean
    get() {
        val name = opcode.name
        if (name.startsWith("cmp")) return false
        val convertsAt = name.lastIndexOf("-to-")
        if (convertsAt >= 0) return name.substring(convertsAt + 4) !in NARROW_RESULT_TYPES
        return touchesWideRegisters
    }

/**
 * The `move-result` belonging to the call the literal was loaded for. A `const-string` counts as a
 * literal here: a settings key is loaded and handed to its lookup the same way a number is.
 *
 * <p>Both overrides used to take the first `move-result` anywhere after the literal. A literal
 * is usually loaded a few instructions before the call it is an argument to, and any other call
 * that lands in that gap owns a `move-result` of its own, so the override could be written onto
 * a value that has nothing to do with the literal. The call the literal belongs to is the first
 * one that reads the register it was loaded into, and a `move-result` belongs to the invoke
 * directly above it.
 */
internal fun MutableMethod.indexOfLiteralCallResult(literalIndex: Int): Int {
    val literalRegister = getInstruction<OneRegisterInstruction>(literalIndex).registerA
    var invokeIndex = -1
    for (index in literalIndex + 1 until instructions.count()) {
        val instruction = getInstruction(index)
        if (instruction.opcode.name.startsWith("invoke-") &&
            literalRegister in instruction.registersUsed
        ) {
            invokeIndex = index
            break
        }
        // Anything that writes the register again ends the literal's life. An invoke past
        // that point reads whatever was written last, which is not what was loaded here. A wide
        // write names only its low half, so one into the register below covers this one too.
        // Wide here means the destination is a pair, not that the mnemonic says long: long-to-int
        // and cmp-long both read a pair and answer in one register.
        val written = instruction.writeRegister
        if (written == literalRegister) break
        if (written != null && instruction.writesAWideRegister && written + 1 == literalRegister) {
            break
        }
    }
    check(invokeIndex >= 0) {
        "No call reads the literal loaded at index $literalIndex"
    }
    val resultIndex = invokeIndex + 1
    check(
        resultIndex < instructions.count() &&
            getInstruction(resultIndex).opcode == MOVE_RESULT
    ) {
        "The call after the literal at index $literalIndex does not take its result"
    }
    return resultIndex
}
