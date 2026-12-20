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
// Camera zoom picker.

package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.LocketCameraStateInitFingerprint
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainActivityOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketZoomButtonFingerprint
import me.toidicakhia.patches.locket.lastReturnVoidIndex
import me.toidicakhia.patches.locket.locketCameraControlsPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val ZOOM_PICKER =
    "Lme/toidicakhia/extension/locket/camera/LocketZoomPicker;"
private const val CAMERA_CONTROLS =
    "Lme/toidicakhia/extension/locket/camera/LocketCameraControls;"

@Suppress("unused")
val locketZoomPickerPatch = bytecodePatch(
    name = "Camera zoom picker",
    description = "Shows Locket's camera zoom button on every device. Tapping it cycles " +
            "through 0.5x, 1x, 2x, 3x and 5x (limited to the zoom range your camera " +
            "reports), wrapping back to the first ratio after the highest; " +
            "pinch-to-zoom still works continuously.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketCameraZoomClampPatch, locketCameraControlsPatch)
    extendWith("extensions/extension.mpe")

    execute {

        val onCreate = LocketMainActivityOnCreateFingerprint.matchSingle().method
        // 🐉 zoom-picker-patch-24eb15
        val returnIndex = lastReturnVoidIndex(onCreate, "MainActivity.onCreate")
        onCreate.addInstruction(
            returnIndex,
            // Range form: p0 is v16 in MainActivity.onCreate (.locals 16) in 2.5.1.
            "invoke-static/range {p0 .. p0}, $ZOOM_PICKER->install(Landroid/app/Activity;)V"
        )

        // Capture stock zoom/ultrawide toggle callback (p5) and CameraZoom fallback (p0)
        // before suppressing the stock Compose zoom pill. Lra2.a has regs=25 (p0=v17, p5=v22).
        LocketZoomButtonFingerprint.matchSingle().method.apply {
            addInstructions(
                0,
                """
                    invoke-static/range {p5 .. p5}, $CAMERA_CONTROLS->captureZoomToggleCallback(Ljava/lang/Object;)V
                    invoke-static/range {p0 .. p0}, $CAMERA_CONTROLS->captureZoomFallback(Ljava/lang/Object;)V
                    return-void
                """.trimIndent()
            )
        }

        // Capture Lb72 standaloneUltrawide (p10: Boolean?), ultrawideBound (p11: boolean),
        // and zoom state fallback (p9: Lma2).
        LocketCameraStateInitFingerprint.matchSingle().method.apply {
            addInstructions(
                0,
                """
                    invoke-static/range {p10 .. p11}, $CAMERA_CONTROLS->captureUltrawideState(Ljava/lang/Boolean;Z)V
                    invoke-static/range {p9 .. p9}, $CAMERA_CONTROLS->captureZoomFallback(Ljava/lang/Object;)V
                """.trimIndent()
            )
        }
    }
}
