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
// Skip redundant video crop.

package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31i
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction51l
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val VIDEO_CROP =
    "Lme/toidicakhia/extension/locket/camera/LocketVideoCrop;"
private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

private const val UNRESTRICTED_SEND_LENGTH_MS = 86_400_000L

@Suppress("unused")
val locketVideoCropPatch = bytecodePatch(
    name = "Skip redundant video crop",
    description = "Copies a video that already matches the crop size instead of re-encoding it, " +
        "caps the remaining Media3 transcode so uploads stay under Locket's 6 MiB Storage limit, " +
        "and removes the video length limit when sending. Video size can be changed in Locket " +
        "Extra; the maximum recording time only caps camera clips. An optional toggle fits " +
        "videos uncropped inside the square instead of centre-cropping.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markVideoCropPatchApplied()V")
        }

        fun raiseVideoLimit(fingerprint: app.morphe.patcher.Fingerprint, label: String) {
            val method = fingerprint.matchSingle().method
            val body = method.implementation?.instructions?.toList()
                ?: throw PatchException("$label has no mutable implementation.")
            val index = body.indexOfFirst { instruction ->
                instruction is BuilderInstruction31i &&
                    instruction.opcode == Opcode.CONST_WIDE_32 &&
                    instruction.wideLiteral == 6_291_456L
            }
            if (index < 0) {
                throw PatchException("Could not locate the 6 MB limit in $label.")
            }
            val register = (body[index] as OneRegisterInstruction).registerA
            method.replaceInstruction(
                index,
                BuilderInstruction31i(Opcode.CONST_WIDE_32, register, 16_777_216)
            )
        }
        raiseVideoLimit(LocketVideoCropOutputCheckFingerprint, "video output validation")
        raiseVideoLimit(LocketVideoMediaPrepCheckFingerprint, "video media preparation")
        raiseVideoLimit(LocketVideoUploadCheckFingerprint, "video upload")

        val sendCheck = LocketSendDurationCheckFingerprint.matchSingle().method
        val sendBody = sendCheck.instructions.toList()
        val durationCheckIndex = sendBody.indexOfFirst { instruction ->
            (instruction as? ReferenceInstruction)?.reference?.toString() == "Lwk9;->d(J)Z"
        }
        if (durationCheckIndex < 0) {
            throw PatchException("Could not locate the send-time video duration check.")
        }
        val moveResult = sendBody.getOrNull(durationCheckIndex + 1)
        if (moveResult?.opcode != Opcode.MOVE_RESULT) {
            throw PatchException("Send-time video duration check has no move-result.")
        }
        val allowanceSites = mutableListOf<Pair<Int, Int>>()
        for ((label, reference) in listOf("gold" to "Ljr6;->f:J", "standard" to "Ljr6;->e:J")) {
            val allowanceIndex =
                (durationCheckIndex - 1 downTo maxOf(0, durationCheckIndex - 16)).firstOrNull { candidate ->
                    (sendBody[candidate] as? ReferenceInstruction)?.reference?.toString() == reference
                } ?: throw PatchException(
                    "Could not locate the $label Gold allowance in the send-time check."
                )
            val allowanceRegister = (sendBody[allowanceIndex] as OneRegisterInstruction).registerA
            allowanceSites += allowanceIndex to allowanceRegister
        }

        val reportedLimitIndex = sendBody.indexOfLast { instruction ->
            (instruction as? ReferenceInstruction)?.reference?.toString() == "Ljr6;->e:J"
        }
        if (reportedLimitIndex < 0) {
            throw PatchException("Could not locate the reported Gold video duration.")
        }
        val reportedRegister =
            (sendBody[reportedLimitIndex] as OneRegisterInstruction).registerA
        allowanceSites += reportedLimitIndex to reportedRegister

        for ((siteIndex, allowanceRegister) in allowanceSites
                .distinctBy { it.first }
                .sortedByDescending { it.first }) {
            val sendImplementation = sendCheck.implementation
                ?: throw PatchException("Send-time duration check has no mutable implementation.")
            sendImplementation.replaceInstruction(
                siteIndex,
                BuilderInstruction51l(Opcode.CONST_WIDE, allowanceRegister, UNRESTRICTED_SEND_LENGTH_MS)
            )
        }

        val method = LocketVideoTransformFingerprint.matchSingle().method
        val implementation = method.implementation
            ?: throw PatchException("Video transformer entry has no mutable implementation.")
        val slotWidths = method.parameters.map { if (it.type == "J" || it.type == "D") 2 else 1 }
        val paramRegs = mutableListOf(implementation.registerCount - 1 - slotWidths.sum())
        var previousWidth = 1
        for (width in slotWidths) {
            paramRegs += paramRegs.last() + previousWidth
            previousWidth = width
        }

        implementation.addInstruction(
            0,
            BuilderInstruction3rc(
                Opcode.INVOKE_STATIC_RANGE, paramRegs[4], 1,
                ImmutableMethodReference(
                    SETTINGS,
                    "effectiveVideoSize",
                    listOf("I"),
                    "I"
                )
            )
        )
        implementation.addInstruction(
            1,
            BuilderInstruction11x(Opcode.MOVE_RESULT, paramRegs[4])
        )
        val body = implementation.instructions.toList()

        val encoderInitIndex = body.indexOfFirst { instruction ->
            (instruction as? ReferenceInstruction)
                ?.reference
                ?.toString()
                ?.contains("Ldgg;-><init>") == true
        }
        // 🐉 video-crop-patch-acc154
        if (encoderInitIndex < 0) {
            throw PatchException("Could not locate the encoder settings construction.")
        }
        val encoderInstanceIndex = (encoderInitIndex - 1 downTo maxOf(0, encoderInitIndex - 25))
            .firstOrNull { candidate ->
                body[candidate].opcode == Opcode.NEW_INSTANCE
            } ?: throw PatchException("Could not find the encoder settings allocation.")
        val encoderRegister =
            (body[encoderInstanceIndex] as OneRegisterInstruction).registerA
        method.addInstructions(
            encoderInitIndex + 1,
            """
                invoke-static/range {v$encoderRegister .. v$encoderRegister}, $VIDEO_CROP->applyPendingBitrate(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$encoderRegister
                check-cast v$encoderRegister, Ldgg;
            """.trimIndent()
        )

        LocketAudioEncoderFactoryFingerprint.matchSingle().method.apply {
            addInstructions(
                0,
                """
                    invoke-static {p1}, $VIDEO_CROP->applyPendingAudioBitrate(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object p1
                    check-cast p1, Lx76;
                """.trimIndent()
            )
        }

        val stateZeroSites = body.indices.filter { index ->
            val reference = (body[index] as? ReferenceInstruction)?.reference
            reference is MethodReference &&
                reference.definingClass == "Liyb;" &&
                reference.name == "e"
        }
        if (stateZeroSites.size != 1) {
            val samples = body.filterIsInstance<ReferenceInstruction>()
                .mapNotNull { it.reference.toString() }
                .filter { it.contains("zed") }
                .distinct()
            throw PatchException(
                "Expected 1 transformer first-entry site, found ${stateZeroSites.size}; " +
                    "zed references: $samples"
            )
        }

        val insertIndex = stateZeroSites.single() + 2
        if (body[insertIndex - 1].opcode != Opcode.MOVE_RESULT_OBJECT) {
            throw PatchException("Unexpected instruction after the first-entry invoke.")
        }
        val copyReference = ImmutableMethodReference(
            VIDEO_CROP,
            "copyIfIdentity",
            listOf(
                "Ljava/io/File;",
                "Ljava/io/File;",
                "Ljava/io/File;",
                "I"
            ),
            "Z"
        )
        val stageReference = ImmutableMethodReference(
            VIDEO_CROP,
            "stagePlanFile",
            listOf("Ljava/io/File;", "I"),
            "V"
        )

        implementation.addInstruction(
            insertIndex,
            BuilderInstruction35c(
                Opcode.INVOKE_STATIC, 2,
                11, 14, 0, 0, 0,
                stageReference
            )
        )
        val stock = implementation.newLabelForIndex(insertIndex)
        implementation.addInstruction(
            insertIndex,
            BuilderInstruction11x(Opcode.RETURN_OBJECT, 9)
        )
        implementation.addInstruction(
            insertIndex,
            BuilderInstruction21c(
                Opcode.SGET_OBJECT, 9,
                ImmutableFieldReference("Lkotlin/Unit;", "a", "Lkotlin/Unit;")
            )
        )
        implementation.addInstruction(
            insertIndex,
            BuilderInstruction21t(Opcode.IF_EQZ, 9, stock)
        )
        implementation.addInstruction(
            insertIndex,
            BuilderInstruction11x(Opcode.MOVE_RESULT, 9)
        )
        implementation.addInstruction(
            insertIndex,
            BuilderInstruction35c(
                Opcode.INVOKE_STATIC, 4,
                11, 12, 13, 14, 0,
                copyReference
            )
        )
        implementation.addInstruction(
            insertIndex,
            BuilderInstruction22x(Opcode.MOVE_FROM16, 14, paramRegs[4])
        )
        implementation.addInstruction(
            insertIndex,
            BuilderInstruction22x(Opcode.MOVE_OBJECT_FROM16, 13, paramRegs[3])
        )
        implementation.addInstruction(
            insertIndex,
            BuilderInstruction22x(Opcode.MOVE_OBJECT_FROM16, 12, paramRegs[2])
        )
        implementation.addInstruction(
            insertIndex,
            BuilderInstruction22x(Opcode.MOVE_OBJECT_FROM16, 11, paramRegs[1])
        )

        // Optional no-crop fit: rewrite the Media3 Presentation layout argument
        // (1 = scale-to-fit-with-cropping) when the toggle is on.
        val presentationSites = implementation.instructions.withIndex().filter { (_, instruction) ->
            (instruction as? ReferenceInstruction)?.reference?.toString() == "Lrsb;->f(III)Lrsb;"
        }
        if (presentationSites.size != 1) {
            throw PatchException(
                "Expected 1 Presentation creation in the video transformer, found ${presentationSites.size}."
            )
        }
        val (presentationIndex, presentationInstruction) = presentationSites.single()
        val presentationInvoke = presentationInstruction as? com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
            ?: throw PatchException("Presentation creation is not a five-register invoke.")
        val layoutRegister = presentationInvoke.registerE
        method.addInstructions(
            presentationIndex,
            """
                invoke-static {v$layoutRegister}, $VIDEO_CROP->noCropLayout(I)I
                move-result v$layoutRegister
            """.trimIndent()
        )
    }
}
