package me.toidicakhia.patches.locket.friends

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

/**
 * Refreshes friends and profiles much sooner (1 hour / 1 day instead of
 * the stock 1-day / 7-day cache thresholds) by publishing
 * `android_friends_cache_threshold_ms` and
 * `android_profile_cache_max_stale_ms`. Applies after restart.
 *
 * Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
 */
@Suppress("unused")
val locketFresherCachePatch = bytecodePatch(
    name = "Fresher friend & profile cache",
    description = "Refreshes friends and profiles in 1 hour instead of 1-7 days. " +
        "Applies after restart.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.FRIENDS)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markFresherCachePatchApplied()V")
        }
    }
}
