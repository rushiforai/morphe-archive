package app.template.patches.yarakids

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.addInstructionChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Makes the one SharedPreferences.getBoolean read in [this] answer true: `const/16 vX, 0x1` goes
 * right after its move-result, overwriting the stored value in the same register. Fails loudly when
 * the method does not hold exactly one such read followed by a move-result (rule 3).
 */
internal fun MutableMethod.forceSubscribedReadTrue() {
    val insns = implementation!!.instructions.toList()
    val reads = insns.indices.filter { index ->
        val ref = (insns[index] as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == "Landroid/content/SharedPreferences;" && ref.name == "getBoolean"
    }
    if (reads.size != 1) {
        throw PatchException("Yara Kids: $definingClass->$name has ${reads.size} getBoolean reads, expected 1")
    }
    val result = insns.getOrNull(reads.single() + 1)
    if (result == null || result.opcode != Opcode.MOVE_RESULT) {
        throw PatchException("Yara Kids: $definingClass->$name getBoolean is not followed by a move-result")
    }
    val register = (result as OneRegisterInstruction).registerA
    requireNoBranchTargetAt(reads.single() + 2, "$definingClass->$name subscribed read")
    addInstructionChecked(reads.single() + 2, "const/16 v$register, 0x1")
}
