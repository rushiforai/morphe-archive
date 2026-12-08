package app.morphe.patches.vtmgo

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val aspectRatioPatch = patch(
    name = "Aspect ratio & zoom toggle",
    description = "Adds Fit, Fill, Zoom, 4:3, and 16:9 aspect ratio modes to the video player, " +
            "switchable live from the player overlay or M-Patches settings."
) {
    compatibleWith(Constants.COMPATIBILITY_VTM_GO)
    dependsOn(vtmGoSettingsPatch)

    execute {
        BaseVideoPlayerViewOnAttachedToWindowFingerprint.method.addInstruction(
            0,
            "invoke-static {p0}, $VTMGO_EXTENSION_PLAYER->onPlayerViewAttached(Landroid/widget/FrameLayout;)V"
        )

        val onRes = BaseVideoPlayerViewOnVideoResolutionChangedFingerprint.method
        val resIns = onRes.implementation?.instructions?.toList()
            ?: throw PatchException("BaseVideoPlayerView.onVideoResolutionChanged has no implementation")
        val setArIdx = resIns.indexOfFirst {
            it is ReferenceInstruction &&
                (it.reference as? MethodReference)?.name == "setAspectRatio"
        }
        if (setArIdx == -1) {
            throw PatchException("setAspectRatio call not found in onVideoResolutionChanged")
        }
        val invoke = resIns[setArIdx] as? FiveRegisterInstruction
            ?: throw PatchException("Unexpected invoke format for setAspectRatio")
        val containerReg = invoke.registerC
        val ratioReg = invoke.registerD
        onRes.addInstructions(
            setArIdx + 1,
            """
                invoke-static {v$containerReg, v$ratioReg}, $VTMGO_EXTENSION_PLAYER->onAspectRatioUpdated(Landroid/widget/FrameLayout;F)V
            """
        )
    }
}
