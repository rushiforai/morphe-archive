package app.hagiahaya.patches.pixelart.ad

import app.hagiahaya.patches.shared.Constants.COMPATIBILITY_PIXEL_ART
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

/**
 * Every ad the game shows (banner, interstitial, cross-promo, app-open) is requested through
 * Easybrain's Unity bridge class AdsPlugin, which in turn drives the mediation stack that fans
 * out to AdMob, AppLovin, Unity Ads, Chartboost, Mintegral, Pangle, Vungle and a dozen other
 * networks. The game's C# code calls those bridge methods by name, so returning early from
 * ShowInterstitial and ShowBanner blocks every ad network in one place: the mediation stack
 * never gets asked for an ad and nothing is rendered.
 *
 * Rewarded ads are opt-in (the game shows a "Watch an ad to earn hints" button). They are left
 * working so users can keep earning free hints the way the game intends.
 *
 * The underlying Easybrain SDK and its networks still initialize normally, so error-and-retry
 * paths that an un-initialized SDK would trigger never fire.
 */
@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Stops banner, interstitial and app-open ads (Easybrain mediation). " +
        "Rewarded ads for earning hints are left working.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PIXEL_ART)

    execute {
        // Banner show methods return void so they take no argument. The interstitial method
        // returns a boolean so false has to be passed explicitly (returnEarly() without a
        // value only works on V methods).
        ShowInterstitialFingerprint.method.returnEarly(false)
        ShowBannerFingerprint.method.returnEarly()
        ShowBannerWithPaddingFingerprint.method.returnEarly()
    }
}
