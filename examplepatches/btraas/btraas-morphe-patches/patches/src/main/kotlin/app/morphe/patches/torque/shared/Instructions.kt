package app.morphe.patches.torque.shared

import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal fun Instruction.methodReference() = (this as? ReferenceInstruction)?.reference as? MethodReference

/** The registers of an invoke instruction, as smali writes them between the braces. */
internal fun Instruction.invokeRegisters(): String = when (this) {
    is RegisterRangeInstruction -> "v$startRegister .. v${startRegister + registerCount - 1}"
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG)
        .take(registerCount).joinToString { "v$it" }
    else -> throw IllegalArgumentException("Not an invoke instruction: $opcode")
}

/** The invoke-static opcode that takes the same registers. */
internal fun Instruction.staticInvokeOpcode() = if (this is RegisterRangeInstruction) "invoke-static/range" else "invoke-static"
