package semicoloncolonel.mobilestream.patches.bumble.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.bumble.shared.Constants

// ─────────────────────────────────────────────────────────────────────────────
// Remove ads (OPT-IN, default OFF).
//
// Bumble's free tier serves Google Ad Manager display ads — native cards in the
// encounters feed, banners, and full-screen interstitials — loaded through the
// GMS Ads SDK (AdLoader / AdManagerAdView / AdManagerInterstitialAd), driven by
// Bumble's own obfuscated loaders (com.bumble2.ads / com.bmbl.b4f.ads). We
// neutralize the SDK load entry points so every request resolves as no-fill, a
// state the feed already handles gracefully (it simply shows no ad card).
//
// IN SCOPE: this removes third-party DISPLAY ads only. It unlocks NO paid
// feature. Rewarded ads (RewardedAd / RewardedInterstitialAd) are a separate SDK
// surface and are intentionally left untouched; Bumble 5.495.0 does not wire a
// rewarded reward mechanic in its own code, so there is no "watch-ad-for-reward"
// path to affect. "Interstitial" here is the display AdManagerInterstitialAd
// (a free-tier ad), NOT a rewarded ad and NOT a paywall.
//
// FEASIBILITY CAVEAT: unverified on device (see dating-apps-teardown-deep-dive.md
// — integrity/ban risk gates all of this). Do not ship untested; confirm the
// feed renders cleanly with no empty ad slots on a throwaway account first.
// ─────────────────────────────────────────────────────────────────────────────

@Suppress("unused")
val removeAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Removes banner, native, and interstitial display ads.",
    default = false,
) {
    category("Ads")
    compatibleWith(Constants.COMPATIBILITY, Constants.BFF_COMPATIBILITY)

    execute {
        listOf(
            AdLoaderLoadAdFingerprint,
            AdLoaderLoadAdManagerFingerprint,
            AdLoaderLoadAdsFingerprint,
            AdManagerAdViewLoadAdFingerprint,
            AdManagerInterstitialLoadFingerprint,
        ).forEach { it.methodOrNull?.addInstructions(0, "return-void") }
    }
}
