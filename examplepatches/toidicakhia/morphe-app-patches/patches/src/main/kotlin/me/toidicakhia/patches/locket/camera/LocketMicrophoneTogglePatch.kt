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
// Microphone toggle.

package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainActivityOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketPendingRecordingStartFingerprint
import me.toidicakhia.patches.locket.locketCameraControlsPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import me.toidicakhia.patches.util.addPermission

private const val ANDROID_MANIFEST = "AndroidManifest.xml"

// Locket 2.5.1 does not declare RECORD_AUDIO, so the runtime request in
// LocketMicrophone.requestIfNeeded auto-denies and audio-enabled
// recordings fail to start on real devices (issue #125).
internal val locketMicrophonePermissionPatch = resourcePatch {
    execute {
        document(ANDROID_MANIFEST).use { manifest ->
            manifest.addPermission("android.permission.RECORD_AUDIO")
        }
    }
}

private const val MICROPHONE = "Lme/toidicakhia/extension/locket/camera/LocketMicrophone;"

@Suppress("unused")
val locketMicrophoneTogglePatch = bytecodePatch(
    name = "Microphone toggle",
    description = "Adds a mic button to the top-right of Locket's camera preview in video " +
            "mode. Tap it to record the next video with or without sound.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketRecordVideoPatch, locketMicrophonePermissionPatch, locketCameraControlsPatch)
    extendWith("extensions/extension.mpe")

    execute {

        val onCreate = LocketMainActivityOnCreateFingerprint.matchSingle().method
        val returnIndex = onCreate.implementation!!.instructions
            .indexOfLast { it.opcode == Opcode.RETURN_VOID }
        onCreate.addInstruction(
            returnIndex,
            // Range form: p0 is v16 in MainActivity.onCreate (.locals 16) in 2.5.1.
            "invoke-static/range {p0 .. p0}, $MICROPHONE->installButton(Landroid/app/Activity;)V"
        )

        val startMethod = LocketPendingRecordingStartFingerprint.matchSingle().method
        val startImplementation = startMethod.implementation
            ?: throw PatchException("PendingRecording start has no mutable implementation.")
        val startBody = startImplementation.instructions.toList()
        val newIndex = startBody.indexOfFirst { instruction ->
            instruction.opcode == Opcode.NEW_INSTANCE &&
                    (instruction as? ReferenceInstruction)?.reference?.toString() == "Lv51;"
        }
        // 🐉 microphone-toggle-patch-91e254
        if (newIndex < 0) {
            throw PatchException("Could not locate the recording record creation.")
        }
        val setIndex = (newIndex until minOf(startBody.size, newIndex + 16)).firstOrNull { index ->
            val instruction = startBody[index]
            instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                    (instruction as? ReferenceInstruction)?.reference?.toString() ==
                    "Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V"
        } ?: throw PatchException("Could not locate the recording audio flag write.")
        val setInvoke = startBody[setIndex] as? FiveRegisterInstruction
            ?: throw PatchException("The recording audio flag write is not a 35c invoke.")
        val audioRegister = setInvoke.registerD
        // The boolean argument register is reused after the flag write:
        // in 2.5.1 it is the byte selector (0) for the runnable that
        // services the pending recording. Writing audioEnabled() into
        // it without restoring it makes mic-on recordings never start
        // (issue #125). Verify it holds the constant false here, then
        // restore that constant right after the write (higher index
        // first so the earlier insertion point stays valid).
        val lastWriteIndex = (setIndex - 1 downTo 0).firstOrNull { index ->
            val instruction = startBody[index]
            instruction is OneRegisterInstruction && instruction.registerA == audioRegister
        } ?: throw PatchException("Could not locate the recording audio flag initialisation.")
        val lastWrite = startBody[lastWriteIndex]
        if (lastWrite.opcode != Opcode.CONST_4 ||
            (lastWrite as? NarrowLiteralInstruction)?.narrowLiteral != 0
        ) {
            throw PatchException(
                "Recording audio flag register v$audioRegister is not the expected " +
                        "false constant; refusing to clobber a reused register."
            )
        }
        startMethod.addInstruction(setIndex + 1, "const/4 v$audioRegister, 0x0")
        startMethod.addInstructions(
            setIndex,
            """
                invoke-static {}, $MICROPHONE->audioEnabled()Z
                move-result v$audioRegister
            """.trimIndent()
        )
    }
}
