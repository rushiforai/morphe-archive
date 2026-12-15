package app.template.patches.eyecon.ui

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * MainActivity's keypad-position method sets the visibility of several bottom bar buttons at runtime (Premium,
 * Spam, Rewards, the keypad), so a layout edit alone does not stick. Before every return-void of [method] this
 * inserts findViewById(id/[idName]).setVisibility(GONE). It only uses v0 and v1, which are locals (not p0) and
 * dead at a return-void, so several of these hooks can sit in front of the same return in any order. Fails
 * unless the method is an instance method, still loads the id itself, calls findViewById(int) and has a
 * return-void that is not a branch target.
 */
internal fun hideBarButtonBeforeReturns(method: MutableMethod, idName: String, patchName: String) {
    val viewId = resourceId(ResourceType.ID, idName).toInt()
    if (AccessFlags.STATIC.isSet(method.accessFlags)) {
        throw PatchException("$patchName: ${method.name} is static, expected the activity's instance method")
    }
    val insns = method.implementation?.instructions?.toList()
        ?: throw PatchException("$patchName: ${method.name} has no implementation")
    if (insns.none { (it as? NarrowLiteralInstruction)?.narrowLiteral == viewId }) {
        throw PatchException("$patchName: ${method.name} no longer loads id/$idName")
    }
    val findViewById = insns.firstNotNullOfOrNull { insn ->
        ((insn as? ReferenceInstruction)?.reference as? MethodReference)
            ?.takeIf { it.name == "findViewById" && it.parameterTypes == listOf("I") && it.returnType == "Landroid/view/View;" }
    } ?: throw PatchException("$patchName: no findViewById(int) call in ${method.name}")
    val returns = insns.indices.filter { insns[it].opcode == Opcode.RETURN_VOID }
    if (returns.isEmpty()) throw PatchException("$patchName: ${method.name} has no return-void")
    val locals = method.implementation!!.registerCount - method.parameterTypes.size - 1
    if (locals < 2) throw PatchException("$patchName: ${method.name} has only $locals free registers")

    // Highest index first so the earlier indices stay valid.
    for (at in returns.reversed()) {
        method.requireNoBranchTargetAt(at, "return-void in ${method.name}")
        method.addInstructionsChecked(
            at,
            """
                const v0, $viewId
                invoke-virtual {p0, v0}, ${findViewById.definingClass}->findViewById(I)Landroid/view/View;
                move-result-object v0
                const/16 v1, 0x8
                invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
            """,
        )
    }
}
