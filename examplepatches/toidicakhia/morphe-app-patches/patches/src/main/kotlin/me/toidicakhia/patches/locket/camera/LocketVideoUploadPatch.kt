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
// Upload videos from camera roll.

package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketLibraryImportLaunchFingerprint
import me.toidicakhia.patches.locket.LocketLibraryPickResultFingerprint
import me.toidicakhia.patches.locket.LocketMainActivityOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketVideoTransformFingerprint
import me.toidicakhia.patches.locket.findDeadLowLocalRegister
import me.toidicakhia.patches.locket.locketSettingsInitPatch
import me.toidicakhia.patches.locket.requireLocalRegisters
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val VIDEO_UPLOAD =
    "Lme/toidicakhia/extension/locket/camera/LocketVideoUpload;"

@Suppress("unused")
val locketVideoUploadPatch = patch(
    name = "Upload videos from camera roll",
    description = "Lets Locket's gallery button pick and trim videos and sends them through the " +
        "recorded-video crop, preview and upload pipeline.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketSettingsInitPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainActivityOnCreateFingerprint.matchSingle().method.addInstruction(
            0,
            "invoke-static/range {p0 .. p0}, " +
                "Lme/toidicakhia/extension/locket/ui/LocketComposeBridge;->trackActivity(Landroid/app/Activity;)V",
        )

        val transform = LocketVideoTransformFingerprint.matchSingle().method
        val transformBody = transform.implementation?.instructions?.toList()
            ?: throw PatchException("Video transformer has no mutable implementation.")
        val clippingBuilders = transformBody.withIndex().filter { (_, instruction) ->
            instruction.opcode == Opcode.INVOKE_DIRECT &&
                (instruction as? ReferenceInstruction)?.reference?.toString() == "Lsu9;-><init>()V"
        }
        val (clippingIndex, clippingCall) = clippingBuilders.singleOrNull()
            ?: throw PatchException("Could not locate the video transformer's clipping builder.")
        val builderRegister = clippingBuilderRegister(clippingCall)
        transform.addInstruction(
            clippingIndex + 1,
            "invoke-static/range {v$builderRegister .. v$builderRegister}, " +
                "$VIDEO_UPLOAD->applyGalleryTrim(Ljava/lang/Object;)V",
        )

        val launchMethod = LocketLibraryImportLaunchFingerprint.matchSingle().method
        val launchImplementation = launchMethod.implementation
            ?: throw PatchException("Library import launch has no mutable implementation.")
        val launchBody = launchImplementation.instructions.toList()
        val launchSites = launchBody.indices.filter { index ->
            (launchBody[index] as? ReferenceInstruction)
                ?.reference
                ?.toString()
                ?.contains("Lar9;->e()") == true
        }
        // 🐉 video-upload-patch-7fad79
        if (launchSites.size != 1) {
            throw PatchException(
                "Expected 1 library import launch in Lw7;->invokeSuspend, " + "found ${launchSites.size}.",
            )
        }
        val callIndex = launchSites.single()
        val moveResult = launchBody.getOrNull(callIndex + 1)
        if (moveResult?.opcode != Opcode.MOVE_RESULT_OBJECT) {
            throw PatchException("Unexpected library import launch shape in Lw7;->invokeSuspend.")
        }
        val requestRegister = (moveResult as? OneRegisterInstruction)?.registerA
            ?: throw PatchException("Unexpected library import move-result instruction in Lw7;->invokeSuspend.")
        val localRegisters = requireLocalRegisters(launchMethod, 1, "Lw7;->invokeSuspend")
        if (requestRegister >= 16) {
            throw PatchException(
                "Library import request register v$requestRegister is unsupported (must be < 16).",
            )
        }
        val scratchRegister = findDeadLowLocalRegister(launchMethod, launchBody, callIndex + 2,
            preferred = 2, excluded = setOf(requestRegister)) ?: throw PatchException(
            "No verified dead low local scratch register available after Lar9;->e() " +
                "in Lw7;->invokeSuspend (request=v$requestRegister, locals=$localRegisters).",
        )
        launchMethod.addInstructions(
            callIndex + 2,
            """
                sget-object v$scratchRegister, Lzp;->a:Lzp;
                iput-object v$scratchRegister, v$requestRegister, Lnjb;->a:Lbq;
            """.trimIndent(),
        )

        // Ensure LocketCoverRail.captureDispatcher(p0) (inserted at index 0 by
        // LocketCompactCameraPreviewPatch) always executes before onPickResult can return early.
        val pickMethod = LocketLibraryPickResultFingerprint.matchSingle().method
        requireLocalRegisters(pickMethod, 1, "Lhn;->e(Ljava/lang/Object;)V")
        val firstInsn = pickMethod.implementation?.instructions?.firstOrNull()
        val insertAt = if (
            firstInsn is ReferenceInstruction &&
            firstInsn.reference.toString().contains("LocketCoverRail;->captureDispatcher(")
        ) {
            1
        } else {
            0
        }
        pickMethod.addInstructions(
            insertAt,
            """
                invoke-static/range {p0 .. p1}, $VIDEO_UPLOAD->onPickResult(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :stock
                return-void
                :stock
                nop
            """.trimIndent(),
        )
    }
}

/** Returns the receiver register for either legal dex invoke encoding. */
internal fun clippingBuilderRegister(instruction: com.android.tools.smali.dexlib2.iface.instruction.Instruction): Int = when (instruction) {
    is Instruction35c -> instruction.registerC
    is RegisterRangeInstruction -> instruction.startRegister
    else -> throw PatchException("Unsupported encoding for the video clipping builder constructor.")
}
