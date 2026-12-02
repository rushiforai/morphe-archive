/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakhradio.patches

import app.fakhradio.patches.shared.Constants.COMPATIBILITY_RADIO_ID
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

/**
 * `RaterActivity.onCreate`: the "Do you enjoy using this app?" screen that leads to a store rating request.
 * R8 keeps the activity because the manifest names it.
 */
private val raterOnCreateFingerprint = Fingerprint(
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    custom = { _, classDef -> classDef.type.endsWith("/screens/rater/RaterActivity;") },
)

@Suppress("unused")
val hideRatingPromptPatch = patch(
    name = "Hide rating prompt",
    description = "Removes the \"Do you enjoy using this app?\" screen.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RADIO_ID)
    category("Feature")

    execute {
        val superclass = raterOnCreateFingerprint.classDef.superclass
        raterOnCreateFingerprint.method.addInstructions(
            0,
            """
                invoke-super { p0, p1 }, $superclass->onCreate(Landroid/os/Bundle;)V
                invoke-virtual { p0 }, Landroid/app/Activity;->finish()V
                return-void
            """,
        )
    }
}
