/*
 * Portions adapted from Lustx Patches (https://codeberg.org/10kx/lustx-patches,
 * originally by sqzass, GPLv3) for ChapChap / Snapchat. See LUSTX_PORT.md.
 */
package fr.josselinonduty.snapchat.lustx

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

internal fun isControlFlowOp(op: Opcode): Boolean = op.name.startsWith("GOTO") ||
    op.name.startsWith("IF_") ||
    op.name.startsWith("RETURN") ||
    op == Opcode.PACKED_SWITCH ||
    op == Opcode.SPARSE_SWITCH ||
    op == Opcode.THROW ||
    op == Opcode.MOVE_EXCEPTION

internal fun argRegistersOf(ins: Instruction): List<Int>? = when (ins) {
    is FiveRegisterInstruction -> listOf(
        ins.registerC,
        ins.registerD,
        ins.registerE,
        ins.registerF,
        ins.registerG,
    ).take(ins.registerCount)
    is RegisterRangeInstruction ->
        (ins.startRegister until ins.startRegister + ins.registerCount).toList()
    else -> null
}
