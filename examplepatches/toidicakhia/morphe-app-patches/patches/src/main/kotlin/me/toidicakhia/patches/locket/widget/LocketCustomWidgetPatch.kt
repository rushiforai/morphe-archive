/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * Copyright (C) 2026 RyuuseiAkira (https://github.com/RyuuseiAkira/locket-patches)
 * Copyright (C) 2026 toidicakhia
 * Modified by https://github.com/toidicakhia/morphe-app-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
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
// Custom home screen widget.

package me.toidicakhia.patches.locket.widget

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketWidgetRenderFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val CUSTOM_WIDGET = "Lme/toidicakhia/extension/locket/widget/LocketCustomWidget;"

@Suppress("unused")
val locketCustomWidgetPatch = bytecodePatch(
    name = "Custom home screen widget",
    description = "Hides captions, sender avatar, badges/streak, or decorative frames on the " +
            "home-screen widget, and optionally adds a frosted privacy blur. Configure in Locket Extra.",
    default = false
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.WIDGET)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markCustomWidgetPatchApplied()V")
        }

        val renderMethod = LocketWidgetRenderFingerprint.matchSingle().method
        val implementation = renderMethod.implementation
            ?: throw PatchException("Widget render method has no mutable implementation.")
        val parameterRegisters = 1 + renderMethod.parameters.sumOf {
            if (it.type == "J" || it.type == "D") 2 else 1
        }
        val localRegisters = implementation.registerCount - parameterRegisters
        if (localRegisters < 2) {
            throw PatchException(
                "Expected at least 2 local registers in widget renderer, found $localRegisters."
            )
        }

        renderMethod.addInstructions(
            0,
            """
                iget-object v0, p0, Lurg;->a:Landroid/content/Context;
                invoke-static {v0, p2}, $CUSTOM_WIDGET->transformPresentation(Landroid/content/Context;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v1
                check-cast v1, Lzqg;
                move-object p2, v1
                invoke-static {v0, p3}, $CUSTOM_WIDGET->transformImages(Landroid/content/Context;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v1
                check-cast v1, Lnqg;
                move-object p3, v1
            """.trimIndent()
        )
    }
}
