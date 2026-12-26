package app.morphe.patches.vix.ads

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.getReference
import app.morphe.util.returnEarly
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hidePlayerUpgradeButtonPatch = patch(
    name = "Hide player upgrade button",
    description = "Hides the Watch with ViX Premium promotional button inside video player controls.",
    default = true,
) {
    category("Ads")
    compatibleWith(*AppCompatibilities.vix())

    execute {
        val bridge = CanShowPremiumButtonBridgeFingerprint.method
        val targetRef = bridge.instructions.firstNotNullOfOrNull { insn ->
            val ref = insn.getReference<MethodReference>() ?: return@firstNotNullOfOrNull null
            if (ref.definingClass == bridge.definingClass &&
                ref.returnType == "Z" &&
                ref.parameterTypes == listOf("Z")
            ) {
                ref
            } else {
                null
            }
        } ?: throw PatchException("Could not resolve canShowPremiumButton target in ${bridge.definingClass}->${bridge.name}")

        val playerClass = mutableClassDefBy(bridge.definingClass)
        val targetMethod = playerClass.methods.singleOrNull {
            it.name == targetRef.name && it.returnType == "Z" && it.parameterTypes == listOf("Z")
        } ?: throw PatchException("Target method ${targetRef.name}(Z)Z not found in ${playerClass.type}")

        targetMethod.returnEarly(false)
    }
}