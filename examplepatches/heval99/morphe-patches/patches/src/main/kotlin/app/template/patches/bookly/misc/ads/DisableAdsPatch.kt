package app.template.patches.bookly.misc.ads

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_BOOKLY
import app.template.patches.shared.misc.ads.GMA_LOAD_HOOKS
import app.template.patches.shared.misc.ads.neuterAdHooks

// Bookly calls Google Mobile Ads itself: GoogleAdsHelper loads and shows an interstitial and
// RewardedAdsHelper a rewarded video (bonus diamonds in the store and the end-of-session dialogs).
// AppLovin and Meta Audience Network are only bundled as GMA mediation adapters, so nothing loads
// outside GMA. MobileAds.initialize is left alone (it is called from an R8-merged lambda, and the
// app reads no other MobileAds static).
@Suppress("unused")
val disableAdsPatch = bytecodePatch(
    name = "Disable ads",
    description = "Removes all ads. Rewarded videos no longer give rewards."
) {
    compatibleWith(COMPATIBILITY_BOOKLY)

    execute {
        // Every GMA load entry point returns at once (SDK class and method names, every overload).
        // No load callback ever fires: the interstitial helper keeps its "loading" flag and never
        // shows, and a "watch an ad" action gets the app's own "no ad available" answer.
        neuterAdHooks(GMA_LOAD_HOOKS)
    }
}
