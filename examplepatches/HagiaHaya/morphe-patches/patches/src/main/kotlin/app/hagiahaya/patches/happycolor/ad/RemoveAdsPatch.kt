package app.hagiahaya.patches.happycolor.ad

import app.hagiahaya.patches.shared.Constants.COMPATIBILITY_HAPPY_COLOR
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

/**
 * Every ad the game shows (banner, interstitial, app-open) is loaded through AppLovin MAX, so the
 * loads are skipped: no ad is ever fetched, the banner slot stays empty, and an interstitial that
 * never loads never becomes ready, so the InterstitialReadyState gate of the game never shows it.
 * The SDK still initializes and the other calls of the plugin behave normally, which avoids the
 * error and retry paths an SDK that does not initialize causes.
 *
 * Rewarded ads are opt-in (watch an ad, earn hints) rather than interruptions, so they keep working.
 * The Dart side reserves the height of the banner from its own layout, so a blank strip can remain
 * where the banner was. The paid "No Ads" product of the game and its purchase state are not touched.
 */
@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Stops banner, interstitial and app-open ads from loading (AppLovin MAX). Rewarded ads for hints are left working.",
    default = true
) {
    compatibleWith(COMPATIBILITY_HAPPY_COLOR)

    execute {
        listOf(
            MaxAdViewLoadFingerprint,
            MaxInterstitialLoadFingerprint,
            MaxAppOpenLoadFingerprint,
        ).forEach { it.method.returnEarly() }
    }
}
