package app.fyfix.patches.kwgt.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.fyfix.patches.shared.compat.AppCompatibilities

/**
 * Neutralizes every ad surface Kustom Widget (KWGT) has.
 *
 * KWGT wraps Google Mobile Ads behind its own helper, `Lorg/kustom/ads/g;`
 * (the `AdsViewHelperInterface` implementation): `B` initialises the Mobile
 * Ads SDK, `J`/`N`/`L`/`O` create and load banner/native ad views, and
 * `c`/`j`/`m`/`n`/`f`/`o` are the entry points the UI calls. Stubbing those
 * void methods stops ads before any request is made.
 *
 * The bundled Google Mobile Ads SDK entry points are stubbed as well, so a
 * code path that bypasses the helper still cannot load anything. Every lookup
 * is guarded, so a class that is missing from a given build is skipped.
 */
@Suppress("unused")
val kwgtDisableAdsPatch = bytecodePatch(
    name = "KWGT Disable Ads",
    description = "Stops KWGT's ad helper and the bundled Google Mobile Ads " +
        "SDK from initializing and loading banner and native ads, so no ad " +
        "request is made. Networks not bundled in the app are skipped safely.",
    default = true,
) {
    compatibleWith(AppCompatibilities.KWGT)

    execute {
        // The app's own ad helper. All of these are void entry points.
        val helperEntrypoints = setOf(
            "B", "D", "f", "o", "J", "N", "L", "O", "c", "j", "m", "n"
        )

        runCatching {
            mutableClassDefBy("Lorg/kustom/ads/g;").methods
                .filter { it.name in helperEntrypoints && it.returnType == "V" }
                .forEach { it.addInstructions(0, "return-void") }
        }

        // Google Mobile Ads SDK.
        val mobileAdsEntrypoints = mapOf(
            "Lcom/google/android/gms/ads/MobileAds;" to setOf("initialize", "startPreload"),
            "Lcom/google/android/gms/ads/BaseAdView;" to setOf("loadAd"),
            "Lcom/google/android/gms/ads/AdLoader;" to setOf("loadAd", "loadAds"),
            "Lcom/google/android/gms/ads/interstitial/InterstitialAd;" to setOf("load"),
            "Lcom/google/android/gms/ads/rewarded/RewardedAd;" to setOf("load"),
            "Lcom/google/android/gms/ads/rewardedinterstitial/RewardedInterstitialAd;" to
                setOf("load"),
            "Lcom/google/android/gms/ads/appopen/AppOpenAd;" to setOf("load")
        )

        mobileAdsEntrypoints.forEach { (classDescriptor, methodNames) ->
            runCatching {
                mutableClassDefBy(classDescriptor).methods
                    .filter { it.name in methodNames && it.returnType == "V" }
                    .forEach { it.addInstructions(0, "return-void") }
            }
        }
    }
}
