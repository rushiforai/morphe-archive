package app.knection.patches.yahoomail.ad

import app.morphe.patcher.patch.classDefForEach
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method

/**
 * Packages of the ad SDKs that Yahoo apps and most Android apps load ads with.
 *
 * Ad SDKs keep their public class and method names (apps call them by name),
 * so matching by package and method name keeps working across Yahoo Mail updates,
 * unlike fingerprints of the app's own obfuscated code.
 *
 * A package that is not in the app is simply skipped.
 */
internal val DEFAULT_AD_SDK_PACKAGES = listOf(
    "Lcom/google/android/gms/ads/",     // Google Mobile Ads / Ad Manager
    "Lcom/google/ads/",                 // Google IMA and older Google ad libraries
    "Lcom/flurry/android/ads/",         // Flurry ads (Yahoo)
    "Lcom/flurry/android/internal/",    // Flurry native ad units (Yahoo)
    "Lcom/yahoo/ads/",                  // Yahoo Mobile SDK
    "Lcom/yahoo/android/ads/",
    "Lcom/oath/mobile/ads/",            // Oath/Yahoo ad SDKs, such as Sponsored Moments
    "Lcom/verizon/ads/",                // Verizon Media ads SDK (older Yahoo builds)
    "Lcom/taboola/android/",            // Taboola sponsored content
    "Lcom/outbrain/",                   // Outbrain sponsored content
)

/**
 * Packages that sit inside an ad SDK package but must keep working,
 * because the app uses them for things other than showing ads.
 */
private val EXCLUDED_PACKAGES = listOf(
    "Lcom/google/android/gms/ads/identifier/", // Advertising ID, used by sign-in and analytics.
)

/**
 * Method names that load, fetch, request or show an ad, such as
 * loadAd, loadAds, fetchAd, requestNativeAd, prefetchAds, showInterstitialAd, loadAdInternal.
 *
 * "Ad" must be followed by "s", an upper case letter or the end of the name,
 * so names such as requestAdvertisingId or loadAdapter do not match.
 */
private val AD_METHOD_NAME = Regex(
    "^(load|fetch|request|prefetch|preload|show|display|render)" +
        "(Native|Banner|Interstitial|Rewarded|Display|Video|Pencil|Stream|Sponsored|Sm|SM|Flurry)?" +
        "Ads?" +
        "([A-Z][A-Za-z0-9]*)?$"
)

/** Google's full screen ad classes load with a static method named just "load". */
private const val GOOGLE_ADS_PACKAGE = "Lcom/google/android/gms/ads/"

internal data class AdMethod(
    val classType: String,
    val name: String,
    val parameterTypes: List<String>,
    val returnType: String,
) {
    val smaliSignature get() =
        "$classType->$name(${parameterTypes.joinToString("")})$returnType"
}

/**
 * Turns "com.example.ads, Lcom/other/ads/" into ["Lcom/example/ads/", "Lcom/other/ads/"].
 */
internal fun parsePackages(text: String?): List<String> =
    text.orEmpty()
        .split(',', ';', '\n')
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .map { raw ->
            var type = raw.replace('.', '/').removeSuffix(";")
            if (!type.startsWith("L")) type = "L$type"
            if (!type.endsWith("/")) type = "$type/"
            type
        }

private fun ClassDef.isInAdPackage(packages: List<String>) =
    packages.any { type.startsWith(it) } && EXCLUDED_PACKAGES.none { type.startsWith(it) }

private fun Method.isAdLoadMethod(classType: String): Boolean {
    if (implementation == null) return false // Abstract or native.
    if (AccessFlags.CONSTRUCTOR.isSet(accessFlags)) return false

    if (AD_METHOD_NAME.matches(name)) return true

    return name == "load" &&
        returnType == "V" &&
        AccessFlags.STATIC.isSet(accessFlags) &&
        classType.startsWith(GOOGLE_ADS_PACKAGE)
}

/**
 * Finds every method in the ad SDK packages that loads or shows an ad.
 */
internal fun findAdMethods(packages: List<String>): List<AdMethod> {
    val found = mutableListOf<AdMethod>()

    classDefForEach { classDef ->
        if (AccessFlags.INTERFACE.isSet(classDef.accessFlags)) return@classDefForEach
        if (!classDef.isInAdPackage(packages)) return@classDefForEach

        classDef.methods.forEach { method ->
            if (method.isAdLoadMethod(classDef.type)) {
                found += AdMethod(
                    classType = classDef.type,
                    name = method.name,
                    parameterTypes = method.parameterTypes.map { it.toString() },
                    returnType = method.returnType,
                )
            }
        }
    }

    return found
}
