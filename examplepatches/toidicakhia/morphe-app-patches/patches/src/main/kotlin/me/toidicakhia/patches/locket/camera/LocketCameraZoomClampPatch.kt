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
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import me.toidicakhia.patches.locket.LocketCameraSetZoomRatioFingerprint
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketZoomControllerInitFingerprint
import me.toidicakhia.patches.locket.lastReturnVoidIndex
import me.toidicakhia.patches.locket.requireLocalRegisters
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val CAMERA_ZOOM =
    "Lme/toidicakhia/extension/locket/camera/LocketCameraZoom;"

internal fun patchCameraSetZoomRatio(method: MutableMethod) {
    val localRegisters = requireLocalRegisters(method, 2, "camera setZoomRatio (j12.e)")
    if (localRegisters >= 3) {
        method.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                iget-object v2, v0, Lj12;->i:Lz4h;
                if-eqz v2, :skip_clamp
                iget v1, v2, Lz4h;->d:F
                iget v2, v2, Lz4h;->e:F
                invoke-static/range {v0 .. v2}, $CAMERA_ZOOM->captureActive(Ljava/lang/Object;FF)V
                move/from16 v0, p1
                invoke-static/range {v0 .. v2}, $CAMERA_ZOOM->clampRatio(FFF)F
                move-result v0
                move/16 p1, v0
                :skip_clamp
                nop
            """.trimIndent(),
        )
    } else {
        // localRegisters == 2 => p0 is v2 and p1 is v3 (both < 16).
        method.addInstructions(
            0,
            """
                iget-object v0, p0, Lj12;->i:Lz4h;
                if-eqz v0, :skip_clamp
                iget v1, v0, Lz4h;->e:F
                iget v0, v0, Lz4h;->d:F
                invoke-static {p0, v0, v1}, $CAMERA_ZOOM->captureActive(Ljava/lang/Object;FF)V
                invoke-static {p1, v0, v1}, $CAMERA_ZOOM->clampRatio(FFF)F
                move-result p1
                :skip_clamp
                nop
            """.trimIndent(),
        )
    }
}

internal fun patchZoomControllerInit(method: MutableMethod) {
    val localRegisters = requireLocalRegisters(method, 0, "zoom controller init (j12.<init>)")
    val returnIndex = lastReturnVoidIndex(method, "Zoom controller constructor")
    if (localRegisters >= 3) {
        method.addInstructions(
            returnIndex,
            """
                move-object/from16 v0, p8
                if-eqz v0, :skip_cap
                iget v1, v0, Lz4h;->d:F
                iget v2, v0, Lz4h;->e:F
                move-object/from16 v0, p0
                invoke-static/range {v0 .. v2}, $CAMERA_ZOOM->capture(Ljava/lang/Object;FF)V
                :skip_cap
                nop
            """.trimIndent(),
        )
        return
    }

    // Fewer than 3 locals: reuse the final three parameter registers as scratch.
    // They are dead at return-void, and this range excludes p0 because p8 exists.
    val implementation = method.implementation
        ?: throw PatchException("zoom controller init (j12.<init>) has no mutable implementation.")
    val base = implementation.registerCount - 3
    if (base < 1 || base + 2 >= 16) {
        throw PatchException(
            "Expected scratch registers below v16 in zoom controller init (j12.<init>), " +
                "registerCount=${implementation.registerCount}.",
        )
    }
    method.addInstructions(
        returnIndex,
        """
            move-object/from16 v$base, p8
            if-eqz v$base, :skip_cap
            iget v${base + 1}, v$base, Lz4h;->d:F
            iget v${base + 2}, v$base, Lz4h;->e:F
            move-object/from16 v$base, p0
            invoke-static/range {v$base .. v${base + 2}}, $CAMERA_ZOOM->capture(Ljava/lang/Object;FF)V
            :skip_cap
            nop
        """.trimIndent(),
    )
}

@Suppress("unused")
val locketCameraZoomClampPatch = bytecodePatch(
    name = "Clamp camera zoom to hardware range",
    description = "Clamps every camera zoom request to the active lens's reported " +
        "minimum and maximum so an out-of-range level cannot freeze the preview.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    extendWith("extensions/extension.mpe")

    execute {
        // 🐉 camera-zoom-clamp-0455f9
        patchCameraSetZoomRatio(LocketCameraSetZoomRatioFingerprint.matchSingle().method)
        patchZoomControllerInit(LocketZoomControllerInitFingerprint.matchSingle().method)
    }
}
