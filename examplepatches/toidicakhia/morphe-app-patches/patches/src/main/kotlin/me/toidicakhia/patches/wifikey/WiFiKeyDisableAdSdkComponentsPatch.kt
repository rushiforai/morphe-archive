package me.toidicakhia.patches.wifikey

import app.morphe.patcher.patch.*

import app.morphe.patcher.patch.PatchException
import me.toidicakhia.patches.shared.Constants.WIFIMASTER_COMPATIBILITY
import me.toidicakhia.patches.util.removePermissions
import org.w3c.dom.Element

private const val ANDROID_MANIFEST = "AndroidManifest.xml"

private val AD_SDK_PREFIXES = listOf(
    "com.applovin.",
    "com.bytedance.sdk.openadsdk.",
    "com.facebook.ads.",
    "com.fyber.",
    "com.google.android.gms.ads.",
    "com.inmobi.",
    "com.mbridge.msdk.",
    "com.vungle.",
)

private val AD_SDK_META_PREFIXES = listOf(
    "com.google.android.gms.ads.",
    "com.bytedance.sdk.openadsdk.",
    "com.bytedance.sdk.pangle.",
)

private val AD_SDK_META_NAMES = setOf(
    "com.facebook.sdk.ApplicationId",
    "com.facebook.sdk.ClientToken",
    "WifiMobAd_APP_ID",
)

private val AD_ID_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "android.permission.AD_SERVICES_CONFIG",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
)

@Suppress("unused")
val wifiKeyDisableAdSdkComponentsPatch = patch(
    name = "Disable ad SDK components",
    description = "Removes AppLovin, Google Ads, Pangle, Meta Audience Network, FairBid/Fyber, InMobi, Mintegral and Vungle manifest components, metadata and ad-ID permissions.",
    default = true,
) {
    compatibleWith(WIFIMASTER_COMPATIBILITY)
    dependsOn(wifiKeySignatureCheckPatch)

    execute {
        var removedComponents = 0
        var removedMeta = 0
        document(ANDROID_MANIFEST).use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("AndroidManifest.xml has no application element")

            val children = (0 until application.childNodes.length)
                .mapNotNull { application.childNodes.item(it) as? Element }

            for (child in children) {
                when (child.tagName) {
                    "activity", "activity-alias", "service", "receiver", "provider" -> {
                        val name = child.getAttribute("android:name")
                        if (AD_SDK_PREFIXES.any { name.startsWith(it) }) {
                            application.removeChild(child)
                            removedComponents++
                        }
                    }
                    "meta-data" -> {
                        val name = child.getAttribute("android:name")
                        if (name in AD_SDK_META_NAMES || AD_SDK_META_PREFIXES.any { name.startsWith(it) }) {
                            application.removeChild(child)
                            removedMeta++
                        }
                    }
                }
            }

            document.removePermissions(AD_ID_PERMISSIONS)
        }
        if (removedComponents == 0) {
            throw PatchException("Could not find ad SDK components in AndroidManifest.xml")
        }
        if (removedMeta == 0) {
            throw PatchException("Could not find ad SDK metadata in AndroidManifest.xml")
        }
    }
}
