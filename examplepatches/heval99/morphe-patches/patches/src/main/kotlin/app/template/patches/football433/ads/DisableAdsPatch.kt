package app.template.patches.football433.ads

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_FOOTBALL433
import app.template.patches.shared.misc.ads.failGmaSdkLoads

/**
 * The 433 Flutter app shows AdMob / Ad Manager ads only through the google_mobile_ads plugin:
 * Dart asks the plugin to load banners, Ad Manager banners and rewarded interstitials (the only
 * load* channel methods left in this build's Dart code; no native ad, so AdLoader is never used).
 * Since 2.3.674 R8 inlines most of the plugin's per-ad load bodies into its method-channel
 * handler, so the patch hooks the Google Mobile Ads SDK's public load entry points instead: each
 * load reports a NO_FILL failure through the load's own callback (the plugin's banner AdListener
 * or rewarded-interstitial load callback), the plugin forwards it to Dart, and the Dart widgets
 * take their own "ad failed" path. No GMA or mediation (Liftoff / Vungle) ad request is made.
 * Rewarded ads fail to load like every other ad. MobileAds.initialize is left alone (rule 9).
 */
@Suppress("unused")
val disableAdsPatch = bytecodePatch(
    name = "Disable ads",
    description = "Removes all ads.",
) {
    compatibleWith(COMPATIBILITY_FOOTBALL433)

    execute {
        // Every GMA SDK load reports NO_FILL to its callback (shared/misc/ads/GmaSdkLoads.kt).
        failGmaSdkLoads()
    }
}
