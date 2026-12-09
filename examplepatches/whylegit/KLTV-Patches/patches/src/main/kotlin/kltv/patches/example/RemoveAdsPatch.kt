package kltv.patches.example

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal val kltvCompatibility = Compatibility(
    name = "KLTV Weather",
    packageName = "com.kltv.android.weather"
)

@Suppress("unused")
val removeAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Disables ad providers, sponsored cards, and Taboola units in KLTV Weather."
) {
    compatibleWith(kltvCompatibility)

    execute {
        // 1. Block all AdViewController.AdProvider entry points (activate, reactivate, refresh)
        listOf(
            adProviderActivateFingerprint,
            adProviderReactivateFingerprint,
            adProviderRefreshFingerprint
        ).forEach { fp ->
            fp.method.addInstructions(0, "return-void")
        }

        // 2. Exit CardAd.pickAd() immediately
        cardAdPickAdFingerprint.method.addInstructions(0, "return-void")

        // 3. Mark CardAd as never viewable
        cardAdIsViewableFingerprint.method.addInstructions(
            0,
            """
            const/4 v0, 0x0
            return v0
            """
        )

        // 4. Remove fetchContent() and hide the Taboola view
        val taboolaMethod = taboolaGetUnitFingerprint.method
        val fetchIndex = taboolaMethod.implementation!!.instructions.indexOfFirst { instruction ->
            (instruction as? ReferenceInstruction)
                ?.reference
                ?.let { it is MethodReference && it.name == "fetchContent" } == true
        }
        val unitRegister = (taboolaMethod.getInstruction(fetchIndex) as FiveRegisterInstruction).registerC
        taboolaMethod.removeInstruction(fetchIndex)
        taboolaMethod.addInstructions(
            fetchIndex,
            """
            const/16 v0, 0x8
            invoke-virtual {v$unitRegister, v0}, Landroid/view/View;->setVisibility(I)V
            """
        )
    }
}
