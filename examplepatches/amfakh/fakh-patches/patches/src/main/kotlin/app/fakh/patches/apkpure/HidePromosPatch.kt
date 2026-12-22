/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.apkpure

import app.fakh.patches.apkpure.shared.Constants.COMPATIBILITY_APKPURE
import app.morphe.patcher.patch.patch

@Suppress("unused")
val hidePromosPatch = patch(
    name = "Hide promos",
    description = "Removes APKPure's own promotions: promo popups, the floating promo, the Must-Have Apps popup, the Exploring card, the game tools card, the Game Discount banner and Weekly Recommend Apps.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_APKPURE)
    category("Ads")
    dependsOn(
        hidePromoPopupsPatch,
        hideFloatingPromoPatch,
        hideMustHaveAppsPopupPatch,
        hideExploringCardPatch,
        hideGameToolsCardPatch,
        hideMePromosPatch,
        hideManageRecommendationsPatch,
    )
}
