package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainActivityOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.locket.locketConfigConstantsPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val GRID_OVERLAY = "Lme/toidicakhia/extension/locket/camera/LocketGridOverlay;"

/**
 * `MainActivity` owns the window the camera preview renders into. Adding a
 * rule-of-thirds overlay view to its decor view during `onCreate` (gated by
 * the Locket Extra switch) draws composition guides over the live preview
 * without ever appearing in captured photos.
 */
@Suppress("unused")
val locketCameraGridOverlayPatch = bytecodePatch(
    name = "Camera grid overlay",
    description = "Draws a rule-of-thirds composition grid over the camera viewfinder. A Locket Extra switch controls it.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markCameraGridOverlayPatchApplied()V")
        }
        LocketMainActivityOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {p0}, $GRID_OVERLAY->apply(Landroid/app/Activity;)V")
        }
    }
}
