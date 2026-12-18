/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * Copyright (C) 2026 RyuuseiAkira (https://github.com/RyuuseiAkira/locket-patches)
 * Copyright (C) 2026 toidicakhia
 * Modified by https://github.com/toidicakhia/morphe-app-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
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

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private object CropResultFingerprint : Fingerprint(
    definingClass = "Lcom/canhub/cropper/CropImageActivity;",
    name = "u",
    parameters = listOf("Landroid/net/Uri;", "Ljava/lang/Exception;", "I"),
    returnType = "V"
)

@Suppress("unused")
val locketNoCropPhotoPatch = bytecodePatch(
    name = "Fit photos uncropped",
    description = "Optional toggle that keeps full portrait/landscape gallery photos inside a " +
            "1:1 blurred backdrop instead of the forced square centre-crop when sending a Moment.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(
                0,
                "invoke-static {p0}, Lme/toidicakhia/extension/locket/LocketSettings;->init(Landroid/content/Context;)V"
            )
            addInstruction(
                1,
                "invoke-static {}, Lme/toidicakhia/extension/locket/LocketSettings;->markPhotoNoCropPatchApplied()V"
            )
        }
        CropResultFingerprint.matchSingle().method.addInstructions(
            0,
            """
                invoke-static {p0, p1}, Lme/toidicakhia/extension/locket/camera/LocketNoCropPhoto;->replaceCropResult(Landroid/app/Activity;Landroid/net/Uri;)Landroid/net/Uri;
                move-result-object p1
            """.trimIndent()
        )
    }
}
