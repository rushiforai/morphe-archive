package app.template.patches.eyecon.ui

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.template.patches.shared.Constants.COMPATIBILITY_EYECON
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hidePremiumTabPatch = bytecodePatch(
    name = "Hide Premium tab",
    description = "Hides the Premium tab in the bottom bar.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_EYECON)

    execute {
        // The Premium button is GONE in the layout and only shown by this method when the remote
        // "home_screen_keypad_btn_location" setting puts the keypad above the bar (Premium takes its
        // slot), so a layout change would not stick. Before every return the button is set GONE again.
        val premiumId = resourceId(ResourceType.ID, "EIB_premium").toInt()
        val method = PremiumTabFingerprint.method
        if (com.android.tools.smali.dexlib2.AccessFlags.STATIC.isSet(method.accessFlags)) {
            throw PatchException("Hide Premium tab: ${method.name} is static, expected the activity's instance method")
        }
        val insns = method.implementation?.instructions?.toList()
            ?: throw PatchException("Hide Premium tab: ${method.name} has no implementation")
        if (insns.none { (it as? NarrowLiteralInstruction)?.narrowLiteral == premiumId }) {
            throw PatchException("Hide Premium tab: ${method.name} no longer loads id/EIB_premium")
        }
        val findViewById = insns.firstNotNullOfOrNull { insn ->
            ((insn as? ReferenceInstruction)?.reference as? MethodReference)
                ?.takeIf { it.name == "findViewById" && it.parameterTypes == listOf("I") && it.returnType == "Landroid/view/View;" }
        } ?: throw PatchException("Hide Premium tab: no findViewById(int) call in ${method.name}")
        val returns = insns.indices.filter { insns[it].opcode == Opcode.RETURN_VOID }
        if (returns.isEmpty()) throw PatchException("Hide Premium tab: ${method.name} has no return-void")
        val locals = method.implementation!!.registerCount - method.parameterTypes.size - 1
        if (locals < 2) throw PatchException("Hide Premium tab: ${method.name} has only $locals free registers")

        // Highest index first so the earlier indices stay valid.
        for (at in returns.reversed()) {
            method.requireNoBranchTargetAt(at, "return-void in ${method.name}")
            method.addInstructionsChecked(
                at,
                """
                    const v0, $premiumId
                    invoke-virtual {p0, v0}, ${findViewById.definingClass}->findViewById(I)Landroid/view/View;
                    move-result-object v0
                    const/16 v1, 0x8
                    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
                """,
            )
        }
    }
}
