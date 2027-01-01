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
// Tells the extension when a queued upload is published or fails.

package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val UPLOAD_STAGE = "Lme/toidicakhia/extension/locket/camera/LocketUploadStage;"

internal val locketUploadStagePatch = patch(
    description = "Logs each stage of Locket's upload queue (uploading, published, failed) and " +
        "pauses uploads whose automatic retry budget is spent so they do not retry on every launch.",
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        LocketQueuedUploadInitFingerprint.matchSingle().method.apply {
            // p14 = stage, p19 = attempts. The helper's middle arguments are the constructor
            // parameters in between, present only to keep the range invoke contiguous.
            addInstructions(
                0,
                """
                    invoke-static/range {p14 .. p19}, $UPLOAD_STAGE->limitRetriesFromConstructor(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;I)Ljava/lang/Object;
                    move-result-object p14
                    check-cast p14, Lt4e;
                """.trimIndent(),
            )
            addInstruction(lastReturnVoidIndex(this, "Ly3e;-><init>"),
                "invoke-static/range {p0 .. p0}, $UPLOAD_STAGE->onUpload(Ljava/lang/Object;)V")
        }

        LocketOutboxRecoveryFingerprint.matchSingle().method.apply {
            val index = implementation!!.instructions.indexOfFirst { instruction ->
                (instruction as? ReferenceInstruction)?.reference?.toString() == "Ly3e;->e()Z"
            }
            if (index < 0) {
                throw PatchException("Ly3e;->e()Z not found in the outbox recovery lambda.")
            }
            val register = (implementation!!.instructions[index] as? FiveRegisterInstruction)?.registerC
                ?: throw PatchException("Unexpected outbox recovery check instruction.")
            replaceInstruction(index,
                "invoke-static/range {v$register .. v$register}, " +
                    "$UPLOAD_STAGE->shouldPauseRecovery(Ljava/lang/Object;)Z")
            val readIndex = implementation!!.instructions.indexOfFirst { instruction ->
                (instruction as? ReferenceInstruction)?.reference?.toString() == "Lzod;->b(Leza;)Ly3e;"
            }
            if (readIndex < 0) {
                throw PatchException("zod.b(Leza;)Ly3e not found in the outbox recovery lambda.")
            }
            val resultIndex = readIndex + 1
            val resultRegister = (implementation!!.instructions[resultIndex] as? OneRegisterInstruction)?.registerA
                ?: throw PatchException("Unexpected outbox row read result instruction.")
            addInstructions(
                resultIndex + 1,
                """
                    invoke-static/range {v$resultRegister .. v$resultRegister}, $UPLOAD_STAGE->normalizeRecoveredUpload(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$resultRegister
                    check-cast v$resultRegister, Ly3e;
                """.trimIndent(),
            )
        }
    }
}
