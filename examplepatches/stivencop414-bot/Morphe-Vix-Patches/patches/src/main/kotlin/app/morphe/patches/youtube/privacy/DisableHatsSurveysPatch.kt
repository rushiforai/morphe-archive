package app.morphe.patches.youtube.privacy

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.keepViewHidden

@Suppress("unused")
val disableHatsSurveysPatch = patch(
    name = "Disable HATS surveys",
    description = "Hides Google HATS (Human Ads Testing System) survey prompts (`HatsSurvey`, `HatsContainer`, " +
        "`HatsHorizontalSurvey`).",
    default = true,
) {
    category("Privacy")
    compatibleWith(*AppCompatibilities.youtube())

    execute {
        HatsSurveyCtorFingerprint.classDef.keepViewHidden()
        HatsContainerCtorFingerprint.classDef.keepViewHidden()
        HatsHorizontalSurveyCtorFingerprint.classDef.keepViewHidden()
    }
}