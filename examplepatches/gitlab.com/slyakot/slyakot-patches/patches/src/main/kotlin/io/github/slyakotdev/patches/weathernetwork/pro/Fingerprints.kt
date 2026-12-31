package io.github.slyakotdev.patches.weathernetwork.pro

import app.morphe.patcher.Fingerprint

/**
 * The RevenueCat ad-free entitlement getter in 7.18.1.11215 (`Lvm/a;->e()Z`).
 *
 * It returns the `d` flag set from the `ad-free` entitlement in the CustomerInfo
 * callback. The whole UI (banner, "Ad-Free" button, ad test seam, drawer/detail
 * layouts) reads this single getter to decide whether the user is ad-free.
 */
object AdFreeEntitlementFingerprint : Fingerprint(
    definingClass = "Lvm/a;",
    name = "e",
    parameters = emptyList(),
    returnType = "Z",
)
