/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.rbtv

import app.fakh.patches.rbtv.shared.Constants.COMPATIBILITY_RBTV
import app.fakh.patches.fctv.shared.Constants.COMPATIBILITY_FCTV
import app.fakh.patches.rbtv.shared.fixSignatureCheckPatch
import app.fakh.patches.shared.firebase.firebaseManifestPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

private val postEvent = Fingerprint(
    definingClass = "Lcom/rblive/common/utils/GA;",
    name = "postEvent",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Landroid/os/Bundle;"),
)

@Suppress("unused")
val disableAnalyticsPatch = patch(
    name = "Disable analytics",
    description = "Stops Google Analytics events and turns off Firebase Analytics, Crashlytics, Performance and Sessions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RBTV, COMPATIBILITY_FCTV)
    category("Privacy")
    dependsOn(fixSignatureCheckPatch, firebaseManifestPatch())

    execute {
        postEvent.method.addInstructions(0, "return-void")
    }
}
