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
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import me.toidicakhia.patches.locket.LocketCameraConfigBuilderFingerprint
import me.toidicakhia.patches.locket.LocketCameraJpegQualityFingerprint
import me.toidicakhia.patches.locket.LocketCaptureFinalizeFingerprint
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
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markMirrorFrontPatchApplied()V")
        }

        LocketUseCaseCameraBindFingerprint.matchSingle().method.apply {
            val method = this
            val body = method.instructions.toList()
            val bindIndex = body.indexOfFirst { instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                instruction.opcode == Opcode.IPUT_OBJECT
                        && reference?.definingClass == "Ll4g;"
                        && reference.name == "o"
            }
            if (bindIndex < 0) {
                throw PatchException("Could not locate the bound camera state.")
            }
            val cameraRegister = (body[bindIndex] as TwoRegisterInstruction).registerA
            // 🐉 mirror-front-patch-facing-a91c
            addInstruction(
                bindIndex + 1,
                "invoke-static {v$cameraRegister}, $CAMERA_CONTROLS->onCameraBound(Ljava/lang/Object;)V"
            )
        }

        var patchedSites = 0
        LocketCameraConfigBuilderFingerprint.matchSingle().method.apply {
            val returnIndices = instructions.toList().mapIndexedNotNull { index, instruction ->
                if (instruction.opcode == Opcode.RETURN_VOID) index else null
            }
            if (returnIndices.isEmpty()) {
                throw PatchException("Could not locate the camera config builder constructor returns.")
            }
            for (index in returnIndices.sortedDescending()) {
                addInstruction(index, "invoke-static {p1}, $MIRROR->applyToConfig(Ljava/lang/Object;)V")
            }
        }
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

        LocketCaptureFinalizeFingerprint.matchSingle().method.apply {
            val method = this
            val body = method.instructions.toList()
            val imageIndex = body.indices.firstOrNull { index ->
                val reference = (body[index] as? ReferenceInstruction)?.reference
                reference is StringReference && reference.string == "image.jpg"
            }
            if (imageIndex == null) {
                throw PatchException("Could not locate the captured photo name.")
            }
            val fileIndex = (imageIndex downTo 0).firstOrNull { index ->
                body[index].opcode == Opcode.NEW_INSTANCE
            } ?: throw PatchException("Could not locate the captured photo file.")
            val imageRegister = (body[fileIndex] as OneRegisterInstruction).registerA
            val moveIndex = (imageIndex until body.size).firstOrNull { index ->
                val reference = (body[index] as? ReferenceInstruction)?.reference
                reference?.toString()?.contains("Ljava/nio/file/Files;->move") == true
            } ?: throw PatchException("Could not locate the captured photo move.")
            val next = moveIndex + 1
            val insertIndex = if (next < body.size && body[next].opcode == Opcode.MOVE_RESULT_OBJECT) {
                next + 1
            } else {
                next
            }
            addInstruction(
                insertIndex,
                "invoke-static {v$imageRegister}, $MIRROR->mirrorCapturedImage(Ljava/io/File;)V"
            )
        }
    }
}
