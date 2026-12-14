package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val ZOOM_PICKER =
    "Lme/toidicakhia/extension/locket/camera/LocketZoomPicker;"
private const val CAMERA_CONTROLS =
    "Lme/toidicakhia/extension/locket/camera/LocketCameraControls;"

/**
 * Shows Locket's camera zoom button on every device. Tapping it cycles
 * through 0.5x, 1x, 2x, 3x and 5x (limited to the zoom range the active
 * lens reports), wrapping back to the first ratio after the highest;
 * pinch-to-zoom still works continuously.
 *
 * <p>The stock zoom button only toggles between the minimum and neutral
 * ratios and only appears for lenses reporting a usable range, so this
 * patch silences it and embeds an extension button in the preview frame
 * instead (in the same corner, below the microphone button in video
 * mode). The button drives the CameraX zoom controller captured by the
 * Clamp camera zoom patch, and hides and shows together with Locket's
 * camera controls by mirroring the flash button's AnimatedVisibility
 * state (`e02.a`).
 */
@Suppress("unused")
val locketZoomPickerPatch = bytecodePatch(
    name = "Camera zoom picker",
    description = "Shows Locket's camera zoom button on every device. Tapping it cycles " +
        "through 0.5x, 1x, 2x, 3x and 5x (limited to the zoom range your camera " +
        "reports), wrapping back to the first ratio after the highest; " +
        "pinch-to-zoom still works continuously.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketCameraZoomClampPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // Insert before the final return-void: 2.4.1 appends a cold
        // null-check branch after it that overwrites p0 with a String, so
        // the old "before the last instruction" index would land there.
        val onCreate = LocketMainActivityOnCreateFingerprint.matchSingle().method
        val returnIndex = onCreate.implementation!!.instructions
            .indexOfLast { it.opcode == Opcode.RETURN_VOID }
        onCreate.addInstruction(
            returnIndex,
            "invoke-static {p0}, $ZOOM_PICKER->install(Landroid/app/Activity;)V"
        )

        // p0 is the visibility flag, p3 the (remembered) content lambda:
        // the extension only reacts to the flash button's content.
        LocketCameraControlVisibilityFingerprint.matchSingle().method.apply {
            addInstruction(
                0,
                "invoke-static {p0, p3}, $CAMERA_CONTROLS->onCameraControlVisibility(ZLjava/lang/Object;)V"
            )
        }

        // Replace the stock toggle button with the cycling button above.
        LocketZoomButtonFingerprint.matchSingle().method.apply {
            addInstruction(0, "return-void")
        }
    }
}
