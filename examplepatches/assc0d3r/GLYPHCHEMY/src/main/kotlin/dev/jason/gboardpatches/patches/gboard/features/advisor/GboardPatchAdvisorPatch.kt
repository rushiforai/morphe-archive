package dev.jason.gboardpatches.patches.gboard.features.advisor

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesSettingsPatch
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

/**
 * Publishes the in-settings advisor.
 *
 * <p>The advisor is diagnostics-only: it reads feature markers and this extension's own
 * preferences when its page is opened. It installs no Gboard bytecode hooks.</p>
 */
@Suppress("unused")
val gboardPatchAdvisorPatch = resourcePatch(
    name = "Patch Conflict & Synergy Advisor",
    description = "Adds an in-settings diagnostics page that reports missing companion patches, "
        + "conflicting settings, overlapping gestures, and recommended pairings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardPatchAdvisorFeatureMarkerPatch,
    )
}
