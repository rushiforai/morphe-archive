package app.template.patches.mlbb.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_MOBILE_LEGENDS

@Suppress("unused")
val mlbbPatchSettingsPatch = patch(
    name = "In-game patch settings",
    description = "Adds an in-game button that opens switches for the client-side patches.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MOBILE_LEGENDS)
    extendWith("mlbb-patch-settings.mpe")

    execute {
        // Add the button after super.onResume, so the activity window exists.
        val insertIndex = MlbbActivityResumeFingerprint.instructionMatches.first().index + 1
        MlbbActivityResumeFingerprint.method.addInstructions(
            insertIndex,
            "invoke-static { p0 }, Lapp/morphe/extension/mlbb/MlbbPatchSettings;->attach(Landroid/app/Activity;)V",
        )
    }
}
