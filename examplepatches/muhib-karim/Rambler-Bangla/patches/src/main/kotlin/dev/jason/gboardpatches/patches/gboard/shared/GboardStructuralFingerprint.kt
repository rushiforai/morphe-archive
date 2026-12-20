package dev.jason.gboardpatches.patches.gboard.shared

import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.instruction.formats.ArrayPayload

internal fun MutableMethod.gboardStructuralFingerprint(startInstructionIndex: Int = 0): String {
    val impl = implementation ?: error("No instructions in $definingClass->$name")
    val insns = impl.instructions
    require(startInstructionIndex in 0..insns.size) {
        "Invalid fingerprint start index $startInstructionIndex for $definingClass->$name"
    }
    val prefixCodeUnits = insns.take(startInstructionIndex).sumOf { it.codeUnits }
    val canonical = buildString {
        append("registers=").append(impl.registerCount)
        insns.drop(startInstructionIndex).forEachIndexed { index, insn ->
            append('\n').append(index).append(':').append(insn.opcode.name)
            when (insn) {
                is RegisterRangeInstruction -> append("|range=").append(insn.startRegister).append(',').append(insn.registerCount)
                is FiveRegisterInstruction -> append("|registers=").append(insn.registerCount).append(',')
                    .append(insn.registerC).append(',').append(insn.registerD).append(',')
                    .append(insn.registerE).append(',').append(insn.registerF).append(',').append(insn.registerG)
                is ThreeRegisterInstruction -> append("|registers=").append(insn.registerA).append(',').append(insn.registerB).append(',').append(insn.registerC)
                is TwoRegisterInstruction -> append("|registers=").append(insn.registerA).append(',').append(insn.registerB)
                is OneRegisterInstruction -> append("|register=").append(insn.registerA)
            }
            if (insn is ReferenceInstruction) append("|reference=").append(insn.reference)
            if (insn is DualReferenceInstruction) append("|reference2=").append(insn.reference2)
            if (insn is WideLiteralInstruction) append("|literal=").append(insn.wideLiteral)
            if (insn is OffsetInstruction) append("|offset=").append(insn.codeOffset)
            if (insn is VerificationErrorInstruction) append("|verification=").append(insn.verificationError)
            if (insn is FieldOffsetInstruction) append("|fieldOffset=").append(insn.fieldOffset)
            if (insn is VtableIndexInstruction) append("|vtableIndex=").append(insn.vtableIndex)
            if (insn is InlineIndexInstruction) append("|inlineIndex=").append(insn.inlineIndex)
            if (insn is SwitchPayload) {
                append("|switch=")
                insn.switchElements.forEach { append(it.key).append('@').append(it.offset).append(',') }
            }
            if (insn is ArrayPayload) {
                append("|array=").append(insn.elementWidth).append(':')
                insn.arrayElements.forEach { append(it).append(',') }
            }
        }
        impl.tryBlocks.filter { it.startCodeAddress >= prefixCodeUnits }.forEach { tb ->
            append("\ntry=").append(tb.startCodeAddress - prefixCodeUnits).append(',').append(tb.codeUnitCount).append(':')
            tb.exceptionHandlers.forEach { append(it.exceptionType).append('@').append(it.handlerCodeAddress - prefixCodeUnits).append(',') }
        }
    }
    return sha256Hex(canonical)
}
