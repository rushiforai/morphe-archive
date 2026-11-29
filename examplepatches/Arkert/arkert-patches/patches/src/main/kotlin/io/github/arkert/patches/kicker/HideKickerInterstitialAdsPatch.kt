package io.github.arkert.patches.kicker

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch

// The app-specific Google ad manager (not the Google Ads SDK) requests
// a GAM/Prebid interstitial here.
private object InterstitialRequestFingerprint : Fingerprint(
    definingClass = "Lcom/tickaroo/kicker/google/ad/KGoogleAdManager;",
    name = "J",
    isStatic = false,
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/util/Map;"
    )
)

// Shows the previously loaded interstitial on an Activity.
private object InterstitialDisplayFingerprint : Fingerprint(
    definingClass = "Lcom/tickaroo/kicker/google/ad/KGoogleAdManager;",
    name = "L",
    isStatic = false,
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;")
)

@Suppress("unused")
val hideKickerInterstitialAdsPatch = patch(
    name = "Hide Kicker Interstitial Ads",
    description = "Prevents kicker interstitials from loading and interrupting navigation.",
    default = true
) {
    compatibleWith(kickerCompatibility)

    execute {
        InterstitialRequestFingerprint.method.addInstruction(0, "return-void")
        InterstitialDisplayFingerprint.method.addInstruction(0, "return-void")
    }
}
