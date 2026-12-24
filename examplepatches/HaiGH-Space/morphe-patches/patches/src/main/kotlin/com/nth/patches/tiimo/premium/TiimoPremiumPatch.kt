package com.nth.patches.tiimo.premium

import com.nth.patches.shared.misc.revenuecat.revenueCatUnlockPatch
import com.nth.patches.tiimo.shared.TiimoConstants.COMPATIBILITY_TIIMO

@Suppress("unused")
val tiimoPremiumPatch = revenueCatUnlockPatch(
    compatibility = COMPATIBILITY_TIIMO,
    removePairip = true,
    entitlementKeys = listOf("pro", "premium", "tiimo_pro", "tiimo_premium", "full_access", "default")
)
