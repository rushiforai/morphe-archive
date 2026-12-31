package me.toidicakhia.patches.wifikey

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.findMutableMethodOf
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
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

private const val AD_REQUEST_ENGINE_BASE = "Lcom/wk/wkadstrategy/base/BaseAdRequestEngine;"

internal val FAIL_AD_REQUEST_SMALI =
    """
    const-string v0, "0"
    const-string v1, "ads disabled"
    new-instance v2, Lcom/wk/wkadstrategy/model/AdLoadError;
    invoke-direct {v2, v0, v1}, Lcom/wk/wkadstrategy/model/AdLoadError;-><init>(Ljava/lang/String;Ljava/lang/String;)V
    invoke-interface {p4, v2}, Lkotlin/jvm/functions/Function1;->invoke(Ljava/lang/Object;)Ljava/lang/Object;
    return-void
    """.trimIndent()

@Suppress("unused")
val wifiKeyDisableAdSdkComponentsPatch = patch(
    name = "Disable ad SDK components",
    description = "Removes AppLovin, Google Ads, Pangle, Meta Audience Network, FairBid/Fyber, InMobi, Mintegral and Vungle manifest components, metadata and ad-ID permissions, skips FairBid mediation startup so the bundled ad SDKs do not initialize at runtime, and makes the app's ad request engines fail fast instead of crashing on the unstarted SDKs.",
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

        // WifiApp initializes the bundled ad networks through FairBid. Without
        // its start call the mediation adapters never load AppLovin, Google Ads,
        // Pangle, Meta, InMobi, Mintegral or Vungle at runtime.
        WiFiKeyFairBidStartFingerprint.matchSingle().method.returnEarly()

        // With the SDKs unstarted, any mediation request from the app's own
        // wkadstrategy engine (FairBid or AdMob interstitials/rewarded) throws
        // "The SDK was not initialized yet" and crashes the process. Complete
        // every engine request with an AdLoadError failure instead.
        var engineCount = 0
        classDefForEach { classDef ->
            if (classDef.superclass != AD_REQUEST_ENGINE_BASE) {
                return@classDefForEach
            }
            val requestMethod = classDef.methods.firstOrNull { method ->
                method.name == "d" &&
                    method.returnType == "V" &&
                    method.parameterTypes.toList() == listOf(
                        "Landroid/content/Context;",
                        "Lcom/wk/wkadstrategy/model/AdEntity;",
                        "Lkotlin/jvm/functions/Function1;",
                        "Lkotlin/jvm/functions/Function1;",
                    )
            } ?: return@classDefForEach
            mutableClassDefBy(classDef.type)
                .findMutableMethodOf(requestMethod)
                .addInstructions(0, FAIL_AD_REQUEST_SMALI)
            engineCount++
        }
        if (engineCount == 0) {
            throw PatchException("Could not find wkadstrategy ad request engines")
        }
    }
}
