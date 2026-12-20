package dev.jason.gboardpatches.patches.gboard.shared

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.*

internal fun Instruction.isOpcode(expected: String) = opcode.name.normalizedGboardOpcode() == expected.normalizedGboardOpcode()
internal fun Instruction.isMethodReference(descriptor: String) = methodReference()?.toString() == descriptor
internal fun Instruction.isMethodReferenceInClass(classDescriptor: String) = methodReference()?.definingClass == classDescriptor
internal fun Instruction.isFieldReference(descriptor: String) = fieldReference()?.toString() == descriptor
internal fun Instruction.isReference(descriptor: String) = (this as? ReferenceInstruction)?.reference?.toString() == descriptor

internal fun Instruction.invokeRegisters(descriptor: String): List<Int>? =
    registerShape()?.takeIf { isMethodReference(descriptor) && opcode.name.normalizedGboardOpcode().startsWith("INVOKE_") && (this is RegisterRangeInstruction || this is FiveRegisterInstruction) }

internal fun Instruction.isInvoke(opcode: String, descriptor: String, vararg registers: Int) = isOpcode(opcode) && invokeRegisters(descriptor) == registers.toList()
internal fun Instruction.isRegisterOperation(opcode: String, vararg registers: Int) = isOpcode(opcode) && registerShape() == registers.toList()
internal fun Instruction.isLiteralWrite(register: Int, literal: Long) = (this as? OneRegisterInstruction)?.registerA == register && literalValue() == literal
internal fun Instruction.mentionedRegisters(): Set<Int> = registerShape()?.toSet().orEmpty()
internal fun Instruction.definesRegister(register: Int) =
    this is OneRegisterInstruction && opcode != Opcode.CHECK_CAST && opcode.setsRegister() && (registerA == register || (opcode.setsWideRegister() && registerA + 1 == register))

internal fun List<Instruction>.codeAddressOf(index: Int): Int {
    check(index in indices)
    var address = 0; for (i in 0 until index) address += this[i].codeUnits; return address
}

internal fun Instruction.semanticShape(): String = buildString {
    append(opcode.name.normalizedGboardOpcode())
    when (this@semanticShape) {
        is RegisterRangeInstruction -> append("|range=").append(startRegister).append(',').append(registerCount)
        is FiveRegisterInstruction -> append("|5=").append(registerCount).append(',').append(registerC).append(',').append(registerD).append(',').append(registerE).append(',').append(registerF).append(',').append(registerG)
        is ThreeRegisterInstruction -> append("|3=").append(registerA).append(',').append(registerB).append(',').append(registerC)
        is TwoRegisterInstruction -> append("|2=").append(registerA).append(',').append(registerB)
        is OneRegisterInstruction -> append("|1=").append(registerA)
    }
    if (this@semanticShape is ReferenceInstruction) append("|ref=").append(reference)
    when (this@semanticShape) {
        is WideLiteralInstruction -> append("|wide=").append(wideLiteral)
        is NarrowLiteralInstruction -> append("|narrow=").append(narrowLiteral)
    }
    if (this@semanticShape is OffsetInstruction) append("|offset=").append(codeOffset)
}

internal fun List<Instruction>.indexOfLiteralGuard(literal: Long, branchOpcode: String) =
    (0 until lastIndex).indexOfFirst { i -> this[i].literalValue() == literal && this[i + 1].isOpcode(branchOpcode) }

private fun Instruction.literalValue() = when (this) {
    is WideLiteralInstruction -> wideLiteral; is NarrowLiteralInstruction -> narrowLiteral.toLong(); else -> null
}

private fun Instruction.registerShape(): List<Int>? = when (this) {
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is FiveRegisterInstruction -> registers()
    is ThreeRegisterInstruction -> listOf(registerA, registerB, registerC)
    is TwoRegisterInstruction -> listOf(registerA, registerB)
    is OneRegisterInstruction -> listOf(registerA)
    else -> null
}

private fun String.normalizedGboardOpcode() = uppercase().replace('-', '_').replace('/', '_')
