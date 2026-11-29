package io.github.arkert.patches.comunio

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch

// Comunio 1.12.86: this application method displays previously loaded
// AdMob, Ad Manager or Ogury interstitials. Do not patch SDK classes globally.
private object FullscreenAdDisplayFingerprint : Fingerprint(
    definingClass = "Lde/herrenabend_sport_verein/comuniodroid/ComdroidApplication;",
    name = "f",
    isStatic = false,
    returnType = "V",
    parameters = listOf(
        "Lde/herrenabend_sport_verein/comuniodroid/ActivityComunio;"
    ),
    strings = listOf("ShowInterstitial")
)

@Suppress("unused")
val hideFullscreenAdsPatch = patch(
    name = "Hide Fullscreen Ads",
    description = "Prevents interstitial ads from interrupting Comunio.",
    default = true
) {
    compatibleWith(comunioCompatibility)

    execute {
        FullscreenAdDisplayFingerprint.method.addInstruction(0, "return-void")
    }
}
