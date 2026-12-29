/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.warunglife.patches.mods

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.stringOption
import app.warunglife.patches.shared.Constants.COMPATIBILITY_WARUNGLIFE
import app.warunglife.patches.shared.editGameScript
import app.warunglife.patches.shared.gameScriptPatch

@Suppress("unused")
val warungLifeLegendaryFishPatch = rawResourcePatch(
    name = "Legendary fish chance",
    description = "Makes the legendary fish (Ikan dewa) bite more often than the usual 0.6% of catches.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WARUNGLIFE)
    category("Mods")
    dependsOn(gameScriptPatch)

    // A string option, not intOption(required = true): Morphe Manager restores a cleared/invalid
    // required numeric field to its default, which makes retyping another percent impossible.
    // The 1-100 validation happens at patch time instead, with a clear error.
    val chance = stringOption(
        key = "chance",
        default = "75",
        title = "Chance (%)",
        description = "The chance in percent (1-100) that a fish that bites is the legendary fish. The game's own " +
            "chance is 0.6%.",
        required = true,
    )

    execute {
        val percent = chance.value?.trim()?.toIntOrNull()
            ?: throw PatchException("Legendary fish chance must be a whole percent between 1 and 100.")
        if (percent !in 1..100) {
            throw PatchException("Legendary fish chance must be a whole percent between 1 and 100.")
        }
        editGameScript { script -> script.setLegendaryChance(percent) }
    }
}
