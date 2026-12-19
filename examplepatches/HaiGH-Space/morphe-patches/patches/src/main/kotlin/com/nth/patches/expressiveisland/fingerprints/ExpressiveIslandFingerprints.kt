package com.nth.patches.expressiveisland.fingerprints

import app.morphe.patcher.Fingerprint

/**
 * Target fingerprints for Expressive Island (app.expressiveisland) Pro features unlock.
 */

// 1. Matches ProBillingState#toString() -> String (used to resolve obfuscated ProBillingState class dynamically)
object ExpressiveIslandProBillingStateToStringFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("ProBillingState(isConnected=")
)

// 2. Matches saveBillingCache(boolean, boolean, boolean) -> void (saves Pro status to expressive_island_billing_cache)
object ExpressiveIslandProBillingCacheSaveFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z", "Z", "Z"),
    strings = listOf("expressive_island_billing_cache", "last_known_pro")
)

// 3. Matches checkProProduct(productId) -> boolean (checks if a product ID belongs to monthly or lifetime Pro)
object ExpressiveIslandCheckProProductFingerprint : Fingerprint(
    returnType = "Z",
    strings = listOf("expressive_island_pro_monthly", "expressive_island_pro_lifetime")
)

// 4. Matches checkFreeIntegrationsLimit(...) -> boolean (limits free plan to 2 integrations)
object ExpressiveIslandCheckFreeIntegrationsLimitFingerprint : Fingerprint(
    returnType = "Z",
    strings = listOf("The free plan includes 2 integrations. Upgrade to Pro for unlimited integrations.")
)


