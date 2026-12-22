package com.nth.patches.overdrop.pro

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.nth.patches.overdrop.shared.OverdropConstants.COMPATIBILITY_OVERDROP

@Suppress("unused")
val overdropProPatch = patch(
    name = "Unlock Overdrop Pro",
    description = "Unlocks Pro features, premium weather providers, themes, and widgets in Overdrop - Weather & Widgets.",
    default = true
) {
    compatibleWith(COMPATIBILITY_OVERDROP)

    execute {
        // Find entitlementActive(timestamp: Long): Boolean dynamically from EntitlementState class
        val entitlementActiveMethod = OverdropEntitlementStateFingerprint.classDef.methods.first { method ->
            method.parameterTypes == listOf("J") && method.returnType == "Z"
        }

        // Force entitlementActive -> true
        entitlementActiveMethod.returnEarly(true)
    }
}
