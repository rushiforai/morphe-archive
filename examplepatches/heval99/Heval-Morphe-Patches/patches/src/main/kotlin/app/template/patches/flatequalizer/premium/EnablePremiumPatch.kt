package app.template.patches.flatequalizer.premium

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_FLATEQUALIZER

@Suppress("unused")
val enablePremiumPatch = bytecodePatch(
    name = "Enable Premium",
    description = "Unlocks Premium features that are checked on the device.",
) {
    compatibleWith(COMPATIBILITY_FLATEQUALIZER)

    execute {
        // 1. The local entitlement flag reads as an active purchase. The app, the PremiumHelper
        // ad gates, the upgrade nags and the billing state flow (re-seeded from this getter after
        // every purchase refresh) all follow it. The stored purchase details stay empty, which every
        // reader of them already handles (that is the normal free-user state).
        ActivePurchaseFlagFingerprint.method.returnEarly(true)
    }
}
