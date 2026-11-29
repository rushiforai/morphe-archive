package io.github.arkert.patches.comunio

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch

/**
 * Comunio 1.12.86: ActivityComunio.E(int, boolean) loads three interstitial providers.
 * The existing Hide Fullscreen Ads patch blocks their display; this patch avoids
 * fetching those advertisements in the first place.
 *
 * This deliberately does not disable ad-SDK initialization, which is shared with
 * consent management and other application flows.
 */
private object InterstitialPrefetchFingerprint : Fingerprint(
    definingClass = "Lde/herrenabend_sport_verein/comuniodroid/ActivityComunio;",
    name = "E",
    isStatic = false,
    returnType = "V",
    parameters = listOf("I", "Z"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/google/android/gms/ads/interstitial/InterstitialAd;",
            name = "load",
            returnType = "V"
        ),
        methodCall(
            definingClass = "Lorg/prebid/mobile/AdUnit;",
            name = "a",
            returnType = "V"
        ),
        methodCall(
            definingClass = "Lcom/google/android/gms/ads/admanager/AdManagerInterstitialAd;",
            name = "load",
            returnType = "V"
        ),
        methodCall(
            definingClass = "Lcom/ogury/ad/OguryInterstitialAd;",
            name = "load",
            returnType = "V"
        )
    )
)

@Suppress("unused")
val disableInterstitialPrefetchPatch = patch(
    name = "Disable Interstitial Prefetch",
    description = "Prevents Comunio from preloading AdMob, Ad Manager/Prebid and Ogury fullscreen ads.",
    default = true
) {
    compatibleWith(comunioCompatibility)

    execute {
        val matches = InterstitialPrefetchFingerprint.instructionMatches
        val method = InterstitialPrefetchFingerprint.method

        // All four calls return void. Replace only the calls, not their
        // enclosing Activity method; index order remains stable.
        matches.sortedByDescending { it.index }.forEach { match ->
            method.replaceInstruction(match.index, "nop")
        }
    }
}
