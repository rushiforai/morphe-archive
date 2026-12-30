package app.template.patches.moonreader.ads

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_MOONREADER
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.value.IntEncodedValue

private const val ACTIVITY_MAIN = "Lcom/flyersoft/moonreader/ActivityMain;"

/** Hides the side menu's view [idName] right after ActivityMain has looked it up and kept it. */
private fun BytecodePatchContext.hideMenuView(idName: String) {
    val id = resourceId(ResourceType.ID, idName).toInt()
    // sget id, findViewById, move-result-object, iput-object, then the next view: iget-object, sget.
    val shape = listOf(
        Opcode.SGET, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.IPUT_OBJECT, Opcode.IGET_OBJECT, Opcode.SGET,
    )
    val (method, at) = mutableClassDefBy(ACTIVITY_MAIN).methods.flatMap { method ->
        val code = method.implementation?.instructions?.toList().orEmpty()
        code.indices.filter { index ->
            index + shape.size <= code.size && shape.indices.all { code[index + it].opcode == shape[it] } &&
                ((code[index + 1] as ReferenceInstruction).reference as MethodReference).name == "findViewById" &&
                ((code[index] as ReferenceInstruction).reference as FieldReference).let { field ->
                    (classDefByOrNull(field.definingClass)?.staticFields?.firstOrNull { it.name == field.name }?.initialValue as? IntEncodedValue)?.value == id
                }
        }.map { method to it }
    }.singleOrNull() ?: throw PatchException("Disable ads: $ACTIVITY_MAIN does not keep the view $idName once")
    val code = method.implementation!!.instructions.toList()
    fun register(offset: Int) = (code[at + offset] as OneRegisterInstruction).registerA
    val view = register(2)
    val scratch = register(0) // held the id, and is loaded with the next one two instructions later
    if (register(3) != view || register(4) != view || register(5) != scratch || view == scratch) {
        throw PatchException("Disable ads: the registers around $idName changed")
    }
    method.requireNoBranchTargetAt(at + 4, "Disable ads ($idName)")
    method.addInstructionsChecked(
        at + 4,
        """
            const/16 v$scratch, 0x8
            invoke-virtual { v$view, v$scratch }, Landroid/view/View;->setVisibility(I)V
        """,
    )
}

@Suppress("unused")
val disableAdsPatch = bytecodePatch(
    name = "Disable ads",
    description = "Removes all ads."
) {
    compatibleWith(COMPATIBILITY_MOONREADER)

    execute {
        // 1. The single ad gate every ad path consults (constructor, interstitial,
        // exit and rewarded). Forcing it true makes the ad layer never initialize.
        DisableAdsFingerprint.method.returnEarly(true)

        // 2. The ad SDK's launch provider only attaches itself: no app-id check and no
        // app-measurement thread at process start. MobileAds.initialize is untouched (its only
        // caller, in the ad manager, sits behind the gate of step 1).
        MobileAdsInitProviderAttachInfoFingerprint.method.addInstructionsChecked(
            0,
            """
                invoke-super { p0, p1, p2 }, Landroid/content/ContentProvider;->attachInfo(Landroid/content/Context;Landroid/content/pm/ProviderInfo;)V
                return-void
            """,
        )

        // 3. Without ads the side menu's "Remove Ads" row and the line above it have no purpose. The app's own
        // switch for both is skipped in this build, so nothing shows them again.
        hideMenuView("removeAdButton")
        hideMenuView("adLine")
    }
}
