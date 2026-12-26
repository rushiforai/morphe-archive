package com.nth.patches.translator.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.nth.patches.shared.misc.pairip.vmintegrity.bypassPairipIntegrityPatch
import com.nth.patches.translator.shared.TranslatorConstants.COMPATIBILITY_TRANSLATOR

@Suppress("unused")
val translatorPremiumPatch = patch(
    name = "Unlock Pro+",
    description = "Unlocks full Pro+ local features, Pro+ monthly/yearly subscription tiers, and ad-free experience for Niven Translator.",
    default = true
) {
    compatibleWith(COMPATIBILITY_TRANSLATOR)
    dependsOn(bypassPairipIntegrityPatch())

    execute {
        // 1. Force BillingStatus.b() to always return true (VIP / Premium active)
        TranslatorBillingStatusIsVipFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent()
        )

        // 2. Force BillingStatus.g() to always return true (Pro+ subscription tier active)
        TranslatorBillingStatusIsProPlusFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent()
        )
    }
}
