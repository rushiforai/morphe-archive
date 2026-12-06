package app.rimixyz.patches.libra

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

/**
 * Fingerprint ancorada no base.apk de net.cachapa.libra 4.9.17 (versionCode 1064),
 * SHA-256 do bundle FFD65D77227A545B879DD93F05A1294F5ECD96443F3F409EE3931255A2802CFA.
 *
 * O gate é híbrido: o RevenueCat decide o entitlement, o SDK cacheia, e o Dart lê
 * entitlements["pro"] (Profile.isPro) e entitlements["remove_ads"] (Profile.areAdsDisabled).
 * EntitlementInfosMapperKt.map é a ponte Java->Dart comum a todos os consumidores.
 */
internal object EntitlementInfosMapperFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/hybridcommon/mappers/EntitlementInfosMapperKt;",
    name = "map",
    returnType = "Ljava/util/Map;",
    parameters = listOf("Lcom/revenuecat/purchases/EntitlementInfos;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/revenuecat/purchases/EntitlementInfos;",
            name = "getAll",
            returnType = "Ljava/util/Map;",
        ),
    ),
)
