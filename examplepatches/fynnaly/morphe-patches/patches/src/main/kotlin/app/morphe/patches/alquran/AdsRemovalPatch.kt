package app.morphe.patches.alquran

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.alquran.Constants.COMPATIBILITY_ALQURAN

/**
 * Remove ads from Al-Quran Indonesia (com.andi.alquran.id 3.1.76).
 *
 * The app does not use the classic AdMob SDK classes
 * (com.google.android.gms.ads.adview.AdView and friends are absent).
 * Verified in the genuine 3.1.76 (376) base.apk DEX, it uses the Google
 * Mobile Ads next-gen SDK (com.google.android.libraries.ads.mobile.sdk)
 * with Pangle mediation, plus the publisher's own house-ad loader
 * (com.andi.alquran.helpers.ads.DalfindoAdLoader).
 *
 * Every ad format enters through one of the public load() methods below,
 * so returning early from each of them stops banner, interstitial,
 * app-open, rewarded and native ads from ever loading. The house-ad
 * loader is neutralised the same way. No callback is invoked, matching
 * how the app already behaves when a load simply never returns.
 */

private object BannerLoadAdFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/libraries/ads/mobile/sdk/banner/AdView;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf(
        "Lcom/google/android/libraries/ads/mobile/sdk/banner/BannerAdRequest;",
        "Lcom/google/android/libraries/ads/mobile/sdk/common/AdLoadCallback;"
    )
)

private object InterstitialLoadFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/libraries/ads/mobile/sdk/interstitial/InterstitialAd;",
    name = "load",
    returnType = "V",
    parameters = listOf(
        "Lcom/google/android/libraries/ads/mobile/sdk/common/AdRequest;",
        "Lcom/google/android/libraries/ads/mobile/sdk/common/AdLoadCallback;"
    )
)

private object AppOpenLoadFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/libraries/ads/mobile/sdk/appopen/AppOpenAd;",
    name = "load",
    returnType = "V",
    parameters = listOf(
        "Lcom/google/android/libraries/ads/mobile/sdk/common/AdRequest;",
        "Lcom/google/android/libraries/ads/mobile/sdk/common/AdLoadCallback;"
    )
)

private object RewardedLoadFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/libraries/ads/mobile/sdk/rewarded/RewardedAd;",
    name = "load",
    returnType = "V",
    parameters = listOf(
        "Lcom/google/android/libraries/ads/mobile/sdk/common/AdRequest;",
        "Lcom/google/android/libraries/ads/mobile/sdk/common/AdLoadCallback;"
    )
)

private object NativeAdLoadFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/libraries/ads/mobile/sdk/nativead/NativeAdLoader;",
    name = "load",
    returnType = "V",
    parameters = listOf(
        "Lcom/google/android/libraries/ads/mobile/sdk/nativead/NativeAdRequest;",
        "Lcom/google/android/libraries/ads/mobile/sdk/nativead/NativeAdLoaderCallback;"
    )
)

private object NativeAdsLoadFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/libraries/ads/mobile/sdk/nativead/NativeAdLoader;",
    name = "load",
    returnType = "V",
    parameters = listOf(
        "Lcom/google/android/libraries/ads/mobile/sdk/nativead/NativeAdRequest;",
        "I",
        "Lcom/google/android/libraries/ads/mobile/sdk/nativead/NativeAdLoaderCallback;"
    )
)

// The publisher's own house-ad loader. The method name is obfuscated in
// 3.1.76, so this fingerprint is only anchored for that exact version:
// public static a(AppCompatActivity, FrameLayout).
private object HouseAdLoaderFingerprint : Fingerprint(
    definingClass = "Lcom/andi/alquran/helpers/ads/DalfindoAdLoader;",
    name = "a",
    returnType = "V",
    parameters = listOf(
        "Landroidx/appcompat/app/AppCompatActivity;",
        "Landroid/widget/FrameLayout;"
    )
)

val alquranAdsRemovalPatch = bytecodePatch(
    name = "Remove ads",
    description = "Stops banner, interstitial, app-open, rewarded and native ads " +
        "(Google Mobile Ads next-gen SDK with Pangle mediation) plus the publisher's " +
        "house ads from loading in Al-Quran Indonesia."
) {
    compatibleWith(COMPATIBILITY_ALQURAN)

    execute {
        BannerLoadAdFingerprint.method.addInstructions(0, "return-void")
        InterstitialLoadFingerprint.method.addInstructions(0, "return-void")
        AppOpenLoadFingerprint.method.addInstructions(0, "return-void")
        RewardedLoadFingerprint.method.addInstructions(0, "return-void")
        NativeAdLoadFingerprint.method.addInstructions(0, "return-void")
        NativeAdsLoadFingerprint.method.addInstructions(0, "return-void")
        HouseAdLoaderFingerprint.method.addInstructions(0, "return-void")
    }
}
