package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val FLASHLIGHT =
    "Lme/toidicakhia/extension/locket/camera/LocketFlashlight;"

/**
 * LED torch toggle for the camera screen (switch in Locket Extra, off
 * by default): lights the back-camera torch while the camera controls
 * are visible, and turns it off on pause. Uses the platform
 * CameraManager torch mode, so it also lights while Locket previews.
 *
 * Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
 */
@Suppress("unused")
val locketFlashlightPatch = bytecodePatch(
    name = "Flashlight toggle",
    description = "Keeps the LED torch on while the camera is open. " +
        "Controlled by a Locket Extra switch (off by default).",
    default = false
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markFlashlightPatchApplied()V")
        }

        LocketMainActivityOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {p0}, $FLASHLIGHT->apply(Landroid/app/Activity;)V")
        }
    }
}
