package com.nth.patches.pitchtrainer.fingerprints

import app.morphe.patcher.Fingerprint

/**
 * Fingerprint matching RevenueCat CustomerInfo#getActiveSubscriptions method.
 */
object PitchTrainerCustomerInfoGetActiveSubscriptionsFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/CustomerInfo;",
    name = "getActiveSubscriptions",
    returnType = "Ljava/util/Set;",
    parameters = emptyList()
)

/**
 * Fingerprint matching RevenueCat CustomerInfo#getAllPurchasedProductIds method.
 */
object PitchTrainerCustomerInfoGetAllPurchasedProductIdsFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/CustomerInfo;",
    name = "getAllPurchasedProductIds",
    returnType = "Ljava/util/Set;",
    parameters = emptyList()
)

/**
 * Fingerprint matching RevenueCat EntitlementInfo#isActive method.
 */
object PitchTrainerEntitlementIsActiveFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/EntitlementInfo;",
    name = "isActive",
    returnType = "Z",
    parameters = emptyList()
)

/**
 * Fingerprint matching RevenueCat EntitlementInfos#getActive method.
 */
object PitchTrainerEntitlementInfosGetActiveFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/EntitlementInfos;",
    name = "getActive",
    returnType = "Ljava/util/Map;",
    parameters = emptyList()
)

/**
 * Fingerprint matching RevenueCat EntitlementInfosMapperKt#map method.
 */
object PitchTrainerEntitlementInfosMapperMapFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/hybridcommon/mappers/EntitlementInfosMapperKt;",
    name = "map",
    returnType = "Ljava/util/Map;",
    parameters = listOf("Lcom/revenuecat/purchases/EntitlementInfos;")
)
