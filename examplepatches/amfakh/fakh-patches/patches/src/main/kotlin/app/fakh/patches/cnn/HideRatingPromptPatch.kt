/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.cnn

import app.fakh.patches.cnn.shared.Constants.COMPATIBILITY_CNN
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch

/** The home feed step that does nothing but open the rating sheet when the reader is due for it. */
private object OpenRatingFingerprint : Fingerprint(
    definingClass = "Lcom/cnn/indonesia/feature/presenterlayer/PresenterHomeFeed;",
    name = "openWp",
    returnType = "V",
)

@Suppress("unused")
val hideRatingPromptPatch = patch(
    name = "Hide rating prompt",
    description = "Removes the sheet that asks to rate the app.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CNN)
    category("Feature")

    execute {
        OpenRatingFingerprint.method.addInstruction(0, "return-void")
    }
}
