package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val VOLUME_ZOOM =
    "Lme/toidicakhia/extension/locket/camera/LocketVolumeZoom;"

/**
 * Makes the volume keys step through zoom stops while the camera
 * controls are visible (switch in Locket Extra, off by default);
 * outside the camera they keep controlling media volume.
 *
 * Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
 */
@Suppress("unused")
val locketVolumeZoomPatch = bytecodePatch(
    name = "Volume key zoom",
    description = "Volume up/down step through zoom stops while the camera is open. " +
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
            addInstruction(1, "invoke-static {}, $SETTINGS->markVolumeZoomPatchApplied()V")
        }

        LocketMainActivityOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {p0}, $VOLUME_ZOOM->apply(Landroid/app/Activity;)V")
        }
    }
}
