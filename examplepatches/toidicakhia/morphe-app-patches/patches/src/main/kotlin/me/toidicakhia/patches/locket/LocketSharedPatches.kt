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
// Shared internal Locket patches.

package me.toidicakhia.patches.locket

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val CAMERA_CONTROLS =
    "Lme/toidicakhia/extension/locket/camera/LocketCameraControls;"

internal val locketSettingsInitPatch = bytecodePatch(
    description = "Initializes LocketSettings when LocketApplication starts."
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
        }
    }
}

internal val locketCameraControlsPatch = bytecodePatch(
    description = "Forwards camera control visibility updates to LocketCameraControls."
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        LocketCameraControlVisibilityFingerprint.matchSingle().method.apply {
            addInstruction(
                0,
                "invoke-static {p0, p3}, $CAMERA_CONTROLS->onCameraControlVisibility(ZLjava/lang/Object;)V"
            )
        }
    }
}
