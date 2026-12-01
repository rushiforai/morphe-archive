package app.frostedglass.patches.universal

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.iface.ClassDef

private const val AD_BLOCKER_PROVIDER_CLASS = "app.frostedglass.extension.adblock.AdBlockerInitProvider"

private val AD_SDK_PACKAGE_PREFIXES = listOf(
    "Lcom/google/android/gms/ads/",
    "Lcom/facebook/ads/",
    "Lcom/applovin/",
    "Lcom/unity3d/ads/",
    "Lcom/unity3d/services/ads/",
    "Lcom/ironsource/mediationsdk/",
    "Lcom/bytedance/sdk/openadsdk/",
    "Lcom/vungle/ads/",
    "Lcom/startapp/sdk/ads/",
    "Lcom/chartboost/sdk/ads/",
    "Lcom/yandex/mobile/ads/",
    "Lcom/inmobi/ads/",
)

private val AD_METHODS_TO_NEUTRALIZE = setOf(
    "loadAd",
    "loadAds",
    "load",
    "loadBanner",
    "loadInterstitial",
    "loadRewardedVideo",
    "loadBannerAd",
    "loadInterstitialAd",
    "loadRewardedAd",
    "loadAppOpenAd",
    "show",
    "showAd",
    "showInterstitial",
    "showRewardedVideo",
    "play",
    "cache",
    "initialize",
    "initializeSdk",
)

private fun isTargetAdSdkClass(type: String): Boolean {
    return AD_SDK_PACKAGE_PREFIXES.any { prefix -> type.startsWith(prefix) }
}

@Suppress("unused")
val universalAdBlockerPatch = patch(
    name = "Universal ad blocker",
    description = "Multi-layer universal ad blocker: neutralizes major Ad SDKs (AdMob, AppLovin, Unity, Meta, IronSource, Pangle, Vungle, etc.), blocks ad/tracker domains in WebViews, and collapses empty ad banners.",
    default = false
) {
    // Omitting compatibleWith(...) makes this a universal Morphe patch applicable to any app.
    extendWith("extensions/frosted-glass.mpe")

    execute {
        // Layer 1: Patch-time bytecode neutralization of third-party Ad SDKs.
        val matchingClasses = mutableListOf<ClassDef>()
        classDefForEach { classDef ->
            if (isTargetAdSdkClass(classDef.type)) {
                val hasTargetMethod = classDef.methods.any { method ->
                    method.implementation != null &&
                        method.name in AD_METHODS_TO_NEUTRALIZE &&
                        (method.returnType == "V" || method.returnType == "Z")
                }
                if (hasTargetMethod) {
                    matchingClasses.add(classDef)
                }
            }
        }

        for (classDef in matchingClasses) {
            val mutableClass = mutableClassDefBy(classDef)
            mutableClass.methods.forEach { method ->
                if (method.implementation != null && method.name in AD_METHODS_TO_NEUTRALIZE) {
                    when (method.returnType) {
                        "V" -> method.returnEarly()
                        "Z" -> method.returnEarly(false)
                    }
                }
            }
        }

        // Layer 2 & 3: Register AdBlockerInitProvider in AndroidManifest.xml to collapse
        // empty ad containers and block ad/tracker domains in WebViews at runtime.
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").firstOrNull()
                ?: throw PatchException("AndroidManifest.xml is missing an <application> element.")

            val alreadyRegistered = manifest.elements("provider").any {
                it.attribute("android:name") == AD_BLOCKER_PROVIDER_CLASS
            }

            if (!alreadyRegistered) {
                val authority = "${packageMetadata.packageName}.adblocker.init"
                application.appendChild("provider") {
                    setAttribute("android:name", AD_BLOCKER_PROVIDER_CLASS)
                    setAttribute("android:authorities", authority)
                    setAttribute("android:exported", "false")
                    setAttribute("android:initOrder", "998")
                }
            }
        }
    }
}
