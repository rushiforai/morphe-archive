package app.stayfree.patches.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.stayfree.patches.shared.Constants.COMPATIBILITY_STAYFREE
import app.stayfree.patches.shared.resource.restoreServiceFilesPatch

@Suppress("unused")
val removeDemographicPromptPatch = bytecodePatch(
    name = "Remove Tell us about yourself",
    description = "Never shows the \"Tell us about yourself\" screen (gender, social media fan, " +
        "student, gamer, …) that asks for demographic information.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_STAYFREE)
    dependsOn(restoreServiceFilesPatch)

    execute {
        // Return the launcher's own "already answered" result: the caller then moves on to the
        // next prompt instead of starting DemographicInformationActivity.
        DemographicPromptLauncherFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )
    }
}
