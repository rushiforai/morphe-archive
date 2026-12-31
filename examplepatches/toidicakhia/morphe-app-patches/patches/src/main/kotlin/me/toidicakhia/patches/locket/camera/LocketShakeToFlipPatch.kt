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
package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketFlipButtonInitFingerprint
import me.toidicakhia.patches.locket.lastReturnVoidIndex
import me.toidicakhia.patches.locket.locketActivityHookPatch
import me.toidicakhia.patches.locket.locketCameraControlsPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SHAKE_TO_FLIP = "Lme/toidicakhia/extension/locket/camera/LocketShakeToFlip;"

private val locketFlipCallbackPatch = patch {
    compatibleWith(LOCKET_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        val constructor = LocketFlipButtonInitFingerprint.matchSingle().method
        constructor.addInstruction(
            lastReturnVoidIndex(constructor, "Lhl2;-><init>"),
            "invoke-static/range {p3 .. p5}, $SHAKE_TO_FLIP->captureFlipCallback(Ljava/lang/Object;Ljava/lang/Object;Z)V",
        )
    }
}

@Suppress("unused")
val locketShakeToFlipPatch = locketActivityHookPatch(
    name = "Shake to flip camera",
    description = "Flick your wrist to switch between the front and back cameras. Enable it in Locket Extra.",
    category = LocketCategories.CAMERA,
    markMethod = "markShakeToFlipPatchApplied",
    helperClass = SHAKE_TO_FLIP,
    extraDependencies = listOf(locketCameraControlsPatch, locketFlipCallbackPatch),
)
