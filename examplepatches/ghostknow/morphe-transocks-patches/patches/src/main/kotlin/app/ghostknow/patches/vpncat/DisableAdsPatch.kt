package app.ghostknow.patches.vpncat

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.ghostknow.patches.shared.Constants.COMPATIBILITY_VPNCATMASTER

/**
 * Disable all ads.
 *
 * `RemoteAdsConfig.getStopAds()Z` is the single ad-free switch: every ad
 * surface honours it (`initialize()` early-returns so nothing loads,
 * `createBannerAdView` returns an empty view, `showInterstitial` and
 * `showAppOpenAd` short-circuit while still invoking their callbacks).
 * Its value normally comes from the remote config
 * (`https://appshost.us/ubddss/catmaster.json`, field `stopAds`), which the
 * publisher controls.
 *
 * Forcing it to `true` makes the app behave like an ad-free premium member
 * regardless of the remote config.
 */
@Suppress("unused")
val disableAdsPatch = patch(
    name = "Disable ads",
    description = "Forces the ad-free switch to true so no banner, interstitial, app-open or native ads load, regardless of remote config.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VPNCATMASTER)
    execute {
        GetStopAdsFingerprint.method.addInstructions(
            0,
            """
            const/4 v0, 0x1
            return v0
            """.trimIndent(),
        )
    }
}
