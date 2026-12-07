package app.rimixyz.patches.thedaybefore

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/**
 * Fingerprints ancoradas no base.apk de com.aboutjsp.thedaybefore v5.3.0
 * (versionCode 1088), SHA-256
 * 8bc59af6890f8af83b6a157f461f6770003bb803b833e5ebef43f460c0628768
 * (artefato puxado via ADB de instalação da Play Store).
 *
 * Sem PairIP nesta build (0 tipos pairip em 32.869 classes, sem
 * libpairipcore.so) — DEX legível, corpos confirmados via REA/JADX.
 */

/**
 * Árbitro local do remove-ads (produto pago `remove_ads`):
 * `return c00.h(context, PREFS_NAME, 0, PREF_REMOVE_ADS, false);`
 * Arquivo "com.aboutjsp.thedaybefore.TheDayBefore", chave "pref_remove_ads".
 * 85 chamadores (activities/fragments com loadAdLayout, banners,
 * interstitial/reward, onboarding, telas de conteúdo).
 *
 * A âncora é o literal da chave (const-string inlinado no método);
 * deliberadamente não ancoramos no wrapper ofuscado `c00.h`.
 */
internal object RemoveAdsFingerprint : Fingerprint(
    definingClass = "Lme/thedaybefore/lib/core/helper/PrefHelper;",
    name = "isRemoveAds",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    isStatic = true,
    filters = listOf(
        string("pref_remove_ads"),
    ),
)

/**
 * Predicado de entitlement do RevenueCat (classe ofuscada `t0a`):
 * `return customerInfo.getEntitlements().get(id) != null
 *        && entitlementInfo.getIsActive();`
 * Ids usados pelo app: ENTITLEMENT_BASIC="basic" (assinatura, que também
 * remove anúncios via hasAdRemovalEntitlement) e
 * ENTITLEMENT_REMOVE_AD="removedAd".
 *
 * Consumidores confirmados: t0a.hasAdRemovalEntitlement / applyEntitlements
 * (sync para a flag local de remove-ads) e o invoke2 do CustomerCenter
 * (status da assinatura `basic`).
 */
internal object EntitlementActiveFingerprint : Fingerprint(
    definingClass = "Lt0a;",
    name = "isEntitlementActive",
    returnType = "Z",
    parameters = listOf(
        "Lcom/revenuecat/purchases/CustomerInfo;",
        "Ljava/lang/String;",
    ),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/revenuecat/purchases/EntitlementInfos;",
            name = "get",
            returnType = "Lcom/revenuecat/purchases/EntitlementInfo;",
        ),
        methodCall(
            definingClass = "Lcom/revenuecat/purchases/EntitlementInfo;",
            name = "isActive",
            returnType = "Z",
        ),
    ),
)
