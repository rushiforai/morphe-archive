package app.shared

import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload

/** Use an encoding which can actually address the destination register. */
internal fun intConstant(register: Int, value: Int = 0): String {
    if (register !in 0..255) {
        throw PatchException("Cannot write integer constant to v$register without a scratch register")
    }
    return when {
        register <= 15 && value in -8..7 -> "const/4 v$register, $value"
        value in Short.MIN_VALUE..Short.MAX_VALUE -> "const/16 v$register, $value"
        else -> "const v$register, $value"
    }
}

internal fun Method.requireRegister(register: Int) {
    val count = implementation?.registerCount
        ?: throw PatchException("$definingClass->$name has no implementation")
    if (register !in 0 until count) {
        throw PatchException("$definingClass->$name has $count registers; v$register is unavailable")
    }
}

internal fun Instruction.writesToRegister(register: Int): Boolean =
    this is OneRegisterInstruction && opcode.setsRegister() &&
        (registerA == register || (opcode.setsWideRegister() && registerA + 1 == register))

/**
 * Resolve only an unmodified literal in the same straight-line basic block.
 * Unknown values are not proof that a call reads a particular system setting.
 */
internal fun List<Instruction>.constantStringBefore(index: Int, register: Int, window: Int = 16): String? {
    val addresses = IntArray(size + 1)
    indices.forEach { addresses[it + 1] = addresses[it] + this[it].codeUnits }
    val incomingTargets = mutableSetOf<Int>()
    forEachIndexed { at, instruction ->
        if (instruction is OffsetInstruction) {
            val target = addresses[at] + instruction.codeOffset
            incomingTargets += target
            if (instruction.opcode in setOf(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH)) {
                val payloadIndex = addresses.binarySearch(target)
                val payload = getOrNull(payloadIndex) as? SwitchPayload
                payload?.switchElements?.forEach { incomingTargets += addresses[at] + it.offset }
            }
        }
    }
    if (addresses[index] in incomingTargets) return null
    for (at in index - 1 downTo maxOf(0, index - window)) {
        val instruction = this[at]
        if (instruction is OffsetInstruction || instruction.opcode == Opcode.MOVE_EXCEPTION ||
            !instruction.opcode.canContinue()
        ) return null
        if (instruction is OneRegisterInstruction && instruction.registerA == register &&
            instruction.opcode in setOf(Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO)
        ) return instruction.stringReferenceOrNull()
        if (instruction.writesToRegister(register) || addresses[at] in incomingTargets) return null
    }
    return null
}
