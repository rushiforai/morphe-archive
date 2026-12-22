package app.morphe.patches.linkex

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.linkex.Constants.COMPATIBILITY_LINKEX

private const val TU_INTERSTITIAL_HELPER = "Lcom/thinkup/flutter/interstitial/TUInterstitialHelper;"
private const val TU_AUTO_LOAD_INTERSTITIAL_HELPER = "Lcom/thinkup/flutter/interstitial/TUAutoLoadInterstitialHelper;"
private const val TU_SPLASH_HELPER = "Lcom/thinkup/flutter/splash/TUSplashHelper;"
private const val TU_BANNER_HELPER = "Lcom/thinkup/flutter/banner/TUBannerHelper;"
private const val TU_NATIVE_HELPER = "Lcom/thinkup/flutter/nativead/TUNativeHelper;"

// --- ThinkUp (TopOn) Interstitial ---
internal object TuInterstitialIsReadyFingerprint : Fingerprint(
    definingClass = TU_INTERSTITIAL_HELPER,
    name = "isAdReady",
    returnType = "Z",
)

internal object TuInterstitialLoadFingerprint : Fingerprint(
    definingClass = TU_INTERSTITIAL_HELPER,
    name = "loadInterstitial",
    returnType = "V",
)

internal object TuInterstitialShowConfigFingerprint : Fingerprint(
    definingClass = TU_INTERSTITIAL_HELPER,
    name = "showConfigInterstitialAd",
    returnType = "V",
)

internal object TuInterstitialShowFingerprint : Fingerprint(
    definingClass = TU_INTERSTITIAL_HELPER,
    name = "showInterstitialAd",
    returnType = "V",
)

internal object TuAutoLoadInterstitialIsReadyFingerprint : Fingerprint(
    definingClass = TU_AUTO_LOAD_INTERSTITIAL_HELPER,
    name = "isAdReady",
    returnType = "Z",
)

internal object TuAutoLoadInterstitialShowFingerprint : Fingerprint(
    definingClass = TU_AUTO_LOAD_INTERSTITIAL_HELPER,
    name = "showAutoLoadInterstitialAD",
    returnType = "V",
)

// --- ThinkUp (TopOn) Splash ---
internal object TuSplashIsReadyFingerprint : Fingerprint(
    definingClass = TU_SPLASH_HELPER,
    name = "isAdReady",
    returnType = "Z",
)

internal object TuSplashLoadFingerprint : Fingerprint(
    definingClass = TU_SPLASH_HELPER,
    name = "loadSplash",
    returnType = "V",
)

internal object TuSplashShowConfigFingerprint : Fingerprint(
    definingClass = TU_SPLASH_HELPER,
    name = "showConfigSplash",
    returnType = "V",
)

internal object TuSplashShowFingerprint : Fingerprint(
    definingClass = TU_SPLASH_HELPER,
    name = "showSplash",
    returnType = "V",
)

// --- ThinkUp (TopOn) Banner ---
internal object TuBannerIsReadyFingerprint : Fingerprint(
    definingClass = TU_BANNER_HELPER,
    name = "isAdReady",
    returnType = "Z",
)

internal object TuBannerLoadFingerprint : Fingerprint(
    definingClass = TU_BANNER_HELPER,
    name = "loadBanner",
    returnType = "V",
)

internal object TuBannerShowPositionFingerprint : Fingerprint(
    definingClass = TU_BANNER_HELPER,
    name = "showBannerWithPosition",
    returnType = "V",
)

internal object TuBannerShowRectFingerprint : Fingerprint(
    definingClass = TU_BANNER_HELPER,
    name = "showBannerWithRect",
    returnType = "V",
)

// --- ThinkUp (TopOn) Native ---
internal object TuNativeLoadFingerprint : Fingerprint(
    definingClass = TU_NATIVE_HELPER,
    name = "loadNative",
    returnType = "V",
)

// --- Google Mobile Ads (AdMob) ---
internal object AdMobInterstitialLoadFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf(
        "Context cannot be null.",
        "AdUnitId cannot be null.",
        "AdRequest cannot be null.",
        "#008 Must be called on the main UI thread.",
    ),
)

internal object AdMobAppOpenLoadFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf(
        "Context cannot be null.",
        "adUnitId cannot be null.",
        "#008 Must be called on the main UI thread.",
    ),
)

internal object AdMobBannerLoadFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf(
        "#008 Must be called on the main UI thread.",
    ),
    custom = { method, classDef ->
        method.parameterTypes.size == 1 &&
            classDef.superclass == "Landroid/view/ViewGroup;" &&
            classDef.methods.any { it.name == "setAdUnitId" }
    },
)

// Covers both standard InterstitialAd and AdManagerInterstitialAd internal load
internal object AdMobInterstitialInternalLoadFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf(
        "Internal Error.",
        "com.google.android.gms.ads",
    ),
    custom = { method, _ ->
        method.parameterTypes.size == 2
    },
)

// Covers both standard InterstitialAd and AdManagerInterstitialAd show
internal object AdMobInterstitialShowFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;"),
    strings = listOf(
        "The activity for show is null, will proceed with show using the context provided when loading the ad.",
    ),
)

// Covers AdLoader.loadAd (Native ads)
internal object AdMobNativeLoadFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf(
        "Failed to load ad.",
    ),
    custom = { method, classDef ->
        method.parameterTypes.size == 1 &&
            classDef.fields.any { it.type == "Landroid/content/Context;" }
    },
)

@Suppress("unused")
val adBlockPatch =
    bytecodePatch(
        name = "Disable Ads",
        description = "Disables ThinkUp (TopOn) and Google Mobile Ads (AdMob) splash, interstitial, banner, and native ads.",
    ) {
        compatibleWith(COMPATIBILITY_LINKEX)

        execute {
            val returnFalse =
                """
                const/4 v0, 0x0
                return v0
                """.trimIndent()
            val returnVoid = "return-void"

            // ThinkUp isAdReady -> false
            listOf(
                TuInterstitialIsReadyFingerprint,
                TuAutoLoadInterstitialIsReadyFingerprint,
                TuSplashIsReadyFingerprint,
                TuBannerIsReadyFingerprint,
            ).forEach { fp ->
                fp.methodOrNull?.addInstructions(0, returnFalse)
            }

            // ThinkUp load / show -> no-op
            listOf(
                TuInterstitialLoadFingerprint,
                TuInterstitialShowConfigFingerprint,
                TuInterstitialShowFingerprint,
                TuAutoLoadInterstitialShowFingerprint,
                TuSplashLoadFingerprint,
                TuSplashShowConfigFingerprint,
                TuSplashShowFingerprint,
                TuBannerLoadFingerprint,
                TuBannerShowPositionFingerprint,
                TuBannerShowRectFingerprint,
                TuNativeLoadFingerprint,
            ).forEach { fp ->
                fp.methodOrNull?.addInstructions(0, returnVoid)
            }

            // ThinkUp TUNativeHelper.showNativeAd (both overloads)
            classDefByOrNull(TU_NATIVE_HELPER)?.methods
                ?.filter { it.name == "showNativeAd" && it.returnType == "V" }
                ?.forEach { method ->
                    mutableClassDefBy(TU_NATIVE_HELPER).methods
                        .firstOrNull {
                            it.name == method.name &&
                                it.parameterTypes == method.parameterTypes &&
                                it.returnType == method.returnType
                        }
                        ?.addInstructions(0, returnVoid)
                }

            // Google Mobile Ads (AdMob) load / show calls -> no-op
            listOf(
                AdMobInterstitialLoadFingerprint,
                AdMobInterstitialInternalLoadFingerprint,
                AdMobInterstitialShowFingerprint,
                AdMobAppOpenLoadFingerprint,
                AdMobBannerLoadFingerprint,
                AdMobNativeLoadFingerprint,
            ).forEach { fp ->
                fp.methodOrNull?.addInstructions(0, returnVoid)
            }
        }
    }
