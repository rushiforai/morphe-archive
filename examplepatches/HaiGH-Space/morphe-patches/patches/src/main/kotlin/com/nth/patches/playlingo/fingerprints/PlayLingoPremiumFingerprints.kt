package com.nth.patches.playlingo.fingerprints

import app.morphe.patcher.Fingerprint

/**
 * Target fingerprints for PlayLingo Premium / Pro unlock.
 */

// 1. Matches playlingo.android.ProBridge.isActive() -> boolean
object PlayLingoProBridgeIsActiveFingerprint : Fingerprint(
    definingClass = "Lplaylingo/android/ProBridge;",
    name = "isActive",
    returnType = "Z"
)

// 2. Matches playlingo.android.PaywallBridge.getPurchased() -> boolean
object PlayLingoPaywallBridgeGetPurchasedFingerprint : Fingerprint(
    definingClass = "Lplaylingo/android/PaywallBridge;",
    name = "getPurchased",
    returnType = "Z"
)

// 3. Matches playlingo.android.RevenueCat$Companion.customer(CustomerInfo) -> JSONObject
object PlayLingoRevenueCatCustomerFingerprint : Fingerprint(
    definingClass = "Lplaylingo/android/RevenueCat\$Companion;",
    name = "customer",
    parameters = listOf("Lcom/revenuecat/purchases/CustomerInfo;"),
    returnType = "Lorg/json/JSONObject;"
)
