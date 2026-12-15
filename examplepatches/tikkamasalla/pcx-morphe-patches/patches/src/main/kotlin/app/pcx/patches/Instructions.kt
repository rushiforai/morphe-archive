package app.pcx.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.toInstructions
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * Inserts straight-line [smali] in front of the instruction at [index] so that it also runs for branches that jump to a
 * label on that instruction (plain addInstructions leaves the label on the displaced instruction and jumps past the new code).
 */
fun MutableMethod.addInstructionsAtLabel(index: Int, smali: String) {
    val displaced = implementation!!.instructions[index]
    if (displaced.opcode in listOf(Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_WIDE, Opcode.MOVE_RESULT_OBJECT, Opcode.MOVE_EXCEPTION)) {
        throw PatchException("cannot insert in front of ${displaced.opcode}")
    }
    val compiled = smali.toInstructions(this)
    replaceInstruction(index, compiled.first())
    addInstructions(index + 1, compiled.drop(1) + displaced)
}

/**
 * Runs [mod] (smali; may return or fall through) at the start of this method only while the mod setting is on: [settingCall] is the static boolean
 * getter that is true when the mod behaviour is wanted. With the setting off the method runs the app's own code. Needs v0, which is free at
 * entry for every method that has a register above its parameters.
 */
fun MutableMethod.guardWithSetting(settingCall: String, mod: String) {
    val params = parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 as Int } + (if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1)
    if (implementation!!.registerCount - params < 1) throw PatchException("$definingClass->$name: no local register for the settings guard")
    addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $settingCall
            move-result v0
            if-eqz v0, :pcx_stock
            $mod
            :pcx_stock
            nop
        """,
    )
}
