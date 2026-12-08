package app.morphe.patches.pokecardex.plus

import app.morphe.patcher.Fingerprint

/**
 * Matches the EntitlementUtils method that turns RevenueCat's customer info
 * into the app's EntitlementStatus (isPro, isPlus, periodType, isFromIos).
 * Every screen that checks for Plus or Pro gets its status from here.
 *
 * Matched by its signature and the Plus entitlement key rather than its
 * obfuscated name (`a()` in 8.20.2).
 */
object EntitlementStatusFingerprint : Fingerprint(
    definingClass = "Lcom/application/pokecardex/billing/EntitlementUtils;",
    returnType = "Lcom/application/pokecardex/billing/EntitlementStatus;",
    parameters = listOf("Lcom/revenuecat/purchases/CustomerInfo;"),
    strings = listOf("pokecardex_plus_cross"),
)
