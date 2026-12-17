package com.nth.patches.chesspatterns.fingerprints

import app.morphe.patcher.Fingerprint

/**
 * Fingerprint matching RevenueCat CustomerInfoFactory#buildCustomerInfo method.
 * Injecting active subscription & entitlement JSON into this root factory method
 * automatically populates all native CustomerInfo fields and React Native mappers.
 */
object ChessPatternsCustomerInfoFactoryBuildCustomerInfoFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/common/CustomerInfoFactory;",
    name = "buildCustomerInfo",
    parameters = listOf(
        "Lorg/json/JSONObject;",
        "Ljava/util/Date;",
        "Lcom/revenuecat/purchases/VerificationResult;",
        "Lcom/revenuecat/purchases/CustomerInfoOriginalSource;",
        "Z"
    )
)
