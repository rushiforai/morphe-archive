package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.LocketCameraSetZoomFingerprint
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val CAMERA_ZOOM =
    "Lme/toidicakhia/extension/locket/camera/LocketCameraZoom;"

/**
 * Nitro Camera's controller forwards every zoom request to CameraX. Locket's
 * JS zoom picker can offer levels above the active lens's `maxZoom`; CameraX
 * rejects such ratios, which can leave the preview stuck or wedge the camera.
 *
 * Clamping here protects every path (the picker, volume keys, gestures and
 * future callers), not just the patched picker. The helper keeps the previous
 * behaviour when the controller reports an unusable `maxZoom <= 1`, because
 * some devices expose a reliable native range while their JS data does not.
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
        LocketCameraSetZoomFingerprint.matchSingle().method.apply {
            // Keep this descriptor in sync with LocketCameraZoom.clamp(Object, double).
            // A mismatched one fails verification and leaves the preview black.
            addInstructions(
                0,
                """
                    invoke-static {p0, p1, p2}, $CAMERA_ZOOM->clamp(Ljava/lang/Object;D)D
                    move-result-wide p1
                """.trimIndent()
            )
        }
    }
}
