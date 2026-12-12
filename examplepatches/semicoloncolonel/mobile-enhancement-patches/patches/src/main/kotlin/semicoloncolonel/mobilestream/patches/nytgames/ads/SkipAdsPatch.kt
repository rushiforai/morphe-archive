package semicoloncolonel.mobilestream.patches.nytgames.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import semicoloncolonel.mobilestream.patches.nytgames.shared.Constants

// NYT Games 6.51.0 shares the news app's ad library. Every ad slot (the
// banners, the sponsor logo on puzzle pages, and the full-screen ad before a
// game) asks the ad repository (AdRepositoryImpl) for its ad. Before any ad
// request, the repository reads the app's own kill switch, the Statsig
// parameter android_ads_enabled. When it is off, the repository stores the
// app's EmptyAd state for that slot, which every slot shows as nothing, and
// the full-screen ad is skipped. This patch turns that parameter off.
internal object AdsEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/nytimes/games/integrations/statsig/StatsigAdsParameterStore;",
    name = "getAdsEnable",
    returnType = "Z",
    parameters = listOf(),
)

@Suppress("unused")
val skipAdsPatch = bytecodePatch(
    name = "Skip ads",
    description = "Removes the banner, sponsor, and full-screen ads.",
) {
    category("Ads")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        AdsEnabledFingerprint.method.returnEarly(false)
    }
}
