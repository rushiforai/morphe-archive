/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.iontv

import app.fakh.patches.iontv.shared.Constants.COMPATIBILITY_IONTV
import app.fakh.patches.shared.firebase.firebaseManifestPatch
import app.morphe.patcher.patch.patch

@Suppress("unused")
val disableAnalyticsPatch = patch(
    name = "Disable analytics",
    description = "Turns off Firebase Analytics, Crashlytics, Performance and Sessions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_IONTV)
    category("Privacy")
    dependsOn(firebaseManifestPatch())
}
