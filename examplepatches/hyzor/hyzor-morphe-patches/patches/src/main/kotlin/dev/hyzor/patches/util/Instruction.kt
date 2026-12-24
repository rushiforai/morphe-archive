/*
 * Copyright 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 *
 * Ported from the shared smali helpers in hxreborn/morphe-patches (GPL-3.0-only).
 */

package dev.hyzor.patches.util

import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

/** The register number holding argument [position] of an invoke instruction (receiver is 0). */
internal fun Instruction.argumentRegister(position: Int): Int = when (this) {
    is RegisterRangeInstruction -> {
        if (position !in 0 until registerCount) {
            throw PatchException("Argument $position out of range for $opcode with $registerCount registers")
        }
        startRegister + position
    }
    is FiveRegisterInstruction -> {
        if (position !in 0 until registerCount) {
            throw PatchException("Argument $position out of range for $opcode with $registerCount registers")
        }
        listOf(registerC, registerD, registerE, registerF, registerG)[position]
    }
    else -> throw PatchException("Expected an invoke, found $opcode")
}
