package me.toidicakhia.patches.calc991

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.CALC991_APKS_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.CALC991_COMPATIBILITY
import org.w3c.dom.Element

private const val PATCH_NAME = "Calc991 Disable ad SDK components"
private const val ANDROID_MANIFEST = "AndroidManifest.xml"

private val AD_SDK_PREFIXES = listOf(
    "com.applovin.",
    "com.google.android.gms.ads.",
    "com.inmobi.",
    "com.vungle.",
    "com.fyber.",
    "com.google.android.gms.ads.AdActivity",
)

private val AD_SDK_META_PREFIXES = listOf(
    "applovin.",
    "com.google.android.gms.ads.",
    "com.inmobi.",
    "com.vungle.",
    "com.fyber.",
)

/**
 * AppLovin initialization helper called from the app's ad manager constructor:
 * `ApplovinAds.<init>` -> `PipelineHolder...b(context, manager, sdkKey, callback)`.
 * Without the initialize call the AppLovin SDK (and its mediation adapters for
 * Google Ads, InMobi, Vungle and Fyber) is never started.
 */
private val AppLovinInitFingerprint = Fingerprint(
    definingClass = "Lygffpsehbd/rc0/e;",
    name = "b",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lygffpsehbd/rc0/d;",
        "Ljava/lang/String;",
        "Ljava/lang/Runnable;",
    ),
    returnType = "V",
)

/** Hidden Ad Review / mediation debugger gestures that call AppLovinSdk.getInstance directly. */
private val AppLovinDebuggerFingerprint = Fingerprint(
    definingClass = "Lygffpsehbd/rc0/d;",
    name = "M",
    parameters = emptyList(),
    returnType = "V",
)

private val MainActivityAppLovinDebuggerFingerprint = Fingerprint(
    definingClass = "Ladvanced/scientific/calculator/calc991/plus/PatternEvaluatorMacroTextAdminister;",
    name = "b",
    parameters = emptyList(),
    returnType = "V",
)

/** AdMob settings singleton setters the app calls on startup (`MobileAds.setAppMuted`/`setAppVolume`). */
private val MobileAdsMuteFingerprint = Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/MobileAds;",
    name = "b",
    parameters = listOf("Z"),
    returnType = "V",
)

private val MobileAdsVolumeFingerprint = Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/MobileAds;",
    name = "c",
    parameters = listOf("F"),
    returnType = "V",
)

@Suppress("unused")
val calc991DisableAdSdkComponentsPatch = patch(
    name = "Disable ad SDK components",
    description = "Removes AppLovin, Google Ads, InMobi, Vungle and Fyber/FairBid manifest components " +
        "and metadata, and stops their runtime startup: AppLovin is never initialized and the " +
        "AdMob setters the app calls on launch become no-ops.",
    default = true,
) {
    compatibleWith(CALC991_COMPATIBILITY, CALC991_APKS_COMPATIBILITY)
    dependsOn(pairIpBypassPatch)

    execute {
        var removedComponents = 0
        var removedMeta = 0
        document(ANDROID_MANIFEST).use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("$PATCH_NAME: AndroidManifest.xml has no application element")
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
                        if (AD_SDK_META_PREFIXES.any { name.startsWith(it) }) {
                            application.removeChild(child)
                            removedMeta++
                        }
                    }
                }
            }
        }
        if (removedComponents == 0) {
            throw PatchException("$PATCH_NAME: ad SDK components not found in AndroidManifest.xml")
        }
        if (removedMeta == 0) {
            throw PatchException("$PATCH_NAME: ad SDK metadata not found in AndroidManifest.xml")
        }

        // Do not initialize AppLovin at all. The app ad manager waits for this
        // callback forever instead of loading a creative, and the hidden review
        // debugger no longer touches AppLovinSdk.getInstance.
        AppLovinInitFingerprint.matchSingle().method.addInstructions(0, "return-void")
        AppLovinDebuggerFingerprint.matchSingle().method.addInstructions(0, "return-void")
        MainActivityAppLovinDebuggerFingerprint.matchSingle().method.addInstructions(0, "return-void")

        // The Google Ads init provider and application ID metadata are removed
        // above; no-op the two settings setters the app still calls on launch.
        MobileAdsMuteFingerprint.matchSingle().method.addInstructions(0, "return-void")
        MobileAdsVolumeFingerprint.matchSingle().method.addInstructions(0, "return-void")
    }
}
