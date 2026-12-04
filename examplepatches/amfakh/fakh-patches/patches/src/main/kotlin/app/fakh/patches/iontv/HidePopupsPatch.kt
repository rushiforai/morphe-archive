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
 * Firebase Remote Config drives three dialogs that `MainActivity` builds itself: the announcement (Saweria and coffee
 * QR), and the mobile and TV startup promos. The methods keep their names (MainActivity is not renamed by R8), and each
 * one only shows a dialog, so returning first leaves nothing half-built.
 */
private fun popup(name: String) = Fingerprint(
    definingClass = "Lcom/ion/tv/MainActivity;",
    name = name,
    returnType = "V",
)

private val POPUPS = listOf(
    popup("checkAndShowAnnouncement"),
    popup("checkAndShowMobileStartupDialog"),
    popup("checkAndShowTvStartupDialog"),
)

@Suppress("unused")
val hidePopupsPatch = patch(
    name = "Hide popups",
    description = "Removes the announcement and promo dialogs shown on startup.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_IONTV)
    category("Feature")

    execute {
        POPUPS.forEach { it.method.addInstruction(0, "return-void") }
    }
}
