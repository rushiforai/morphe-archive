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
 * `MainActivity.w()`: shows the welcome dialog ("Congratulations! You've chosen the best radio experience in the
 * world!", with the data sharing notice) every launch until its button is tapped. It reads the
 * `pref_tops_menu_dialog_displayed` flag and shows the fragment tagged `TOPS_MENU_DIALOG`.
 */
private val showWelcomeDialogFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf(),
    strings = listOf("pref_tops_menu_dialog_displayed", "TOPS_MENU_DIALOG"),
)

@Suppress("unused")
val hideWelcomeScreenPatch = patch(
    name = "Hide welcome screen",
    description = "Removes the welcome dialog that shows the data sharing notice on every launch.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RADIO_ID)
    category("Feature")

    execute {
        showWelcomeDialogFingerprint.method.addInstructions(0, "return-void")
    }
}
