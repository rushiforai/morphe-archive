package io.github.slyakotdev.patches.childgrowthtracker.misc

import app.morphe.patcher.patch.patch
import io.github.slyakotdev.patches.childgrowthtracker.shared.Constants.COMPATIBILITY_CHILD_GROWTH_TRACKER
import io.github.slyakotdev.patches.childgrowthtracker.shared.overrideBooleanPreferences

@Suppress("unused")
val skipReviewPromptPatch = patch(
    name = "Skip review prompt",
    description = "Never asks how you like the app or to rate it on Google Play.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CHILD_GROWTH_TRACKER)

    dependsOn(installValidationBypassPatch)

    execute {
        overrideBooleanPreferences(true, "asked_for_review")
    }
}
