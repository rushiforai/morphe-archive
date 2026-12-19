// Adapted under GPLv3 from https://github.com/sjshb57/Morphe-Patches
package app.trespssr.patches.batteryguru.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.trespssr.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val disableAdsPatch = patch(
    name = "Disable Ads",
    description = "Disables selected RTB ad loading entry points and the Google Play services availability check.",
    default = true,
) {
    compatibleWith(AppCompatibilities.BATTERY_GURU)
    category("Ads")
    execute {
        val names = setOf(
            "loadRtbBannerAd",
            "loadRtbInterstitialAd",
            "loadRtbNativeAd",
            "loadRtbRewardedAd",
            "loadRtbRewardedInterstitialAd",
        )
        val methods = mutableClassDefBy("Lcom/google/android/gms/ads/mediation/rtb/RtbAdapter;")
            .methods.filter { it.name in names && it.returnType == "V" }
        check(methods.size == names.size)
        methods.forEach { it.returnEarly() }
        Fingerprint(
            returnType = "I",
            parameters = listOf("Landroid/content/Context;", "I"),
            strings = listOf("GooglePlayServicesUtil", "com.google.android.gms.version"),
        ).matchAll().single().method.returnEarly(0)
    }
}
