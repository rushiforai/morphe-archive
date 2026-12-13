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
private const val BRIGHTNESS_BOOST = "Lme/toidicakhia/extension/locket/camera/LocketBrightnessBoost;"

/**
 * `MainActivity` owns the window the camera preview renders into. Raising that
 * window's brightness to full during `onCreate` (gated by the Locket Extra
 * switch) acts as a fill light for selfies and helps with QR scanning,
 * without changing the system brightness setting.
 */
@Suppress("unused")
val locketCameraBrightnessBoostPatch = bytecodePatch(
    name = "Camera brightness boost",
    description = "Raises screen brightness to full while Locket is open (selfie fill-light / QR helper). A Locket Extra switch controls it.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markCameraBrightnessBoostPatchApplied()V")
        }
        LocketMainActivityOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {p0}, $BRIGHTNESS_BOOST->apply(Landroid/app/Activity;)V")
        }
    }
}
