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
// One photo from the back and front cameras.

package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val DUAL_CAMERA = "Lme/toidicakhia/extension/locket/camera/LocketDualCamera;"

@Suppress("unused")
val locketDualCameraPatch = patch(
    name = "Dual camera",
    description = "Adds a viewfinder tool that takes one photo with the back and front cameras, " +
        "with a small picture you can move or swap. Photos only.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch, locketCaptureBridgePatch, locketViewfinderDrawerPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.addInstruction(
            1,
            "invoke-static {}, $SETTINGS->markDualCameraPatchApplied()V",
        )
        LocketCameraBindFingerprint.matchSingle().method.apply {
            requireLocalRegisters(this, 1, "Lza2;.w")
            addInstructions(
                0,
                """
                    invoke-static/range {p0 .. p0}, $DUAL_CAMERA->shouldSuppressLocketCamera(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :allow_bind
                    return-void
                    :allow_bind
                    nop
                """.trimIndent(),
            )
        }
    }
}
