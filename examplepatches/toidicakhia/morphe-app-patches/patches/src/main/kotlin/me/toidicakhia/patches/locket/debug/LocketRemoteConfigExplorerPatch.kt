package me.toidicakhia.patches.locket.debug

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

/**
 * Adds a Remote Config viewer to Locket Extra (Debug section) showing
 * the latest native feature-configuration snapshot the app built,
 * including Extra overrides. Read-only; values are truncated for
 * display. Garbage-collected snapshot is refreshed on each rebuild.
 *
 * Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
 */
@Suppress("unused")
val locketRemoteConfigExplorerPatch = bytecodePatch(
    name = "Remote Config explorer",
    description = "Shows the captured native feature-configuration (Remote Config) " +
        "snapshot inside Locket Extra, including Extra overrides.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.DEBUG)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(
                1,
                "invoke-static {}, $SETTINGS->markRemoteConfigExplorerPatchApplied()V"
            )
        }
    }
}
