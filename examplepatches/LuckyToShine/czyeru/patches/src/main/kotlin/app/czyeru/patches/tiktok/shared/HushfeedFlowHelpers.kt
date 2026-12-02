/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Helpers copied from Hushfeed (https://github.com/SysAdminDoc/hushfeed) at b05529fe9:
 * branchTargets from misc/navigation/Fingerprints.kt, writes from misc/popups/WindDownScreens.kt.
 */
package app.czyeru.patches.tiktok.shared

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload

/** The indexes of every instruction a branch, a switch case or an exception handler can land on. */
internal fun Method.branchTargets(): Set<Int> {
    val implementation = implementation ?: return emptySet()
    val instructions = implementation.instructions.toList()
    val addresses = IntArray(instructions.size)
    var address = 0
    instructions.forEachIndexed { index, instruction ->
        addresses[index] = address
        address += instruction.codeUnits
    }
    val indexAt = addresses.withIndex().associate { it.value to it.index }
    val targets = HashSet<Int>()
    instructions.forEachIndexed { index, instruction ->
        if (instruction !is OffsetInstruction) return@forEachIndexed
        val target = addresses[index] + instruction.codeOffset
        if (instruction.opcode == Opcode.PACKED_SWITCH || instruction.opcode == Opcode.SPARSE_SWITCH) {
            val payload = instructions[indexAt.getValue(target)] as SwitchPayload
            payload.switchElements.forEach { element -> indexAt[addresses[index] + element.offset]?.let(targets::add) }
        } else {
            indexAt[target]?.let(targets::add)
        }
    }
    implementation.tryBlocks.forEach { block ->
        block.exceptionHandlers.forEach { handler -> indexAt[handler.handlerCodeAddress]?.let(targets::add) }
    }
    return targets
}

/** Whether this instruction writes [register], either half of a wide write included. */
internal fun Instruction.writes(register: Int): Boolean {
    if (!opcode.setsRegister() || this !is OneRegisterInstruction) return false
    return registerA == register || (opcode.setsWideRegister() && registerA + 1 == register)
}
