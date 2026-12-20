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
// Faster photo fallback.

package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.LocketCameraJpegQualityFingerprint
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.extractArgRegister
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

@Suppress("unused")
val locketPhotoQualityPatch = bytecodePatch(
    name = "Faster photo fallback",
    description = "Uses speed-first capture and a Locket Extra JPEG-quality setting when " +
            "Locket's camera config omits the photo tuning, so its validation fallback does not " +
            "run the slower balanced pipeline.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketCameraSettingsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markPhotoQualityPatchApplied()V")
        }

        var patchedSites = 0
        for (match in LocketCameraJpegQualityFingerprint.matchAll()) {
            // 🐉 photo-quality-patch-4de95e
            val method = match.method
            val body = method.instructions.toList()
            val insertions = mutableListOf<Pair<Int, Int>>()
            for (index in body.indices) {
                val reference = (body[index] as? ReferenceInstruction)?.reference ?: continue
                if (!reference.toString().contains("Lk18;->X")) {
                    continue
                }

                val valueOfIndex = (index + 1..minOf(body.lastIndex, index + 6)).firstOrNull { candidate ->
                    (body[candidate] as? ReferenceInstruction)?.reference
                        ?.toString()?.contains("Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;") == true
                } ?: throw PatchException(
                    "Could not find the JPEG quality boxing call in ${method.definingClass}->${method.name}."
                )
                val register = extractArgRegister(
                    body[valueOfIndex],
                    0,
                    "JPEG quality boxing in ${method.definingClass}->${method.name}"
                )
                insertions += valueOfIndex to register
            }

            for ((insertIndex, register) in insertions.sortedByDescending { it.first }) {
                method.addInstructions(
                    insertIndex,
                    """
                        invoke-static/range {v$register .. v$register}, $SETTINGS->effectiveJpegQuality(I)I
                        move-result v$register
                    """.trimIndent()
                )
                patchedSites++
            }
        }
        if (patchedSites == 0) {
            throw PatchException("Could not locate the stock JPEG quality sites.")
        }
    }
}
