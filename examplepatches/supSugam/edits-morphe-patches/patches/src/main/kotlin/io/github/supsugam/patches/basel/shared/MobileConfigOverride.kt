package io.github.supsugam.patches.basel.shared

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val MAX_INVOKE_LOOKAHEAD = 8

internal fun buildConstBooleanInstruction(register: Int, value: Boolean): String {
    val literal = if (value) "0x1" else "0x0"
    return if (register <= 15) {
        "const/4 v$register, $literal"
    } else {
        "const/16 v$register, $literal"
    }
}

internal fun MutableMethod.overrideMobileConfigFlags(
    flagValues: Map<Long, Boolean>,
): Int {
    var patchCount = 0
    val instructions = implementation?.instructions ?: return 0

    for (index in instructions.indices) {
        val flagLiteral = (instructions[index] as? WideLiteralInstruction)?.wideLiteral ?: continue
        val desiredValue = flagValues[flagLiteral] ?: continue

        val moveResultIndex = findBooleanMoveResultIndex(instructions, index) ?: continue
        val register = (instructions[moveResultIndex] as OneRegisterInstruction).registerA
        replaceInstruction(moveResultIndex, buildConstBooleanInstruction(register, desiredValue))
        patchCount++
    }

    return patchCount
}

private fun findBooleanMoveResultIndex(
    instructions: List<Instruction>,
    constWideIndex: Int,
): Int? {
    val endIndex = minOf(constWideIndex + MAX_INVOKE_LOOKAHEAD, instructions.lastIndex)
    for (cursor in (constWideIndex + 1)..endIndex) {
        val methodReference = (instructions[cursor] as? ReferenceInstruction)?.reference as? MethodReference
            ?: continue
        if (methodReference.returnType != "Z" || !methodReference.parameterTypes.contains("J")) {
            continue
        }
        val nextIndex = cursor + 1
        if (nextIndex <= instructions.lastIndex && instructions[nextIndex].opcode == Opcode.MOVE_RESULT) {
            return nextIndex
        }
    }
    return null
}
