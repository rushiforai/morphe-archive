package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

/**
 * The native camera config carries a shutter-sound mode (`on`, `off` or
 * `regional`). The Extra helper forces it to `off` in the resolved camera
 * settings, silencing the click on every capture including regions where
 * Android forces it (for example Japan and Korea).
 */
@Suppress("unused")
val locketSilentShutterPatch = bytecodePatch(
    name = "Force-silent shutter",
    description = "Silences the camera shutter sound, including regions where Android " +
        "forces the click (for example Japan and Korea).",
    default = false
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketCameraSettingsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markSilentShutterPatchApplied()V")
        }
    }
}
