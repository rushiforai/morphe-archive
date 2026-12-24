/*
 * Copyright © 2026 roveridev
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.roveridev.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode

/**
 * Runs [instruction] right before the method returns, on every path.
 *
 * Branches that end the method jump to its return-void. Each return-void is replaced in place,
 * which keeps those branch labels on it, and a new return-void follows the call.
 */
internal fun MutableMethod.callBeforeReturnVoid(instruction: String) {
    val returns = instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
    check(returns.isNotEmpty()) { "$name has no return-void" }
    returns.reversed().forEach { index ->
        replaceInstruction(index, instruction)
        addInstruction(index + 1, "return-void")
    }
}
