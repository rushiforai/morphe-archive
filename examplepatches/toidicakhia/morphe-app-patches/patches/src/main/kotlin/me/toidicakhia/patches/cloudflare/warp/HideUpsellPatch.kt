package me.toidicakhia.patches.cloudflare.warp

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.shared.Constants.WARP_COMPATIBILITY

private const val PATCH = "Hide upsell and referral UI"
private const val SUBSCRIBE_TO_WARP_ID = 0x7f0a036a
private const val INVITE_BUTTON_ID = 0x7f0a019a
private const val REFER_FRIEND_ID = 0x7f0a028b

private fun hideViewSmali(viewId: Int, useSecondLocal: Boolean): String {
    val visibilityRegister = if (useSecondLocal) "v1" else "p1"
    return """
        const v0, 0x${viewId.toString(16)}
        invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;
        move-result-object v0
        const/16 $visibilityRegister, 0x8
        invoke-virtual {v0, $visibilityRegister}, Landroid/view/View;->setVisibility(I)V
    """.trimIndent()
}

@Suppress("unused")
val hideUpsellPatch = patch(
    name = PATCH,
    description = "Hides WARP+ subscribe, invite and refer-friend buttons in the WARP drawer fragments while keeping the DNS mode switch intact.",
    default = false,
) {
    compatibleWith(WARP_COMPATIBILITY)

    execute {
        val targets = listOf(
            "Lcom/cloudflare/app/presentation/warp/dashboarddrawer/WarpDrawerFragment;" to listOf(SUBSCRIBE_TO_WARP_ID),
            "Lcom/cloudflare/app/presentation/warp/dashboarddrawer/WarpPlusDrawerFragment;" to listOf(SUBSCRIBE_TO_WARP_ID, INVITE_BUTTON_ID),
            "Lcom/cloudflare/app/presentation/warp/dashboarddrawer/WarpPlusUnlimitedDrawerFragment;" to listOf(REFER_FRIEND_ID),
        )
        for ((classType, ids) in targets) {
            val classDef = mutableClassDefBy(classType)
            val onViewCreated = classDef.methods.firstOrNull {
                it.name == "onViewCreated" && it.parameterTypes.size == 2
            } ?: throw PatchException("$PATCH: onViewCreated not found in $classType")
            val instructions = onViewCreated.implementation!!.instructions
            val superIndex = instructions.indexOfFirst { instruction ->
                instruction is ReferenceInstruction &&
                    instruction.reference.toString().contains("DrawerFragment;->onViewCreated(")
            }
            if (superIndex < 0) {
                throw PatchException("$PATCH: super onViewCreated call not found in $classType")
            }
            // v0 is always a local register; v1 is only a local when locals >= 2.
            val localCount = onViewCreated.implementation!!.registerCount - 3
            val useSecondLocal = localCount >= 2
            if (!useSecondLocal && ids.size > 1) {
                throw PatchException("$PATCH: not enough local registers in $classType")
            }
            val block = ids.joinToString("\n") { hideViewSmali(it, useSecondLocal) }
            // Inject after super.onViewCreated so p1 (the view parameter) is free to reuse
            // as the visibility constant in methods with a single local register.
            onViewCreated.addInstructions(superIndex + 1, block)
        }
    }
}
