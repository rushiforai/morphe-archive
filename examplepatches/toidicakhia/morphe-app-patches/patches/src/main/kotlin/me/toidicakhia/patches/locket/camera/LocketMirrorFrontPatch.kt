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
// Mirror front camera.

package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.LocketCameraJpegQualityFingerprint
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val MIRROR = "Lme/toidicakhia/extension/locket/LocketMirror;"

@Suppress("unused")
val locketMirrorFrontPatch = bytecodePatch(
    name = "Mirror front camera",
    description = "Mirrors the front camera preview and photo. Turn off to keep the " +
            "unmirrored camera. Applies after restart.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markMirrorFrontPatchApplied()V")
        }

        var patchedSites = 0
        for (match in LocketCameraJpegQualityFingerprint.matchAll()) {
            // 🐉 mirror-front-patch-81260e
            val method = match.method
            val body = method.instructions.toList()
            val insertions = mutableListOf<Pair<Int, Int>>()
            for (index in body.indices) {
                val reference = (body[index] as? ReferenceInstruction)?.reference ?: continue
                if (!reference.toString().contains("Lq08;->X")) {
                    continue
                }

                val storeIndex = ((index + 1)..minOf(body.lastIndex, index + 8)).firstOrNull { candidate ->
                    val ref = (body[candidate] as? ReferenceInstruction)?.reference
                    ref?.toString()?.contains("Lwca;->w(Lc41") == true
                } ?: throw PatchException(
                    "Could not find the capture-config store in ${method.definingClass}->${method.name}."
                )
                val builderRegister = (body[storeIndex] as FiveRegisterInstruction).registerC
                insertions += (storeIndex + 1) to builderRegister
            }
            for ((insertIndex, register) in insertions.sortedByDescending { it.first }) {
                method.addInstruction(
                    insertIndex,
                    "invoke-static/range {v$register .. v$register}, $MIRROR->applyToConfig(Ljava/lang/Object;)V"
                )
                patchedSites++
            }
        }
        if (patchedSites == 0) {
            throw PatchException("Could not locate the capture-config builders.")
        }
    }
}
