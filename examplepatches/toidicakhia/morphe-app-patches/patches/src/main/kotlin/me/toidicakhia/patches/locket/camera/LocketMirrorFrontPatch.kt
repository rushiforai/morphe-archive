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
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import me.toidicakhia.patches.locket.LocketCameraConfigBuilderFingerprint
import me.toidicakhia.patches.locket.LocketUseCaseCameraBindFingerprint
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val MIRROR = "Lme/toidicakhia/extension/locket/LocketMirror;"
private const val CAMERA_CONTROLS =
    "Lme/toidicakhia/extension/locket/camera/LocketCameraControls;"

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
            addInstruction(1, "invoke-static {}, $SETTINGS->markMirrorFrontPatchApplied()V")
        }

        LocketUseCaseCameraBindFingerprint.matchSingle().method.apply {
            val method = this
            val body = method.instructions.toList()
            val bindIndex = body.indexOfFirst { instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                instruction.opcode == Opcode.IPUT_OBJECT
                        && reference?.definingClass == "Lx6g;"
                        && reference.name == "o"
            }
            if (bindIndex < 0) {
                throw PatchException("Could not locate the bound camera state.")
            }
            val cameraRegister = (body[bindIndex] as TwoRegisterInstruction).registerA
            // 🐉 mirror-front-patch-facing-a91c
            addInstruction(
                bindIndex + 1,
                "invoke-static/range {v$cameraRegister .. v$cameraRegister}, $CAMERA_CONTROLS->onCameraBound(Ljava/lang/Object;)V"
            )
        }

        LocketCameraConfigBuilderFingerprint.matchSingle().method.apply {
            val body = instructions.toList()
            val insertions = mutableListOf<Pair<Int, Int>>()
            for (configType in listOf("Lbvb;", "Lj18;")) {
                val configClassIndex = body.indexOfFirst { instruction ->
                    val reference = (instruction as? ReferenceInstruction)?.reference
                    reference?.toString() == configType
                }
                if (configClassIndex < 0) {
                    throw PatchException("Could not locate the $configType camera config.")
                }
                val builderIndex = (configClassIndex downTo 1).firstOrNull { index ->
                    val instruction = body[index]
                    val reference = (instruction as? ReferenceInstruction)?.reference
                            as? FieldReference
                    instruction.opcode == Opcode.IPUT_OBJECT
                            && reference?.definingClass == "Lq08;"
                            && reference.name == "b"
                } ?: throw PatchException("Could not locate the $configType config builder.")
                val configRegister = (body[builderIndex] as TwoRegisterInstruction).registerA
                insertions += (builderIndex + 1) to configRegister
            }
            for ((insertIndex, configRegister) in insertions.sortedByDescending { it.first }) {
                addInstruction(
                    insertIndex,
                    "invoke-static/range {v$configRegister .. v$configRegister}, $MIRROR->applyToConfig(Ljava/lang/Object;)V"
                )
            }
        }
    }
}
