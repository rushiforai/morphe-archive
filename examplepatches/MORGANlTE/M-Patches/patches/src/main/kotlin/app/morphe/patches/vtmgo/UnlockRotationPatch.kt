package app.morphe.patches.vtmgo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel

@Suppress("unused")
val unlockRotationPatch = patch(
    name = "Unlock free rotation",
    description = "Unlocks portrait and landscape rotation restrictions across phones and tablets " +
            "so every screen rotates freely with your device sensor. Toggleable in M-Patches settings."
) {
    compatibleWith(Constants.COMPATIBILITY_VTM_GO)
    dependsOn(vtmGoSettingsPatch)

    execute {
        val method = DefaultOrientationHelperSetRequestedOrientationFingerprint.method
        val firstInstruction = method.implementation?.instructions?.firstOrNull()
            ?: throw PatchException("DefaultOrientationHelper.setRequestedOrientation has no implementation")
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static {p1}, $VTMGO_EXTENSION_UI->handleFreeRotation(Landroid/app/Activity;)Z
                move-result v0
                if-eqz v0, :proceed
                return-void
            """,
            ExternalLabel("proceed", firstInstruction)
        )
    }
}
