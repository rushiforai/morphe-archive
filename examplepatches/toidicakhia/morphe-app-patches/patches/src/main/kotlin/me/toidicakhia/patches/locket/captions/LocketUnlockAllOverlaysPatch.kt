package me.toidicakhia.patches.locket.captions

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

/**
 * Enables every caption overlay kind (polls, weather, location, review,
 * streak, star sign and more) by publishing the full
 * `android_overlay_items_enabled` list. Applies after restart.
 *
 * Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
 */
@Suppress("unused")
val locketUnlockAllOverlaysPatch = bytecodePatch(
    name = "Unlock all caption overlays",
    description = "Enables every caption overlay kind (polls, weather, location, " +
        "review, streak, star sign and more). Applies after restart.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAPTIONS)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markUnlockAllOverlaysPatchApplied()V")
        }
    }
}
