package app.diegiwg.patches.original2048.ad

import app.diegiwg.patches.original2048.shared.InterstitialLoadFingerprint
import app.diegiwg.patches.original2048.shared.InterstitialShowFingerprint
import app.diegiwg.patches.original2048.shared.MainActivityOnCreateFingerprint
import app.diegiwg.patches.original2048.shared.Constants.COMPATIBILITY_ORIGINAL2048
import app.diegiwg.patches.original2048.shared.MAIN_ACTIVITY_CLASS
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.findInstructionIndicesReversedOrThrow
import app.morphe.patcher.util.returnEarly

private const val MOBILE_ADS_INITIALIZE =
    "Lcom/google/android/gms/ads/MobileAds;->initialize(Landroid/content/Context;Lcom/google/android/gms/ads/initialization/OnInitializationCompleteListener;)V"

val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes banner ads, interstitial ads and the remove-ads upsell.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ORIGINAL2048)

    execute {
        MainActivityOnCreateFingerprint.method.apply {
            // Mark the app as purchased (L0 = Boolean.TRUE). The app uses this flag everywhere to
            // skip creating the banner AdView, to hide the remove-ads button and to block ads.
            addInstructions(
                0,
                """
                    sget-object t0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                    iput-object t0, p0, $MAIN_ACTIVITY_CLASS->L0:Ljava/lang/Boolean;
                """,
            )

            // Do not initialize the Mobile Ads SDK.
            findInstructionIndicesReversedOrThrow(
                methodCall(smali = MOBILE_ADS_INITIALIZE),
            ).forEach { index ->
                removeInstruction(index)
            }
        }

        // Do not load or show interstitial ads.
        InterstitialLoadFingerprint.method.returnEarly()
        InterstitialShowFingerprint.method.returnEarly(false)
    }
}
