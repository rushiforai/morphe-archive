/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.fomo

import app.fakh.patches.fomo.shared.Constants.COMPATIBILITY_FOMO
import app.fakh.patches.shared.firebase.firebaseManifestPatch
import app.morphe.patcher.patch.patch

@Suppress("unused")
val disableAnalyticsPatch = patch(
    name = "Disable analytics",
    description = "Turns off Firebase Analytics.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FOMO)
    category("Privacy")
    dependsOn(firebaseManifestPatch())
}
