package app.larptok.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/** Registers below the parameters, the ones an injection may write. */
internal val Method.locals: Int
    get() {
        val body = implementation ?: return 0
        val parameters = parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } +
            if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
        return body.registerCount - parameters
    }

internal fun MutableMethod.requireLocals(patch: String, count: Int) {
    if (locals < count) {
        throw PatchException("$patch: $definingClass->$name has $locals local register(s), the injection needs $count.")
    }
}

private var guardLabels = 0

/**
 * Puts a question in front of the method: when [call] (an invoke answering Z) answers true the
 * method leaves through [returnSmali], otherwise its own first instruction runs as before.
 * The answer lands in v0. Pattern from Hushfeed's guardAtEntry (GPLv3).
 */
internal fun MutableMethod.guardAtEntry(patch: String, call: String, returnSmali: String) {
    requireLocals(patch, 1)
    val through = "larptok_guard_${guardLabels++}"
    addInstructionsWithLabels(
        0,
        """
            $call
            move-result v0
            if-eqz v0, :$through
            ${returnSmali.trim()}
            :$through
            nop
        """,
    )
}

/**
 * Inserts [smali] before the instruction at [index] so that a branch to that instruction runs
 * the inserted code first.
 */
internal fun MutableMethod.addInstructionsAtControlFlowLabel(index: Int, smali: String) {
    addInstruction(index + 1, getInstruction(index))
    addInstructionsWithLabels(index + 1, smali, *arrayOf<ExternalLabel>())
    removeInstruction(index)
}

/** Whether this instruction overwrites [register]. */
internal fun Instruction.writes(register: Int): Boolean {
    if (!opcode.setsRegister() || this !is OneRegisterInstruction) return false
    return registerA == register || (opcode.setsWideRegister() && registerA + 1 == register)
}

internal fun Opcode.endsFlow() = !canContinue()

/** Whether [type] is [target] or one of its subclasses, as far as the app's classes go. */
internal fun BytecodePatchContext.extendsClass(type: String, target: String): Boolean {
    var at: String? = type
    var depth = 0
    while (at != null && depth++ < 20) {
        if (at == target) return true
        at = classDefByOrNull(at)?.superclass
    }
    return false
}
