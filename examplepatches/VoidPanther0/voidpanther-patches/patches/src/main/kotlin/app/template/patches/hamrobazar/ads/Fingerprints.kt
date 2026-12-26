package app.template.patches.hamrobazar.ads

import app.morphe.patcher.Fingerprint

/*
 * RoadblockAdScreen.y(int, p62) is the Compose render method for the roadblock ad screen.
 * Returning early prevents the ad UI from rendering.
 */
object RoadblockAdScreenRenderFingerprint : Fingerprint(
    definingClass = "Lcom/f1soft/hamrobazar/feature/home/views/ads/RoadblockAdScreen;",
    returnType = "V",
    parameters = listOf("I", "L"),
)

/*
 * HomeState.toString() exposes ad list fields. The constructor stores these lists and the
 * ad-loading flag, so forcing them to empty/false disables client-side ad rendering.
 */
object HomeStateAdsFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf(", homeBannerAds=", ", roadblockAds=", ", inBetweenAds="),
)
