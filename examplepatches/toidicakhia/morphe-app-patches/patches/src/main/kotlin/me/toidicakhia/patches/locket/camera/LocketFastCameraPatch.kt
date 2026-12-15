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
// Faster camera shutter.

package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

@Suppress("unused")
val locketFastCameraPatch = bytecodePatch(
    name = "Faster camera shutter",
    description = "Adds a Locket Extra switch between fast preview-frame capture and a full " +
        "photo. The switch overrides Remote Config camera flags; fast capture may miss " +
        "focus/exposure and loses HDR or low-light quality.",
    default = false
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketCameraSettingsPatch)
    extendWith("extensions/extension.mpe")

    execute {
    // 🐉 fast-camera-patch-81eec6
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markFastCameraPatchApplied()V")
        }
    }
}
