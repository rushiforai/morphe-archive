/*
 * Copyright (C) 2026 toidicakhia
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
// Shared factories for marker-only config-toggle and activity-hook Locket patches.

package me.toidicakhia.patches.locket

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

internal fun locketMarkerPatch(
    name: String,
    description: String,
    category: String,
    markMethod: String,
    default: Boolean = true,
    includeExtraMenu: Boolean = true,
    extraDependencies: List<Patch<*>> = emptyList(),
): BytecodePatch = bytecodePatch(
    name = name,
    description = description,
    default = default,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(category)
    val dependencies = buildList<Patch<*>> {
        add(locketSettingsInitPatch)
        if (includeExtraMenu) {
            add(locketExtraMenuPatch)
        }
        addAll(extraDependencies)
    }
    dependsOn(*dependencies.toTypedArray())
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->$markMethod()V")
        }
    }
}

internal fun locketConfigTogglePatch(
    name: String,
    description: String,
    category: String,
    markMethod: String,
    default: Boolean = true,
    extraDependencies: List<Patch<*>> = emptyList(),
): BytecodePatch = locketMarkerPatch(
    name = name,
    description = description,
    category = category,
    markMethod = markMethod,
    default = default,
    includeExtraMenu = true,
    extraDependencies = listOf(locketConfigConstantsPatch) + extraDependencies,
)

internal fun locketActivityHookPatch(
    name: String,
    description: String,
    category: String,
    markMethod: String,
    helperClass: String,
    default: Boolean = true,
    extraDependencies: List<Patch<*>> = emptyList(),
): BytecodePatch = bytecodePatch(
    name = name,
    description = description,
    default = default,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(category)
    dependsOn(
        *(listOf(locketSettingsInitPatch, locketExtraMenuPatch) + extraDependencies)
            .toTypedArray(),
    )
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->$markMethod()V")
        }
        LocketMainActivityOnCreateFingerprint.matchSingle().method.apply {
            // Range form required: MainActivity.onCreate has .locals 16 in Locket
            // 2.5.1, so p0 is v16 and cannot be encoded in the 4-bit {p0} form.
            // Strict smali (patcher >= 2.9) rejects that instead of widening it.
            addInstruction(1, "invoke-static/range {p0 .. p0}, $helperClass->apply(Landroid/app/Activity;)V")
        }
    }
}
