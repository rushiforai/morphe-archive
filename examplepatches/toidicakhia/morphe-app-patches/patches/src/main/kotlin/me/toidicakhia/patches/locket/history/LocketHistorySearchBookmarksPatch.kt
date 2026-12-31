/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.patches.locket.history

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.LocketActivityResultFingerprint
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.locket.locketSettingsInitPatch
import me.toidicakhia.patches.locket.requireLocalRegisters
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val SCRAPBOOK = "Lme/toidicakhia/extension/locket/history/LocketHistoryScrapbook;"

@Suppress("unused")
val locketHistorySearchBookmarksPatch = patch(
    name = "History search, filters & bookmarks",
    description = "Adds live History & Grid search/filters (caption, overlay, friend, media type, " +
        "date range), Jump to Date in the History viewer, an offline Bookmarks Vault, and floating Viewfinder & History quick-action pills.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.HISTORY)
    dependsOn(locketSettingsInitPatch, locketExtraMenuPatch, locketHistoryBridgePatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markHistorySearchBookmarksPatchApplied()V")
        }
        LocketActivityResultFingerprint.matchSingle().method.apply {
            requireLocalRegisters(this, 1, "Lp93;.onActivityResult")
            addInstructions(
                0,
                """
                    const v0, 0x4c53
                    if-ne p1, v0, :scrapbook_picker_stock
                    invoke-static/range {p0 .. p3}, $SCRAPBOOK->handleActivityResult(Landroid/app/Activity;IILandroid/content/Intent;)Z
                    move-result v0
                    if-eqz v0, :scrapbook_picker_stock
                    return-void
                    :scrapbook_picker_stock
                    nop
                """.trimIndent(),
            )
        }
    }
}
