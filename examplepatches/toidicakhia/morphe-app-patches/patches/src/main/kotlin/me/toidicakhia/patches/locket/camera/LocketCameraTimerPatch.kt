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
// Adds a self-timer countdown that intercepts the main shutter when armed.

package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainActivityOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketShutterRowFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.locket.locketCameraControlsPatch
import me.toidicakhia.patches.locket.locketSettingsInitPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val TIMER = "Lme/toidicakhia/extension/locket/camera/LocketTimer;"

@Suppress("unused")
val locketCameraTimerPatch = bytecodePatch(
    name = "Camera timer",
    description = "Arms a 3s, 5s, or 10s self-timer from the viewfinder drawer or Locket Extra. " +
        "Tapping the main shutter starts a cancellable countdown before capturing. " +
        "Controlled by a Locket Extra switch (off by default).",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketSettingsInitPatch, locketExtraMenuPatch, locketCameraControlsPatch, locketViewfinderDrawerPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.addInstruction(1,
            "invoke-static {}, $SETTINGS->markCameraTimerPatchApplied()V")

        LocketMainActivityOnCreateFingerprint.matchSingle().method.addInstruction(
            1,
            // Range form required: MainActivity.onCreate has .locals 16, so p0 is v16.
            "invoke-static/range {p0 .. p0}, $TIMER->apply(Landroid/app/Activity;)V",
        )

        // Wrap Lsm2;.a photo (p2) and video (p5) shutter Function1 callbacks at the first stock
        // MOVE_FROM16 instruction (after LocketCompactCameraPreviewPatch's captureShutterRow +
        // isCoverLayout guard regardless of patch order), where v0 and v1 are dead.
        val shutterMethod = LocketShutterRowFingerprint.matchSingle().method
        val insertIndex = shutterMethod.instructions.toList().indexOfFirst {
            it.opcode == Opcode.MOVE_FROM16
        }
        if (insertIndex < 0) {
            throw PatchException("Could not locate initial MOVE_FROM16 in Lsm2;.a for camera timer hook.")
        }
        shutterMethod.addInstructions(
            insertIndex,
            """
                move-object/from16 v0, p1
                move-object/from16 v1, p2
                invoke-static {v0, v1}, $TIMER->wrapPhotoShutter(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v1
                check-cast v1, Lkotlin/jvm/functions/Function1;
                move-object/16 p2, v1
                move-object/from16 v1, p5
                invoke-static {v0, v1}, $TIMER->wrapVideoShutter(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v1
                check-cast v1, Lkotlin/jvm/functions/Function1;
                move-object/16 p5, v1
            """.trimIndent(),
        )
    }
}
