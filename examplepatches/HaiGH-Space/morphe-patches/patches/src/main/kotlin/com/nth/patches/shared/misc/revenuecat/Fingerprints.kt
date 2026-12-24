package com.nth.patches.shared.misc.revenuecat

import app.morphe.patcher.Fingerprint

/**
 * Reusable fingerprints for RevenueCat SDK across Android Native, React Native & Flutter apps.
 */

// Matches com.revenuecat.purchases.EntitlementInfo.isActive() -> Z
internal object RevenueCatEntitlementIsActiveFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/EntitlementInfo;",
    name = "isActive",
    returnType = "Z",
    parameters = emptyList()
)

// Matches com.revenuecat.purchases.EntitlementInfos.getActive() -> Map
internal object RevenueCatEntitlementInfosGetActiveFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/EntitlementInfos;",
    name = "getActive",
    returnType = "Ljava/util/Map;",
    parameters = emptyList()
)

// Matches com.revenuecat.purchases.CustomerInfo.getActiveSubscriptions() -> Set
internal object RevenueCatCustomerInfoGetActiveSubscriptionsFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/CustomerInfo;",
    name = "getActiveSubscriptions",
    returnType = "Ljava/util/Set;",
    parameters = emptyList()
)

// Matches com.revenuecat.purchases.CustomerInfo.getAllPurchasedProductIds() -> Set
internal object RevenueCatCustomerInfoGetAllPurchasedProductIdsFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/CustomerInfo;",
    name = "getAllPurchasedProductIds",
    returnType = "Ljava/util/Set;",
    parameters = emptyList()
)

// Matches com.revenuecat.purchases.hybridcommon.mappers.EntitlementInfosMapperKt.map(EntitlementInfos) -> Map
internal object RevenueCatEntitlementInfosMapperMapFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/hybridcommon/mappers/EntitlementInfosMapperKt;",
    name = "map",
    returnType = "Ljava/util/Map;",
    parameters = listOf("Lcom/revenuecat/purchases/EntitlementInfos;")
)
