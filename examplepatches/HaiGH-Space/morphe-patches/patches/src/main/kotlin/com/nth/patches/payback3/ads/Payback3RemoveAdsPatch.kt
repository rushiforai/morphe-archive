package com.nth.patches.payback3.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.nth.patches.payback3.shared.Payback3Constants.COMPATIBILITY_PAYBACK3
import com.nth.patches.shared.misc.pairip.licensecheck.removePairipProtectionPatch

@Suppress("unused")
val payback3RemoveAdsPatch = patch(
    name = "Remove Ads",
    description = "Completely removes and disables all interstitial, banner, and rewarded ads in Payback 3.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PAYBACK3)
    dependsOn(removePairipProtectionPatch)

    execute {
        // 1. Force adsAllowed() to return false (disables ad SDK init & privacy popups)
        try {
            Payback3AdsAllowedFingerprint.method.addInstructions(
                0,
                """
                    const/4 t0, 0x0
                    return t0
                """.trimIndent()
            )
        } catch (_: Throwable) {
        }

        // 2. Prevent interstitial ads from showing
        try {
            Payback3ShowInterstitialFingerprint.method.addInstructions(
                0,
                """
                    return-void
                """.trimIndent()
            )
        } catch (_: Throwable) {
        }

        // 3. Disable ad requests and updates
        try {
            Payback3RequestInterstitialFingerprint.method.addInstructions(
                0,
                """
                    return-void
                """.trimIndent()
            )
        } catch (_: Throwable) {
        }

        try {
            Payback3RequestRewardedFingerprint.method.addInstructions(
                0,
                """
                    return-void
                """.trimIndent()
            )
        } catch (_: Throwable) {
        }

        try {
            Payback3UpdateAdAllowedFingerprint.method.addInstructions(
                0,
                """
                    return-void
                """.trimIndent()
            )
        } catch (_: Throwable) {
        }
    }
}
