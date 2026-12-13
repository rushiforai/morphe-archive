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
private const val KEEP_AWAKE = "Lme/toidicakhia/extension/locket/camera/LocketKeepAwake;"

/**
 * `MainActivity` owns the window the camera preview renders into. Asking it to keep the
 * screen on during `onCreate` (gated by the Locket Extra switch in the extension) stops
 * the display sleeping while framing a shot, without changing any system setting.
 */
@Suppress("unused")
val locketKeepScreenAwakePatch = bytecodePatch(
    name = "Keep screen awake",
    description = "Keeps the screen on while Locket is open. A Locket Extra switch can turn it off.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markKeepScreenAwakePatchApplied()V")
        }
        LocketMainActivityOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {p0}, $KEEP_AWAKE->apply(Landroid/app/Activity;)V")
        }
    }
}
