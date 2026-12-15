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
// Clamp camera zoom to hardware range.

package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.LocketCameraSetZoomRatioFingerprint
import me.toidicakhia.patches.locket.LocketZoomControllerInitFingerprint
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val CAMERA_ZOOM =
    "Lme/toidicakhia/extension/locket/camera/LocketCameraZoom;"

@Suppress("unused")
val locketCameraZoomClampPatch = bytecodePatch(
    name = "Clamp camera zoom to hardware range",
    description = "Clamps every camera zoom request to the active lens's reported " +
        "minimum and maximum so an out-of-range level cannot freeze the preview.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    extendWith("extensions/extension.mpe")

    execute {

        LocketCameraSetZoomRatioFingerprint.matchSingle().method.apply {
        // 🐉 camera-zoom-clamp-0455f9
            addInstructions(
                0,
                """
                    iget-object v0, p0, Lzz1;->i:Lvtg;
                    iget v0, v0, Lvtg;->d:F
                    iget-object v1, p0, Lzz1;->i:Lvtg;
                    iget v1, v1, Lvtg;->e:F
                    invoke-static {p0, v0, v1}, $CAMERA_ZOOM->captureActive(Ljava/lang/Object;FF)V
                    invoke-static {p1, v0, v1}, $CAMERA_ZOOM->clampRatio(FFF)F
                    move-result p1
                """.trimIndent()
            )
        }

        LocketZoomControllerInitFingerprint.matchSingle().method.apply {
            addInstructions(
                implementation!!.instructions.size - 1,
                """
                    iget v11, p8, Lvtg;->d:F
                    iget v12, p8, Lvtg;->e:F
                    invoke-static {p0, v11, v12}, $CAMERA_ZOOM->capture(Ljava/lang/Object;FF)V
                """.trimIndent()
            )
        }
    }
}
