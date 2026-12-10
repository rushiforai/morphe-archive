package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val MICROPHONE = "Lme/toidicakhia/extension/locket/camera/LocketMicrophone;"
private const val CAMERA_CONTROLS =
    "Lme/toidicakhia/extension/locket/camera/LocketCameraControls;"

/**
 * Adds a mic button embedded in the camera preview (top-right corner,
 * mirroring the flash button). Tap it to record the next video with or
 * without sound; the state is kept in the Locket Extra preference and the
 * microphone permission is requested when audio is enabled. The button
 * only shows in video mode and hides and shows together with Locket's
 * camera controls by mirroring the flash button's AnimatedVisibility
 * state (`zj1.a`) and the capture UI's video-mode flag.
 *
 * <p>Depends on the Record video patch, which provides the video mode and
 * the permission prompt.
 */
@Suppress("unused")
val locketMicrophoneTogglePatch = bytecodePatch(
    name = "Microphone toggle",
    description = "Adds a mic button to the top-right of Locket's camera preview in video " +
        "mode. Tap it to record the next video with or without sound.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketRecordVideoPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainActivityOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(
                implementation!!.instructions.size - 1,
                "invoke-static {p0}, $MICROPHONE->installButton(Landroid/app/Activity;)V"
            )
        }

        // p0 is the visibility flag, p3 the (remembered) content lambda:
        // the extension only reacts to the flash button's content.
        LocketCameraControlVisibilityFingerprint.matchSingle().method.apply {
            addInstruction(
                0,
                "invoke-static {p0, p3}, $CAMERA_CONTROLS->onCameraControlVisibility(ZLjava/lang/Object;)V"
            )
        }
    }
}
