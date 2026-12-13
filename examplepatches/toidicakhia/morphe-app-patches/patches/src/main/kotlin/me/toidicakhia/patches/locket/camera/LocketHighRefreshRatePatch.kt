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
private const val HIGH_REFRESH = "Lme/toidicakhia/extension/locket/camera/LocketHighRefreshRate;"

/**
 * `MainActivity` owns the window the camera preview renders into. Preferring
 * the display's highest-refresh-rate mode during `onCreate` (gated by the
 * Locket Extra switch) keeps preview and scrolling at the panel's maximum
 * rate instead of the system default.
 */
@Suppress("unused")
val locketHighRefreshRatePatch = bytecodePatch(
    name = "High refresh rate (120Hz)",
    description = "Uses the highest display refresh rate while Locket is open. A Locket Extra switch controls it.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markHighRefreshRatePatchApplied()V")
        }
        LocketMainActivityOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {p0}, $HIGH_REFRESH->apply(Landroid/app/Activity;)V")
        }
    }
}
