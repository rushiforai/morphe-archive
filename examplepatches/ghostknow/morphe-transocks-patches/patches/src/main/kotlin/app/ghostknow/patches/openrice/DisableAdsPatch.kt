package app.ghostknow.patches.openrice

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.ghostknow.patches.shared.Constants.COMPATIBILITY_OPENRICE

/**
 * Disable all ads in OpenRice.
 *
 * The app has no client-side ad switch: every ad decision is made by the ad manager
 * itself, so the patch neutralizes the three loader entry points instead:
 *
 *  1. GoogleAdsManager.showInterstitial() — every full-screen ad request (the splash
 *     ad on app start and the in-app interstitials) goes through this method, which
 *     loads a TradPlus TPInterstitial or falls back to a DFP AdManagerInterstitialAd.
 *     Early returning blocks both paths, so no full-screen ad is ever loaded or shown.
 *
 *  2. AdsManager.loadBanner() (chr_) — the base banner dispatcher called by the
 *     in-feed ADListItem row and the search/reel adapters. Early returning leaves the
 *     ad row's container empty; the ad_row layout is wrap_content, so the row
 *     collapses to zero height and no gap remains in the list.
 *
 *  3. GoogleAdsManager.loadBanner() (chz_) — the concrete TradPlus/DFP banner loader
 *     that chr_ delegates to. Stubbed as well so any direct chz_ caller is covered.
 *
 * With all three stubbed, the TradPlus mediation and the Google DFP/Ad Manager
 * requests never fire, and no ad view is ever attached to the UI.
 *
 * Note: this only removes ads; it does not touch the app's own promoted/branded
 * content (e.g. restaurant listings marked as business partners), which comes from
 * the server.
 */
@Suppress("unused")
val disableAdsPatch = patch(
    name = "Disable ads",
    description = "Removes all ads by disabling the full-screen and in-feed ad loaders.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_OPENRICE)

    execute {
        // Full-screen ads: splash + interstitials (TradPlus, DFP fallback).
        ShowInterstitialFingerprint.method.returnEarly()

        // In-feed banner dispatch: the ADListItem row and search/reel adapters.
        AdsManagerLoadBannerFingerprint.method.returnEarly()

        // Concrete banner loader (TradPlus TPBanner / DFP AdManagerAdView).
        LoadBannerFingerprint.method.returnEarly()
    }
}
