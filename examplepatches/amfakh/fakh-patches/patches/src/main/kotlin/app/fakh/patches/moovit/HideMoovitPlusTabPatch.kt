/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.moovit

import app.fakh.patches.moovit.shared.Constants.COMPATIBILITY_MOOVIT
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.bytecodePatch

/** The home tab filter: true keeps a tab in the navigation bar. It reads the Moovit+ tab's field to check its server flag. */
private val tabFilterFingerprint = Fingerprint(
    returnType = "Z",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(fieldAccess(definingClass = "Lcom/moovit/app/home/tab/HomeTab;", name = "MOOVIT_PLUS")),
    custom = { method, _ -> method.name == "E" },
)

@Suppress("unused")
val hideMoovitPlusTabPatch = bytecodePatch(
    name = "Hide Moovit+ tab",
    description = "Removes the Moovit+ tab from the navigation bar.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MOOVIT)
    category("Navigation bar")

    execute {
        tabFilterFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lcom/moovit/app/home/tab/HomeTab;->MOOVIT_PLUS:Lcom/moovit/app/home/tab/HomeTab;
                if-ne p1, v0, :keep
                const/4 v0, 0x0
                return v0
                :keep
                nop
            """,
        )
    }
}
