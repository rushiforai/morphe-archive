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
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import me.toidicakhia.patches.locket.*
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
    dependsOn(locketCameraZoomClampPatch)
    extendWith("extensions/extension.mpe")

    execute {

        val onCreate = LocketMainActivityOnCreateFingerprint.matchSingle().method
        val returnIndex = onCreate.implementation!!.instructions
            .indexOfLast { it.opcode == Opcode.RETURN_VOID }
            // 🐉 zoom-picker-patch-24eb15
        onCreate.addInstruction(
            returnIndex,
            "invoke-static {p0}, $ZOOM_PICKER->install(Landroid/app/Activity;)V"
        )

        LocketCameraControlVisibilityFingerprint.matchSingle().method.apply {
            addInstruction(
                0,
                "invoke-static {p0, p3}, $CAMERA_CONTROLS->onCameraControlVisibility(ZLjava/lang/Object;)V"
            )
        }

        LocketZoomButtonFingerprint.matchSingle().method.apply {
            addInstruction(0, "return-void")
        }
    }
}
