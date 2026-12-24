package app.drikpanchang.patches.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.returnEarly
import app.drikpanchang.patches.shared.Constants.COMPATIBILITY_DRIKPANCHANG

private const val DP_ACTIVITY = "Lcom/drikp/core/views/activity/base/DpActivity;"

private val AD_COMPONENTS = setOf(
    "com.google.android.libraries.ads.mobile.sdk.common.AdActivity",
)

private val AD_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
)

// Spawns the thread that initializes the ads SDK. Called only when consent
// allows ads (DpActivity.onCreate, xq0). The UMP consent gate (yd5.a) is
// intentionally not patched: forcing it false breaks the stock consent
// callbacks in oe0/xq0 (see known-issues.md).
internal object AdsSdkInitFingerprint : Fingerprint(
    definingClass = DP_ACTIVITY,
    name = "E",
    returnType = "V",
    parameters = listOf()
)

internal object BannerAdLoadFingerprint : Fingerprint(
    definingClass = DP_ACTIVITY,
    name = "loadBannerAd",
    returnType = "V",
    parameters = listOf("Landroid/view/View;")
)

internal object NativeAdLoadFingerprint : Fingerprint(
    definingClass = DP_ACTIVITY,
    name = "loadNativeAd",
    returnType = "V",
    parameters = listOf("Landroid/view/View;")
)

internal object NativeAdMediaLoadFingerprint : Fingerprint(
    definingClass = DP_ACTIVITY,
    name = "loadNativeAdWithMediaContent",
    returnType = "V",
    parameters = listOf("Landroid/view/View;")
)

internal object LandscapeNativeAdLoadFingerprint : Fingerprint(
    definingClass = DP_ACTIVITY,
    name = "loadLandscapeNativeAdWithMediaContent",
    returnType = "V",
    parameters = listOf("Landroid/view/View;")
)

internal object RecyclerNativeAdLoadFingerprint : Fingerprint(
    definingClass = DP_ACTIVITY,
    name = "J",
    returnType = "V",
    parameters = listOf(
        "Landroid/widget/FrameLayout;",
        "Lcom/drikp/core/views/common/adapter/DpRecyclerViewsAdapter;"
    )
)

// Banner gate shared by loadBannerAd and the layout_admob_unit loader (I).
internal object BannerGateFingerprint : Fingerprint(
    definingClass = "Lxp5;",
    name = "c",
    returnType = "V",
    parameters = listOf(
        "Lcom/drikp/core/views/activity/base/DpActivity;",
        "Landroid/view/ViewGroup;"
    )
)

internal object InterstitialAdLoadFingerprint : Fingerprint(
    definingClass = "Lxp5;",
    name = "d",
    returnType = "V",
    parameters = listOf()
)

internal object InterstitialAdShowFingerprint : Fingerprint(
    definingClass = "Lxp5;",
    name = "f",
    returnType = "V",
    parameters = listOf("Lcom/drikp/core/views/activity/base/DpActivity;")
)

// Core native loader behind the load*Ad wrappers and dn.o(Activity).
internal object NativeAdCoreLoadFingerprint : Fingerprint(
    definingClass = "Lp51;",
    name = "d",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Landroid/app/Activity;",
        "Landroid/view/View;",
        "I",
        "Z"
    )
)

// Recycler native loader behind DpActivity.J and DpListAdapter.
internal object RecyclerNativeCoreLoadFingerprint : Fingerprint(
    definingClass = "Lp51;",
    name = "e",
    returnType = "V",
    parameters = listOf(
        "Lcom/drikp/core/views/activity/base/DpActivity;",
        "Lud;"
    )
)

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Disables the ads SDK initialization and banner, native and interstitial ads; removes ad permissions.",
    default = true
) {
    compatibleWith(COMPATIBILITY_DRIKPANCHANG)

    execute {
        AdsSdkInitFingerprint.method.returnEarly()

        BannerAdLoadFingerprint.method.returnEarly()
        NativeAdLoadFingerprint.method.returnEarly()
        NativeAdMediaLoadFingerprint.method.returnEarly()
        LandscapeNativeAdLoadFingerprint.method.returnEarly()
        RecyclerNativeAdLoadFingerprint.method.returnEarly()

        BannerGateFingerprint.method.returnEarly()
        InterstitialAdLoadFingerprint.method.returnEarly()
        InterstitialAdShowFingerprint.method.returnEarly()

        NativeAdCoreLoadFingerprint.method.returnEarly()
        RecyclerNativeCoreLoadFingerprint.method.returnEarly()

        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("uses-permission").toList()
                .filter { it.attribute("android:name").orEmpty() in AD_PERMISSIONS }
                .forEach { it.remove() }

            // The APPLICATION_ID meta-data is intentionally kept: UMP core
            // (z83) throws when it is missing and consent init runs from
            // every DpActivity.onCreate (see known-issues.md).

            for (tag in listOf("provider", "activity")) {
                manifest.elements(tag).toList()
                    .filter { it.attribute("android:name").orEmpty() in AD_COMPONENTS }
                    .forEach { it.setAttribute("android:enabled", "false") }
            }
        }
    }
}
