package app.rimixyz.patches.thecatapult2

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/**
 * Fingerprints anchored to base.apk of com.byv.TheCatapult2 8.3.7 (247),
 * SHA-256 81367F4660215A6D3CB49470F80896B0700DAE12DC76D1B72870E699C2F21537.
 *
 * All four methods are static helpers in the AppLovin MAX plugin (Max-Unity-8.6.2)
 * with unique overloads. Inlined log literals in the initialization guard confirm
 * the method bodies in this build. No PairIP: readable DEX.
 */
internal object LoadInterstitialFingerprint : Fingerprint(
    definingClass = "Lcom/applovin/mediation/unity/MaxUnityPlugin;",
    name = "loadInterstitial",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    isStatic = true,
    filters = listOf(
        string("LoadInterstitial"),
    ),
)

internal object ShowInterstitialFingerprint : Fingerprint(
    definingClass = "Lcom/applovin/mediation/unity/MaxUnityPlugin;",
    name = "showInterstitial",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"),
    isStatic = true,
    filters = listOf(
        string("ShowInterstitial"),
    ),
)

internal object LoadBannerFingerprint : Fingerprint(
    definingClass = "Lcom/applovin/mediation/unity/MaxUnityPlugin;",
    name = "loadBanner",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    isStatic = true,
    filters = listOf(
        string("LoadBanner"),
    ),
)

internal object ShowBannerFingerprint : Fingerprint(
    definingClass = "Lcom/applovin/mediation/unity/MaxUnityPlugin;",
    name = "showBanner",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    isStatic = true,
    filters = listOf(
        string("ShowBanner"),
    ),
)
