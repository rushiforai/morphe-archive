package app.hagiahaya.patches.happycolor.ad

import app.morphe.patcher.Fingerprint

// The game is a Flutter title whose ads run through AppLovin MAX (Dart strings in libapp.so:
// "applovin_max_sdk"). The public classes of the MAX SDK keep their names under R8, so their
// loadAd() methods are found by name. MaxRewardedAd.loadAd() is not patched: rewarded ads are the
// opt-in way to earn hints and stay functional.

/**
 * Banner load. Skipping it leaves the banner slot empty.
 */
internal object MaxAdViewLoadFingerprint : Fingerprint(
    definingClass = "Lcom/applovin/mediation/ads/MaxAdView;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf(),
)

/**
 * Interstitial load. An interstitial that is never loaded is never ready, so it is never shown.
 */
internal object MaxInterstitialLoadFingerprint : Fingerprint(
    definingClass = "Lcom/applovin/mediation/ads/MaxInterstitialAd;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf(),
)

/**
 * App-open ad load.
 */
internal object MaxAppOpenLoadFingerprint : Fingerprint(
    definingClass = "Lcom/applovin/mediation/ads/MaxAppOpenAd;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf(),
)
