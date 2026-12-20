package app.quickedit.patches.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.returnEarly
import app.quickedit.patches.shared.Constants.COMPATIBILITY_QUICKEDIT

private val AD_COMPONENTS = setOf(
    "com.facebook.ads.AudienceNetworkContentProvider",
    "com.facebook.ads.AudienceNetworkActivity",
    "com.google.android.libraries.ads.mobile.sdk.common.AdActivity",
)

private val AD_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
)

internal object MobileAdsInitFingerprint : Fingerprint(
    definingClass = "Lkv0;",
    name = "n",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "LWE;", "LiM;")
)

internal object UmpConsentProviderFingerprint : Fingerprint(
    definingClass = "Lcom/rhmsoft/edit/activity/MainApplication;",
    name = "e",
    returnType = "Lqt0;",
    parameters = listOf("Lcom/rhmsoft/edit/activity/BaseApplication;")
)

internal object AppOpenAdLoadFingerprint : Fingerprint(
    definingClass = "LkM;",
    name = "a",
    returnType = "V",
    parameters = listOf()
)

internal object AppOpenAdShowFingerprint : Fingerprint(
    definingClass = "LkM;",
    name = "b",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;")
)

internal object InterstitialAdLoadFingerprint : Fingerprint(
    definingClass = "LMF;",
    name = "a",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;")
)

internal object InterstitialAdShowFingerprint : Fingerprint(
    definingClass = "LMF;",
    name = "b",
    returnType = "Z",
    parameters = listOf("Landroid/app/Activity;")
)

internal object InAppAdSelectFingerprint : Fingerprint(
    definingClass = "LVQ;",
    name = "c",
    returnType = "V",
    parameters = listOf("Lcom/rhmsoft/edit/activity/MainActivity;")
)

internal object NativeAdLoadFingerprint : Fingerprint(
    definingClass = "LVQ;",
    name = "d",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Z")
)

internal object InAppBannerLoadFingerprint : Fingerprint(
    definingClass = "LVQ;",
    name = "e",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Z")
)

internal object BannerAdLoadFingerprint : Fingerprint(
    definingClass = "LqG;",
    name = "f",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "Landroid/view/ViewGroup;")
)

internal object BannerAdScheduleFingerprint : Fingerprint(
    definingClass = "LqG;",
    name = "j",
    returnType = "V",
    parameters = listOf("Landroidx/fragment/app/FragmentActivity;", "Landroid/widget/LinearLayout;")
)

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Disables Google Mobile Ads initialization, UMP consent, and banner, interstitial, native and app-open ads; removes ad-related permissions and metadata.",
    default = true
) {
    compatibleWith(COMPATIBILITY_QUICKEDIT)

    execute {
        MobileAdsInitFingerprint.method.returnEarly()
        UmpConsentProviderFingerprint.method.returnEarly(null)

        AppOpenAdLoadFingerprint.method.returnEarly()
        AppOpenAdShowFingerprint.method.returnEarly()
        InterstitialAdLoadFingerprint.method.returnEarly()
        InterstitialAdShowFingerprint.method.returnEarly(false)

        // VQ.b and VQ.f are intentionally not patched: they host the exit-confirmation
        // and save-success dialogs. Ads never load because VQ.c/d/e are disabled below.
        InAppAdSelectFingerprint.method.returnEarly()
        NativeAdLoadFingerprint.method.returnEarly()
        InAppBannerLoadFingerprint.method.returnEarly()

        BannerAdLoadFingerprint.method.returnEarly()
        BannerAdScheduleFingerprint.method.returnEarly()

        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("uses-permission").toList()
                .filter { it.attribute("android:name").orEmpty() in AD_PERMISSIONS }
                .forEach { it.remove() }

            manifest.elements("meta-data").toList()
                .filter { it.attribute("android:name") == "com.google.android.gms.ads.APPLICATION_ID" }
                .forEach { it.remove() }

            for (tag in listOf("provider", "activity")) {
                manifest.elements(tag).toList()
                    .filter { it.attribute("android:name").orEmpty() in AD_COMPONENTS }
                    .forEach { it.setAttribute("android:enabled", "false") }
            }
        }
    }
}
