package app.yihome.patches

import app.morphe.patcher.patch.*
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

val hideRiskPromotionPatch = patch(
    name = "Hide Activity risk banner",
    description = "Hides Know what matters / Unlock in Activity without changing risk filters or alerts.",
    default = true,
) {
    category("\u200BAppearance & Interface")
    compatibleWith(promoCompatibility)
    execute {
        val method = promoMethod(ALERT, "D5", "", 7, 18)
        val ins = method.implementation!!.instructions
        val field = (ins.getOrNull(48) as? ReferenceInstruction)?.reference as? FieldReference
        val call = ins.getOrNull(50) as? FiveRegisterInstruction
        val ref = (call as? ReferenceInstruction)?.reference as? MethodReference
        if (field?.definingClass != ALERT || field.name != "p0" || field.type != "Landroid/view/View;" ||
            call?.opcode != Opcode.INVOKE_VIRTUAL || call.registerCount != 2 || call.registerC != 0 || call.registerD != 2 ||
            ref?.definingClass != "Landroid/view/View;" || ref.name != "setVisibility" ||
            ins.getOrNull(49)?.opcode != Opcode.IF_EQZ)
            throw PatchException("[YI Promo] Unexpected Activity banner visibility site")
        // p0 is bound to clAiRiskLevelHook. v3 is already GONE (8) in D5;
        // the other two writes to this view already use v3. Layout starts GONE.
        // Do not alter the visibility of the Risk filter or the alert list.
        method.replaceInstruction(50, "invoke-virtual {v0, v3}, Landroid/view/View;->setVisibility(I)V")
        promoLog.info("[YI Promo] Activity risk promotion hidden")
    }
}
