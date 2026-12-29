package app.template.patches.cricfy

import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction20t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction30t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31t
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

/** Return the numeric register for an explicit parameter, including wide parameters. */
internal fun Method.parameterRegister(parameterIndex: Int): Int {
    val implementation = implementation ?: error("${definingClass}->${name} has no implementation")
    require(parameterIndex in parameters.indices) { "Parameter index $parameterIndex is out of range" }
    val types = parameters.map { it.type.toString() }
    val static = AccessFlags.STATIC.isSet(accessFlags)
    val parameterWords = types.sumOf { if (it == "J" || it == "D") 2 else 1 } + if (static) 0 else 1
    val firstParameter = implementation.registerCount - parameterWords
    val receiverWords = if (static) 0 else 1
    val precedingWords = types.take(parameterIndex).sumOf { if (it == "J" || it == "D") 2 else 1 }
    return firstParameter + receiverWords + precedingWords
}

/** Return the numeric register for an instance method's receiver. */
internal fun Method.receiverRegister(): Int {
    check(!AccessFlags.STATIC.isSet(accessFlags)) { "${definingClass}->${name} is static" }
    val implementation = implementation ?: error("${definingClass}->${name} has no implementation")
    val parameterWords = parameters.sumOf { if (it.type.toString() == "J" || it.type.toString() == "D") 2 else 1 } + 1
    return implementation.registerCount - parameterWords
}

internal fun MutableMethodImplementation.codeAddressAt(instructionIndex: Int): Int {
    require(instructionIndex in 0..instructions.size) { "Instruction index $instructionIndex is out of range" }
    return instructions.take(instructionIndex).sumOf { it.codeUnits }
}

internal fun MutableMethodImplementation.branchTargetIndex(instructionIndex: Int): Int? =
    (instructions[instructionIndex] as? BuilderOffsetInstruction)?.target?.location?.index

/** All registers named by the common dexlib instruction formats. */
internal fun Instruction.registers(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG)
        .take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is ThreeRegisterInstruction -> listOf(registerA, registerB, registerC)
    is TwoRegisterInstruction -> listOf(registerA, registerB)
    is OneRegisterInstruction -> listOf(registerA)
    else -> emptyList()
}

/** Retarget an existing branch while preserving its opcode and register operands. */
internal fun MutableMethodImplementation.retargetBranch(instructionIndex: Int, targetIndex: Int) {
    require(instructionIndex in instructions.indices && targetIndex in instructions.indices) {
        "Branch or target index is out of range"
    }
    val label = newLabelForIndex(targetIndex)
    val replacement = when (val instruction = instructions[instructionIndex]) {
        is BuilderInstruction10t -> BuilderInstruction10t(instruction.opcode, label)
        is BuilderInstruction20t -> BuilderInstruction20t(instruction.opcode, label)
        is BuilderInstruction21t -> BuilderInstruction21t(instruction.opcode, instruction.registerA, label)
        is BuilderInstruction22t -> BuilderInstruction22t(
            instruction.opcode, instruction.registerA, instruction.registerB, label,
        )
        is BuilderInstruction30t -> BuilderInstruction30t(instruction.opcode, label)
        is BuilderInstruction31t -> BuilderInstruction31t(instruction.opcode, instruction.registerA, label)
        else -> error("Unsupported branch instruction at $instructionIndex: ${instruction.opcode}")
    }
    replaceInstruction(instructionIndex, replacement)
    check(branchTargetIndex(instructionIndex) == targetIndex) {
        "Branch at $instructionIndex did not retain its new target $targetIndex"
    }
}
