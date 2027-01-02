/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.moovit

import app.fakh.patches.moovit.shared.Constants.COMPATIBILITY_MOOVIT
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

/** The Compose section that displays the server's web links in the menu. */
private val menuWebPagesFingerprint = Fingerprint(
    returnType = "V",
    strings = listOf("web_pages_menu_section_item"),
    custom = { method, _ -> method.parameterTypes.size == 6 && method.parameterTypes[1].toString() == "J" },
)

@Suppress("unused")
val hideMenuWebLinksPatch = bytecodePatch(
    name = "Hide menu web links",
    description = "Removes the web links the server adds to the menu, such as the eSIM offer and Improve your city.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MOOVIT)
    category("Ads & promotions")

    execute {
        menuWebPagesFingerprint.method.addInstructions(0, "return-void")
    }
}
