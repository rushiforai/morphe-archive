/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.airvisual

import app.fakh.patches.airvisual.shared.Constants.COMPATIBILITY_AIRVISUAL
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch

/** The rating dialog checks the opening count and the Korean locale before creating either dialog. */
private val ratingDialogFingerprint = Fingerprint(
    definingClass = "Lcom/airvisual/ui/activity/MainActivity;",
    name = "showingRatingDialog",
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("ko"),
)

@Suppress("unused")
val hideRatingPopupPatch = patch(
    name = "Hide rating popup",
    description = "Removes the popup asking for feedback and an app rating.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_AIRVISUAL)
    category("Feature")

    execute {
        ratingDialogFingerprint.method.addInstruction(0, "return-void")
    }
}
