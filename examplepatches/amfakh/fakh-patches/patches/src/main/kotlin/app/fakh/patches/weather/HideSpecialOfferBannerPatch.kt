/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.weather

import app.fakh.patches.weather.shared.Constants.COMPATIBILITY_WEATHER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

private val premiumPerksCardFingerprint = Fingerprint(
    returnType = "V",
    custom = { method, owner ->
        owner.type == "Lcom/weather/corgikit/sdui/rendernodes/premiumperks/PremiumPerksCardModuleKt;" &&
            method.name == "PremiumPerksCardModule"
    },
)

@Suppress("unused")
val hideSpecialOfferBannerPatch = patch(
    name = "Hide special offer banner",
    description = "Removes the Premium perks partners banner.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WEATHER)
    category("Ads")

    execute {
        premiumPerksCardFingerprint.method.addInstructions(0, "return-void")
    }
}
