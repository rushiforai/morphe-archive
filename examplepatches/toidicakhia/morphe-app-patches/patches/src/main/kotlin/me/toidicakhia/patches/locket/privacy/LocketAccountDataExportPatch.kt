package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

/**
 * Enables Locket's built-in account data export in Privacy settings. Native
 * 2.4.1 gates this feature with `android_user_data_export_enabled`.
 * Applies after restart.
 *
 * Adapted from RyuuseiAkira/locket-patches.
 */
@Suppress("unused")
val locketAccountDataExportPatch = bytecodePatch(
    name = "Account data export",
    description = "Enables Locket's built-in account data export in Privacy settings. " +
        "Applies after restart.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markAccountDataExportPatchApplied()V")
        }
    }
}
