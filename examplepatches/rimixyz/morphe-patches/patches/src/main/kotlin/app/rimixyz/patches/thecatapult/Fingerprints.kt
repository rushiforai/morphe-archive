package app.rimixyz.patches.thecatapult

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/**
 * Fingerprints ancoradas no base.apk de com.byv.TheCatapult v1.4.1
 * (versionCode 41), SHA-256
 * D4AF79CA118CB973BEBBB9519C33E483E85549845530FD0E647E1352210902C3.
 *
 * Sem PairIP nesta build (0 classes pairip em 50.096, sem libpairipcore.so,
 * Application = SafeDKApplication) — DEX legível, corpos confirmados via
 * REA/JADX. Os quatro métodos são estáticos do plugin MAX (AppLovin Unity
 * 8.6.2) e cada um tem overload único; o literal de log inlinado no guard
 * `initializeSdkCalled` é a âncora de filtro.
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
