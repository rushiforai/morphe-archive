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
// Flashlight toggle.

package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val FLASHLIGHT =
    "Lme/toidicakhia/extension/locket/camera/LocketFlashlight;"

@Suppress("unused")
val locketFlashlightPatch = bytecodePatch(
    name = "Flashlight toggle",
    description = "Keeps the LED torch on while the camera is open. " +
        "Controlled by a Locket Extra switch (off by default).",
    default = false
) {
// 🐉 flashlight-patch-b6fd06
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markFlashlightPatchApplied()V")
        }

        LocketMainActivityOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {p0}, $FLASHLIGHT->apply(Landroid/app/Activity;)V")
        }
    }
}
