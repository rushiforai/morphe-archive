package app.rimixyz.patches.thecatapult2

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_THECATAPULT2
import app.rimixyz.patches.shared.verifyTarget

/**
 * Grants the local effect of the paid `buy_noads` product by blocking the Java
 * bridge of the MAX plugin. The IL2CPP `status_noads` flag is the local gate;
 * the four static methods below are the stable point where interstitial and
 * banner creation, loading, and display cross into DEX.
 *
 * Do not touch `loadRewardedAd`/`showRewardedAd`: rewarded ads are opt-in and
 * remain available on paid accounts as well.
 */
@Suppress("unused")
val removeAdsInTheCatapult2Patch = patch(
    name = "Remove ads",
    description = "Removes interstitial and banner ads, granting the local effect of the paid remove-ads purchase. Rewarded ads are untouched.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_THECATAPULT2)

    execute {
        verifyTarget(COMPATIBILITY_THECATAPULT2)

        LoadInterstitialFingerprint.method.returnEarly()
        ShowInterstitialFingerprint.method.returnEarly()
        LoadBannerFingerprint.method.returnEarly()
        ShowBannerFingerprint.method.returnEarly()
    }
}
