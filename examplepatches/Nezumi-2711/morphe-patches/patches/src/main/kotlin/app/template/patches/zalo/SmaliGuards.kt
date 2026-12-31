package app.template.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/** At the start of the method: runs [returnSmali] when [condition], an `invoke-static` returning Z, is true. */
internal fun MutableMethod.returnEarlyIf(condition: String, returnSmali: String) {
    val parameterRegisters = parameterTypes.sumOf { type -> if (type.toString() in listOf("J", "D")) 2 else 1 } +
        (if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1)
    check(implementation!!.registerCount > parameterRegisters) { "$definingClass->$name has no free register" }
    addInstructionsWithLabels(0, """
        $condition
        move-result v0
        if-eqz v0, :nezumi_continue
        $returnSmali
    """.trimIndent(), ExternalLabel("nezumi_continue", getInstruction(0)))
}

/** Passes the first `move-result` after [index] through [hook], a static method taking and returning that value. */
internal fun MutableMethod.filterResultAfter(index: Int, hook: String) {
    val resultIndex = implementation!!.instructions.withIndex()
        .first { (at, instruction) -> at > index && instruction.opcode == Opcode.MOVE_RESULT }.index
    val register = getInstruction<OneRegisterInstruction>(resultIndex).registerA
    addInstructions(resultIndex + 1, """
        invoke-static/range {v$register .. v$register}, $hook
        move-result v$register
    """.trimIndent())
}
