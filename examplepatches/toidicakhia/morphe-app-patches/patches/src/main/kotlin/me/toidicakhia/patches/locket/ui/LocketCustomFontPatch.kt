/*
 * Copyright (C) 2026 toidicakhia
 * Copyright (C) 2026 RyuuseiAkira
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
// Custom font.

package me.toidicakhia.patches.locket.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.LocketActivityResultFingerprint
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketResourceFontFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.locket.requireLocalRegisters
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val FONTS = "Lme/toidicakhia/extension/locket/LocketFonts;"

@Suppress("unused")
val locketCustomFontPatch = bytecodePatch(
    name = "Custom font",
    description = "Replaces Locket's text with a system font or imported .ttf/.otf font file " +
        "chosen in Locket Extra. Keeps Proxima Soft until you pick a font; applies after restart.",
    default = false,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.APPEARANCE)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // 🐉 custom-font-patch-3bdecc
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markCustomFontPatchApplied()V")
        }

        LocketResourceFontFingerprint.matchSingle().method.apply {
            requireLocalRegisters(this, 1, "Ln00;.d")
            addInstructions(
                0,
                """
                    invoke-static/range {p1 .. p1}, $FONTS->overrideForResource(Ljava/lang/Object;)Landroid/graphics/Typeface;
                    move-result-object v0
                    if-eqz v0, :stock
                    return-object v0
                    :stock
                    nop
                """.trimIndent(),
            )
        }

        // Route SAF .ttf/.otf font picker result (requestCode 0x4C46) through ComponentActivity
        // onActivityResult so no extra manifest <activity> entry is required.
        LocketActivityResultFingerprint.matchSingle().method.apply {
            requireLocalRegisters(this, 1, "Lp93;.onActivityResult")
            addInstructions(
                0,
                """
                    const v0, 0x4c46
                    if-ne p1, v0, :custom_font_picker_stock
                    invoke-static/range {p1 .. p3}, $FONTS->handleActivityResult(IILandroid/content/Intent;)Z
                    move-result v0
                    if-eqz v0, :custom_font_picker_stock
                    return-void
                    :custom_font_picker_stock
                    nop
                """.trimIndent(),
            )
        }
    }
}
