package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.LocketCameraSetZoomRatioFingerprint
import me.toidicakhia.patches.locket.LocketZoomControllerInitFingerprint
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val CAMERA_ZOOM =
    "Lme/toidicakhia/extension/locket/camera/LocketCameraZoom;"

/**
 * Clamps every camera zoom request to the active lens's reported minimum and
 * maximum in CameraX's zoom setter. Locket's zoom UI can offer levels above
 * the active lens's maximum; CameraX rejects such ratios, which can leave
 * the preview stuck or wedge the camera. Clamping at the setter protects
 * every path (zoom button, volume keys, gestures).
 */
@Suppress("unused")
val locketCameraZoomClampPatch = bytecodePatch(
    name = "Clamp camera zoom to hardware range",
    description = "Clamps every camera zoom request to the active lens's reported " +
        "minimum and maximum so an out-of-range level cannot freeze the preview.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    extendWith("extensions/extension.mpe")

    execute {
        // p0 is the controller, p1 the requested ratio. The range lives on
        // the zoom-state holder in fields d (min) and e (max). The capture
        // call remembers the live controller and range for the zoom button;
        // every real setter call (pinch, stock UI, button) updates it.
        LocketCameraSetZoomRatioFingerprint.matchSingle().method.apply {
            addInstructions(
                0,
                """
                    iget-object v0, p0, Ltj1;->i:Lw5g;
                    iget v0, v0, Lw5g;->d:F
                    iget-object v1, p0, Ltj1;->i:Lw5g;
                    iget v1, v1, Lw5g;->e:F
                    invoke-static {p0, v0, v1}, $CAMERA_ZOOM->captureActive(Ljava/lang/Object;FF)V
                    invoke-static {p1, v0, v1}, $CAMERA_ZOOM->clampRatio(FFF)F
                    move-result p1
                """.trimIndent()
            )
        }

        // Also capture the controller at construction (p8 is the zoom-state
        // holder) so the zoom button works before the first pinch or toggle.
        // The constructor has no local registers; v11/v12 are parameters
        // whose fields were already stored by the final instruction.
        LocketZoomControllerInitFingerprint.matchSingle().method.apply {
            addInstructions(
                implementation!!.instructions.size - 1,
                """
                    iget v11, p8, Lw5g;->d:F
                    iget v12, p8, Lw5g;->e:F
                    invoke-static {p0, v11, v12}, $CAMERA_ZOOM->capture(Ljava/lang/Object;FF)V
                """.trimIndent()
            )
        }
    }
}
