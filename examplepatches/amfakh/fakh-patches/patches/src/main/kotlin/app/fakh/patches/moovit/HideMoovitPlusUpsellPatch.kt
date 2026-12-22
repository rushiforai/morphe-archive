/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.moovit

import app.fakh.patches.moovit.shared.Constants.COMPATIBILITY_MOOVIT
import app.morphe.patcher.patch.patch

@Suppress("unused")
val hideMoovitPlusUpsellPatch = patch(
    name = "Hide Moovit+ upsell",
    description = "Removes the My Moovit+ banner and the Ad-Free Version item from the menu, and the Moovit+ tab from the navigation bar.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MOOVIT)
    category("Ads & promotions")
    dependsOn(hideMoovitPlusBannerPatch, hideMoovitPlusTabPatch)
}
