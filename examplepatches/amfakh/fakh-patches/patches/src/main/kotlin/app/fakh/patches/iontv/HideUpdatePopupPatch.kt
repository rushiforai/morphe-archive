/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.iontv

import app.fakh.patches.iontv.shared.Constants.COMPATIBILITY_IONTV
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch

/**
 * `checkAndShowUpdate` compares the remote version code with the app's own and shows the update dialog (which
 * downloads and installs an APK signed with the developer's key, replacing a patched build). It only shows the dialog.
 */
private val updateFingerprint = Fingerprint(
    definingClass = "Lcom/ion/tv/MainActivity;",
    name = "checkAndShowUpdate",
    returnType = "V",
)

@Suppress("unused")
val hideUpdatePopupPatch = patch(
    name = "Hide update popup",
    description = "Removes the update dialog, so the app never offers to replace a patched build.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_IONTV)
    category("Feature")

    execute {
        updateFingerprint.method.addInstruction(0, "return-void")
    }
}
