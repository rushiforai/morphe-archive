package com.nth.patches.endel.premium

import app.morphe.patcher.Fingerprint

/**
 * Fingerprints for unlocking Endel Premium features.
 */

/**
 * Root API mapper fingerprint matching Models_ApiKt.licenseState(ResponseV4SubscriptionInfo).
 */
object EndelModelsApiLicenseStateFingerprint : Fingerprint(
    definingClass = "Lcom/endel/endel/models/Models_ApiKt;",
    name = "licenseState",
    returnType = "Lcom/endel/endel/models/LicenseState;",
    parameters = listOf("Lio/swagger/client/model/ResponseV4SubscriptionInfo;")
)

/**
 * Root API mapper fingerprint matching Models_ApiKt.getLicenseType(ResponseV4SubscriptionInfo$TypeEnum).
 */
object EndelModelsApiGetLicenseTypeFingerprint : Fingerprint(
    definingClass = "Lcom/endel/endel/models/Models_ApiKt;",
    name = "getLicenseType",
    returnType = "Lcom/endel/endel/models/LicenseType;",
    parameters = listOf("Lio/swagger/client/model/ResponseV4SubscriptionInfo\$TypeEnum;")
)

/**
 * Root User model getter fingerprint matching User.getLicenseState().
 */
object EndelUserGetLicenseStateFingerprint : Fingerprint(
    definingClass = "Lcom/endel/endel/models/User;",
    name = "getLicenseState",
    returnType = "Lcom/endel/endel/models/LicenseState;",
    parameters = emptyList()
)

/**
 * Fingerprint matching LicenseState.getType() method.
 */
object EndelLicenseStateGetTypeFingerprint : Fingerprint(
    definingClass = "Lcom/endel/endel/models/LicenseState;",
    name = "getType",
    returnType = "Lcom/endel/endel/models/LicenseType;",
    parameters = emptyList()
)

/**
 * Fingerprint matching LicenseState.getStore() method.
 */
object EndelLicenseStateGetStoreFingerprint : Fingerprint(
    definingClass = "Lcom/endel/endel/models/LicenseState;",
    name = "getStore",
    returnType = "Lcom/endel/endel/models/LicenseStore;",
    parameters = emptyList()
)

/**
 * Fingerprint matching LicenseState.getValidUntilMs() method.
 */
object EndelLicenseStateGetValidUntilMsFingerprint : Fingerprint(
    definingClass = "Lcom/endel/endel/models/LicenseState;",
    name = "getValidUntilMs",
    returnType = "Ljava/lang/Long;",
    parameters = emptyList()
)

/**
 * Fingerprint matching LicenseStateKt.isSubscribed(LicenseState) method.
 */
object EndelLicenseStateIsSubscribedFingerprint : Fingerprint(
    definingClass = "Lcom/endel/endel/models/LicenseStateKt;",
    name = "isSubscribed",
    returnType = "Z",
    parameters = listOf("Lcom/endel/endel/models/LicenseState;")
)

/**
 * Fingerprint matching LicenseStateKt.isPaid(LicenseState) method.
 */
object EndelLicenseStateIsPaidFingerprint : Fingerprint(
    definingClass = "Lcom/endel/endel/models/LicenseStateKt;",
    name = "isPaid",
    returnType = "Z",
    parameters = listOf("Lcom/endel/endel/models/LicenseState;")
)

/**
 * Fingerprint matching RevenueCat EntitlementInfo.isActive() method.
 */
object EndelRevenueCatEntitlementInfoIsActiveFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/EntitlementInfo;",
    name = "isActive",
    returnType = "Z",
    parameters = emptyList()
)
