/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.fyfix.patches.groundnews.misc.promotions

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.fyfix.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val removePromotionsPatch = patch(
    name = "Remove promotions",
    description = "Removes subscription promotions from the main screen.",
) {
    compatibleWith(AppCompatibilities.GROUND_NEWS)

    execute {
        SubscriptionBannerVisibilityFingerprint.method.returnEarly(false)
    }
}
