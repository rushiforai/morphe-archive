/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.rbtv

import app.fakh.patches.rbtv.shared.Constants.COMPATIBILITY_RBTV
import app.fakh.patches.rbtv.shared.signatureCheckPatch
import app.fakh.patches.shared.firebase.firebaseManifestPatch
import app.morphe.patcher.patch.patch

@Suppress("unused")
val disableAnalyticsPatch = patch(
    name = "Disable analytics",
    description = "Turns off Firebase Analytics, Crashlytics, Performance and Sessions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RBTV)
    category("Privacy")
    dependsOn(signatureCheckPatch, firebaseManifestPatch())
}
