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
private const val DISABLE_HAPTICS = "Lme/toidicakhia/extension/locket/camera/LocketDisableHaptics;"

/**
 * `MainActivity` owns the decor view every screen is attached to. Turning off
 * haptic feedback on it during `onCreate` (gated by the Locket Extra switch)
 * stops vibration feedback from taps and gestures without touching the
 * system-wide haptics setting.
 */
@Suppress("unused")
val locketDisableHapticsPatch = bytecodePatch(
    name = "Disable haptic feedback",
    description = "Turns off vibration feedback on taps and gestures in Locket. A Locket Extra switch controls it.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markDisableHapticsPatchApplied()V")
        }
        LocketMainActivityOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {p0}, $DISABLE_HAPTICS->apply(Landroid/app/Activity;)V")
        }
    }
}
