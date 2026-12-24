package com.nth.patches.moneylover.premium

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.nth.patches.moneylover.shared.MoneyLoverConstants.COMPATIBILITY_MONEY_LOVER

@Suppress("unused")
val moneyLoverPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks local Premium features (unlimited wallets & budgets, CSV/Excel export, no ads). Online bank sync (Linked Wallet) requires server-side API.",
    default = true
) {
    compatibleWith(COMPATIBILITY_MONEY_LOVER)

    execute {
        // 1. Root Subscription & Premium check: preference.a.l0()
        //    Unlocks Premium and No-Ads because k0() and m0() delegate directly to l0().
        MoneyLoverIsSubscriptionActiveFingerprint.method.returnEarly(true)

        // 2. Root Linked Wallet check: preference.a.e0()
        MoneyLoverIsSubscriptionLinkWalletActiveFingerprint.method.returnEarly(true)

        // 3. Root BP Feature check: preference.a.b0()
        MoneyLoverIsBpActiveFingerprint.method.returnEarly(true)
    }
}
