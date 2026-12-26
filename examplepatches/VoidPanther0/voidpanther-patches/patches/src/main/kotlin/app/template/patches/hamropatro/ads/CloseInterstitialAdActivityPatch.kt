package app.template.patches.hamropatro.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_HAMRO_PATRO

@Suppress("unused")
val closeInterstitialAdActivityPatch = patch(
    name = "Close interstitial ad activity",
    description = "Finishes the interstitial ad activity as soon as it starts, using its own " +
        "null-creative exit path. Interstitials that grant a reward will not grant it.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HAMRO_PATRO)

    execute {
        InterstitialAdOnCreateFingerprint.let { fingerprint ->
            val superCallIndex = fingerprint.instructionMatches.first().index
            fingerprint.method.addInstructions(
                superCallIndex + 1,
                """
                    invoke-virtual { p0 }, Landroid/app/Activity;->finish()V
                    return-void
                """,
            )
        }
    }
}
