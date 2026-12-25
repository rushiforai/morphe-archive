package app.purepatches.pure.prompts

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.purepatches.pure.settings.patchesSettingsPatch
import app.purepatches.pure.shared.Constants.COMPATIBILITY_PURE
import app.purepatches.pure.shared.PREFS_CLASS

internal object RatingCriteriaFingerprint : Fingerprint(
    definingClass = "Lapp/pure/core/rateApp/RateAppCriteriaChecker\$execute\$2;",
    name = "invokeSuspend"
)

@Suppress("unused")
val disableRatingPromptPatch = patch(
    name = "Disable rating prompt",
    description = "Stops the app from asking you to rate it.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PURE)

    dependsOn(patchesSettingsPatch)

    execute {
        RatingCriteriaFingerprint.method.addInstructions(
            0,
            """
                invoke-static { }, $PREFS_CLASS->rating()Z
                move-result t0
                if-eqz t0, :vs_off
                const/4 v0, 0x0
                return-object v0
                :vs_off
            """
        )
    }
}
