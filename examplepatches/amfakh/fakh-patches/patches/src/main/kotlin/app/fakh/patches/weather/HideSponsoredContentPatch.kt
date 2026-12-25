/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.weather

import app.fakh.patches.weather.shared.Constants.COMPATIBILITY_WEATHER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

private val sponsoredRecommendationsFingerprint = Fingerprint(
    returnType = "V",
    custom = { method, owner ->
        owner.type == "Lcom/weather/corgikit/sdui/rendernodes/taboola/TaboolaModuleKt;" &&
            method.name == "TaboolaModule"
    },
)

private val wellbeingSponsorSlotFingerprint = Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    custom = { method, owner ->
        owner.type == "Lcom/weather/corgikit/sdui/rendernodes/wellbeing/WellBeingCardData;" &&
            method.name == "getSpotlightAd"
    },
)

@Suppress("unused")
val hideSponsoredContentPatch = patch(
    name = "Hide sponsored content",
    description = "Removes Taboola recommendations and sponsored placements in Well-being.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WEATHER)
    category("Ads")

    execute {
        sponsoredRecommendationsFingerprint.method.addInstructions(0, "return-void")
        wellbeingSponsorSlotFingerprint.method.addInstructions(0, "const/4 v0, 0x0\nreturn-object v0")
    }
}
