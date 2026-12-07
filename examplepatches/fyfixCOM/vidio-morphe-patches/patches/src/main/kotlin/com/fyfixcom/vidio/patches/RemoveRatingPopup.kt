package com.fyfixcom.vidio.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.fyfixcom.vidio.patches.shared.COMPATIBILITY_VIDIO

/**
 * Removes the "Rate us" bottom sheet (`bottom_sheet_app_rating`).
 *
 * The sheet is shown from exactly two places, each with its own dedicated
 * method, so returning early from both is enough:
 *  - [RatePopupAfterPaymentFingerprint] (`cce.a()`) — after a successful
 *    payment (bundle "condition.key" = "success_payment").
 *  - [MainActivityRatePromptFingerprint] (`MainActivity` prompt `A()`) — the
 *    periodic home-screen prompt, gated by its own condition flag.
 *
 * The rest of the app (including the rate card on the profile page) is
 * untouched.
 */
@Suppress("unused")
val removeRatingPopupPatch = bytecodePatch(
    name = "Remove rating popup",
    description = "Removes the \"Rate us\" bottom sheet shown on the home screen and after payments. Original APK: https://www.vidio.com/",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VIDIO)

    execute {
        RatePopupAfterPaymentFingerprint.method.addInstructions(
            0,
            """
                return-void
            """,
        )

        MainActivityRatePromptFingerprint.method.addInstructions(
            0,
            """
                return-void
            """,
        )
    }
}
