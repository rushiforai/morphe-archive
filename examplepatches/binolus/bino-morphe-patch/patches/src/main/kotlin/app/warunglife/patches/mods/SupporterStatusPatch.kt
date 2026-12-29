/*
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.warunglife.patches.mods

import app.warunglife.patches.shared.Constants.COMPATIBILITY_WARUNGLIFE
import app.warunglife.patches.shared.editGameScript
import app.warunglife.patches.shared.gameScriptPatch
import app.morphe.patcher.patch.rawResourcePatch

@Suppress("unused")
val warungLifeSupporterStatusPatch = rawResourcePatch(
    name = "Warga Peduli status (local)",
    description = "Turns on the local supporter status (gold shop name, supporter code). The Warga Peduli " +
        "title on the online board is decided by the server and is not changed.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WARUNGLIFE)
    category("Mods")
    dependsOn(gameScriptPatch)

    execute {
        editGameScript { script -> script.forceSupporterStatus() }
    }
}
