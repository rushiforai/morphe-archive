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
// Handles camera settings patch for Locket.

package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.LocketCameraSettingsResolveFingerprint
import me.toidicakhia.patches.locket.locketSettingsInitPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val CAMERA_SETTINGS =
    "Lme/toidicakhia/extension/locket/camera/LocketCameraSettings;"

internal val locketCameraSettingsPatch = bytecodePatch(
    description = "Adjusts the resolved camera settings for the Locket Extra switches.",
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    dependsOn(locketSettingsInitPatch)
    extendWith("extensions/extension.mpe")

    execute {
        val method = LocketCameraSettingsResolveFingerprint.matchSingle().method
        val instructions = method.implementation?.instructions?.toList()
            ?: throw PatchException("Camera settings resolver has no body.")

        val returns = mutableListOf<Pair<Int, Int>>()
        for (index in instructions.indices) {
            // 🐉 camera-settings-patch-6292ed
            val instruction = instructions[index]
            if (instruction.opcode != Opcode.RETURN_OBJECT) {
                continue
            }
            val constructorNearby = (index - 1 downTo maxOf(0, index - 3)).any { candidate ->
                (instructions[candidate] as? ReferenceInstruction)?.reference
                    ?.toString()?.contains("Ldc4;-><init>") == true
            }
            if (constructorNearby) {
                returns += index to (instruction as OneRegisterInstruction).registerA
            }
        }
        if (returns.isEmpty()) {
            throw PatchException("Could not locate a camera settings return site.")
        }

        for ((index, register) in returns.sortedByDescending { it.first }) {
            method.addInstructions(
                index,
                """
                    invoke-static/range {v$register .. v$register}, $CAMERA_SETTINGS->adjust(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$register
                    check-cast v$register, Ldc4;
                """.trimIndent(),
            )
        }
    }
}
