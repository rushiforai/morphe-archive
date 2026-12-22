package app.template.patches.bing.ads

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.BING_COMPATIBILITY
import app.template.patches.shared.returnVoid
import org.w3c.dom.Element

private val ADVERTISING_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
)

/** Suppresses Bing's current and legacy native answer-card ad composables. */
@Suppress("unused")
val bingRemoveAdsPatch = patch(
    name = "Remove ads",
    description = "Suppresses Bing's native answer-card ad composables (AdsCardView, " +
        "AdsCardContent, CompactAdsCardView, LegacyAdsCardView, HorizontalAdListView, " +
        "MultimediaAdView and AdsSummaryView) before Compose starts, and strips advertising-ID / " +
        "ad-services permissions. Server responses are left intact; native ad cards are not " +
        "rendered (WebView/miniapp ads are outside this patch).",
    default = true,
) {
    compatibleWith(BING_COMPATIBILITY)

    execute {
        // Entry 0 is intentional: no composer group may be started by a suppressed composable.
        adsCardContent.fingerprint.method.returnVoid()
        legacyAdsCardContent.fingerprint.method.returnVoid()
        compactAdsCardContent.fingerprint.method.returnVoid()
        adsCardViewTop.fingerprint.method.returnVoid()
        extraAdComposables.forEach { it.method.returnVoid() }

        document("AndroidManifest.xml").use { doc ->
            for (tag in listOf("uses-permission", "uses-permission-sdk-23")) {
                val permissions = doc.getElementsByTagName(tag)
                for (i in permissions.length - 1 downTo 0) {
                    val element = permissions.item(i) as? Element ?: continue
                    if (element.getAttribute("android:name") in ADVERTISING_PERMISSIONS) {
                        element.parentNode.removeChild(element)
                    }
                }
            }
        }
    }
}
