package app.jofslash.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val REQUEST = "requestInAppReview (%s)"

/**
 * Stops Google Play's "rate this app" dialog. The app asks Play's library for it, and the library answers as
 * it does on a phone without the Play Store, which apps have to handle anyway.
 */
internal fun BytecodePatchContext.blockRatingPrompts() {
    fun string(instruction: Any) = ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
    fun Method.asksForReview() = implementation?.instructions?.any { string(it) == REQUEST } == true

    val classes = mutableListOf<ClassDef>()
    classDefForEach { if (it.methods.any { method -> method.asksForReview() }) classes += it }
    if (classes.isEmpty()) throw PatchException("Couldn't find Google Play's review library")

    classes.forEach { classDef ->
        mutableClassDefBy(classDef).methods.filter { it.asksForReview() }.forEach { method ->
            // It reads its connection to the Play Store and checks it for null: make it null.
            val instructions = method.implementation!!.instructions.toList()
            val start = instructions.indexOfFirst { string(it) == REQUEST }
            val check = (start until instructions.size).first {
                instructions[it].opcode == Opcode.IF_NEZ || instructions[it].opcode == Opcode.IF_EQZ
            }
            val register = (instructions[check] as OneRegisterInstruction).registerA
            val read = (start until check).lastOrNull {
                (instructions[it] as? OneRegisterInstruction)?.registerA == register
            }
            if (read == null || instructions[read].opcode != Opcode.IGET_OBJECT) {
                throw PatchException("Google Play's review library checks for the Play Store differently")
            }
            method.addInstructions(read + 1, "const/16 v$register, 0x0")
        }
    }
}
