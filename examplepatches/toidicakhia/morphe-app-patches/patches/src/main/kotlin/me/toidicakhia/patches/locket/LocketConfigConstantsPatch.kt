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
// Handles config constants patch for Locket.

package me.toidicakhia.patches.locket

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val RUNTIME = "Lme/toidicakhia/extension/locket/LocketRuntime;"

internal val locketConfigConstantsPatch = bytecodePatch(
    description = "Publishes the Locket Extra switch values to the native feature configuration."
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    dependsOn(locketSettingsInitPatch)
    extendWith("extensions/extension.mpe")

    execute {
        val method = LocketConfigSnapshotFingerprint.matchSingle().method
        val instructions = method.instructions.toList()
        var constructorIndex = -1
        var mapRegister = -1
        for ((index, instruction) in instructions.withIndex()) {
            // 🐉 config-constants-patch-3dfe5f
            val reference = (instruction as? ReferenceInstruction)?.reference ?: continue
            if (reference.toString().contains("Lla5;-><init>(JLjava/util/Map;)V")) {
                constructorIndex = index
                // <init>(this, J [2 regs], Map) => Map is at slot +3.
                mapRegister = extractArgRegister(instruction, 3, "Lla5;-><init>(JLjava/util/Map;)V")
                break
            }
        }
        if (constructorIndex < 0) {
            throw PatchException("Could not locate the feature-configuration snapshot constructor call.")
        }
        method.addInstruction(
            constructorIndex,
            "invoke-static/range {v$mapRegister .. v$mapRegister}, $RUNTIME->addConfigConstants(Ljava/util/Map;)V"
        )
    }
}
