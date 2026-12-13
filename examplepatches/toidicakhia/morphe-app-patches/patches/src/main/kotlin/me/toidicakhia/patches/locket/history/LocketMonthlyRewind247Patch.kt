package me.toidicakhia.patches.locket.history

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

/**
 * Keeps the Monthly Rewind recap window available throughout the month. Native
 * 2.2.3 reads `widget_rewind_monthly_schedule` through its `RewindSchedule`
 * codec. Server availability still applies. Applies after restart.
 *
 * Adapted from RyuuseiAkira/locket-patches.
 */
@Suppress("unused")
val locketMonthlyRewind247Patch = bytecodePatch(
    name = "Monthly Rewind 24/7",
    description = "Keeps the Monthly Rewind recap window available throughout the month. " +
        "Server availability still applies. Applies after restart.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.HISTORY)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markMonthlyRewindPatchApplied()V")
        }
    }
}
