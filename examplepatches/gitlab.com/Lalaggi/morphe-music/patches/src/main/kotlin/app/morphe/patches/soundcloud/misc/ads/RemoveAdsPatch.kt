package app.morphe.patches.soundcloud.misc.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.shared.compat.AppCompatibilities

internal object ShouldInitializeDisplayAdFingerprint : Fingerprint(
    definingClass = "Lcom/soundcloud/android/ads/display/ShouldInitializeDisplayAd;",
    name = "a",
    returnType = "Z",
)

internal object DisplayAdFeaturesBFingerprint : Fingerprint(
    definingClass = "Lcom/soundcloud/android/ads/display/data/config/DisplayAdFeatures;",
    name = "b",
    returnType = "Lcom/soundcloud/android/ads/display/data/config/DisplayAdFeatures\$Variant;",
    parameters = listOf("L"),
)

internal object GetShouldRequestAdsFingerprint : Fingerprint(
    definingClass = "Lcom/soundcloud/android/configuration/features/DefaultFeatureOperations;",
    name = "getShouldRequestAds",
    returnType = "Z",
)

internal object IsMonetizableAdGeoFingerprint : Fingerprint(
    definingClass = "Lcom/soundcloud/android/configuration/features/DefaultFeatureOperations;",
    name = "isMonetizableAdGeo",
    returnType = "Z",
)

internal object BannerAdRendererImplFFingerprint : Fingerprint(
    definingClass = "Lcom/soundcloud/android/ads/display/ui/banner/main/BannerAdRendererImpl;",
    name = "f",
    returnType = "Lcom/soundcloud/android/ads/display/ui/banner/api/BannerAdView;",
    parameters = listOf(
        "Landroid/content/Context;",
        "Landroid/view/View\$OnClickListener;",
        "Lcom/soundcloud/android/ads/display/data/config/DisplayAdFeatures\$Variant;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
    ),
)

@Suppress("unused")
val removeAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Removes all ads from SoundCloud, including promoted tracks and banner ads.",
) {
    compatibleWith(AppCompatibilities.SOUNDCLOUD)

    execute {
        // Force ShouldInitializeDisplayAd.a() to return false (ads won't initialize)
        ShouldInitializeDisplayAdFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )

        // Force DisplayAdFeatures.b() to return Variant.NONE (no ad placements shown)
        DisplayAdFeaturesBFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "NONE"
                invoke-static {v0}, Lcom/soundcloud/android/ads/display/data/config/DisplayAdFeatures${"$"}Variant;->valueOf(Ljava/lang/String;)Lcom/soundcloud/android/ads/display/data/config/DisplayAdFeatures${"$"}Variant;
                move-result-object v0
                return-object v0
            """
        )

        // Force getShouldRequestAds() to return false (no ad requests)
        GetShouldRequestAdsFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )

        // Force isMonetizableAdGeo() to return false (not in ad-served region)
        IsMonetizableAdGeoFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )

        // Force BannerAdRendererImpl.f() to return null (removes library upsell banner)
        BannerAdRendererImplFFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """
        )
    }
}
