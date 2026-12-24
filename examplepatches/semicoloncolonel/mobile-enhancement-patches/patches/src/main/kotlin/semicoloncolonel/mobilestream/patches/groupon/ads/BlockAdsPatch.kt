package semicoloncolonel.mobilestream.patches.groupon.ads

import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.resourcePatch
import semicoloncolonel.mobilestream.patches.groupon.shared.Constants
import semicoloncolonel.mobilestream.patches.groupon.shared.requireNativeLibsPatch
import semicoloncolonel.mobilestream.patches.shared.misc.HERMES_BUNDLE
import semicoloncolonel.mobilestream.patches.shared.misc.HermesBundle
import semicoloncolonel.mobilestream.patches.shared.misc.disableExpoUpdatesPatch

// ─────────────────────────────────────────────────────────────────────────────
// Block ads.
//
// Groupon 26.20.1 is an Expo / React Native app whose screens are Hermes
// bytecode (version 96) in assets/index.android.bundle. Its ads come from
// Google Ad Manager through the react-native-google-mobile-ads library. The
// visible ad surfaces are drawn by these components, each of which now renders
// nothing, so no ad space is drawn:
//
//   GamAdBanner    Groupon's own banner, the one it inserts into the home and
//                  browse feeds (insertGamAdBanners / isGamAdRow).
//   BannerAd       the library's banner component.
//   GAMBannerAd    the library's Ad Manager banner component.
//   NativeAdView   the library's native-ad container.
//
// Not touched: the full-screen interstitial and app-open ads, which the
// library shows imperatively through its hooks rather than as rendered
// components, so they are left for an on-device check.
//
// Expo updates are turned off so that the patched bundle stays in use
// (DisableExpoUpdatesPatch).
// ─────────────────────────────────────────────────────────────────────────────

private val blockAdsInBundlePatch = rawResourcePatch {
    execute {
        val file = get(HERMES_BUNDLE)
        val bundle = HermesBundle(file.readBytes())
        bundle.returnAtStart("GamAdBanner", HermesBundle.Value.NULL)
        bundle.returnAtStart("BannerAd", HermesBundle.Value.NULL)
        bundle.returnAtStart("GAMBannerAd", HermesBundle.Value.NULL)
        bundle.returnAtStart("NativeAdView", HermesBundle.Value.NULL)
        file.writeBytes(bundle.toByteArray())
    }
}

@Suppress("unused")
val blockAdsPatch = resourcePatch(
    name = "Block ads",
    description = "Removes the Ad Manager banners from the home and browse feeds.",
) {
    category("Ads")
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(requireNativeLibsPatch, blockAdsInBundlePatch, disableExpoUpdatesPatch)
}
