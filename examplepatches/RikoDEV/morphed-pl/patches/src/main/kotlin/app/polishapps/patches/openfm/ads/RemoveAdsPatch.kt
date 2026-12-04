package app.polishapps.patches.openfm.ads

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.polishapps.patches.inpost.shared.parameterTypeNames
import app.polishapps.patches.inpost.shared.singleMethod
import app.polishapps.patches.inpost.shared.strings
import app.polishapps.patches.openfm.shared.enableWebFilter
import app.polishapps.patches.openfm.shared.webFilterPatch
import app.polishapps.patches.shared.Constants.COMPATIBILITY_OPEN_FM
import app.polishapps.patches.shared.prependReturn
import org.w3c.dom.Element

private const val ADS_INIT_PROVIDER = "com.google.android.gms.ads.MobileAdsInitProvider"

/** The Google Mobile Ads SDK starts itself from this provider. The app only uses it for the WebView ads API. */
private val adsProviderPatch = resourcePatch {
    compatibleWith(COMPATIBILITY_OPEN_FM)

    execute {
        document("AndroidManifest.xml").use { manifest ->
            val providers = manifest.getElementsByTagName("provider")
            val provider = (0 until providers.length)
                .map { providers.item(it) as Element }
                .firstOrNull { it.getAttribute("android:name") == ADS_INIT_PROVIDER }
                ?: throw PatchException("$ADS_INIT_PROVIDER not found in AndroidManifest.xml")
            provider.parentNode.removeChild(provider)
        }
    }
}

@Suppress("unused")
val removeAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Removes the banner ads of the open.fm web app, the audio and video ads of its player " +
        "and the Premium upsell banner, blocks header bidding and ad servers, and disconnects the Google " +
        "Mobile Ads SDK from the WebView. Ads that a radio station puts into its own stream stay.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_OPEN_FM)

    dependsOn(adsProviderPatch, webFilterPatch)

    execute {
        enableWebFilter("blockAds")

        // MobileAds.registerWebView lets the Google ad scripts of the page talk to the native SDK.
        singleMethod("WebView ads API registration") { _, method ->
            method.parameterTypeNames() == listOf("Landroid/webkit/WebView;") &&
                "WebView API for Ads registration failed" in method.strings()
        }.prependReturn("return-void")
    }
}
