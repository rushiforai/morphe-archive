/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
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
// Auto-save sent moments.

package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketDraftMediaWriteFingerprint
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketUploadBitmapWriteFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.locket.extractArgRegister
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

/**
 * Copies finished photo moments into DCIM/Locket after the stock
 * writers move them into place (storage writer main files and
 * draft-media outputs; thumbnails are skipped). Controlled by a
 * Locket Extra switch that defaults to off.
 *
 * Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
 */
@Suppress("unused")
val locketAutoSaveSentMomentsPatch = patch(
    name = "Auto-save sent moments",
    description = "Copies every photo moment you send into DCIM/Locket. " +
        "Controlled by a Locket Extra switch (off by default).",
    default = false,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // 🐉 auto-save-sent-7c28b1
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markAutoSaveSentPatchApplied()V")
        }

        saveAfterMove(LocketUploadBitmapWriteFingerprint.matchSingle().method, "upload writer")
        saveAfterMove(LocketDraftMediaWriteFingerprint.matchSingle().method, "draft media writer")
    }
}

private fun saveAfterMove(mutable: MutableMethod, writerName: String) {
    val body = mutable.instructions.toList()
    val moveIndex = body.indices.firstOrNull { index ->
        (body[index] as? ReferenceInstruction)?.reference?.toString()
            ?.contains("Ljava/nio/file/Files;->move") == true
    } ?: throw PatchException("Could not locate the Files.move step in the $writerName.")

    val targetRegister = extractArgRegister(body[moveIndex], 1, "Files.move in $writerName")
    val next = moveIndex + 1
    val insertIndex = if (next <= body.lastIndex && body[next].opcode == Opcode.MOVE_RESULT_OBJECT) {
        next + 1
    } else {
        next
    }
    mutable.addInstructions(
        insertIndex,
        "invoke-static/range {v$targetRegister .. v$targetRegister}, $SETTINGS->saveSentMomentPath(Ljava/nio/file/Path;)V",
    )
}
