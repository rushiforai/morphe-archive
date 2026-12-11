package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21s
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31i
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val VIDEO_CROP =
    "Lme/toidicakhia/extension/locket/camera/LocketVideoCrop;"

private val VIDEO_SIZE_CHOICES = mapOf(
    "Auto (fit 6 MiB)" to "auto",
    "720x720" to "720",
    "576x576" to "576",
    "480x480" to "480",
    "368x368" to "368",
    "256x256" to "256",
    "176x176" to "176"
)

/**
 * The native video transformer always re-encodes through Media3 with a
 * square presentation. When the source already has the requested square
 * size (and stays under Locket's ~10 MB upload ceiling) the helper
 * stream-copies the file, writes the poster frame and removes the source,
 * and the transformer call is skipped entirely. Otherwise a bitrate plan
 * is staged from the source metadata and applied to the encoder settings
 * the transformer builds, so the output stays under the upload ceiling.
 *
 * <p>The identity guard sits at the start of the transformer's
 * first-entry (state 0) branch only: returning there completes the call
 * synchronously without disturbing the coroutine resume paths (an
 * entry-point guard that also fired on resumes corrupted locals and
 * discarded clips in an earlier attempt), and the poster is generated
 * before returning because the caller pipeline expects it.
 */
@Suppress("unused")
val locketVideoCropPatch = bytecodePatch(
    name = "Skip redundant video crop",
    description = "Copies a video that already matches the crop size instead of re-encoding it, " +
        "and caps the remaining Media3 transcode so uploads stay under Locket's 6 MiB Storage limit.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    extendWith("extensions/extension.mpe")

    val videoSize by stringOption(
        key = "videoSize",
        default = "auto",
        values = VIDEO_SIZE_CHOICES,
        title = "Video size",
        description = "Square size used for camera and gallery videos, up to 720x720. " +
            "Auto shrinks long clips so they stay under Locket's 6 MiB Storage limit; " +
            "forcing 720x720 keeps the highest quality but may make long clips fail to upload.",
        required = true
    )

    execute {
        val forcedSize = when (val selected = videoSize?.trim()?.lowercase()) {
            null, "", "auto" -> 0
            in VIDEO_SIZE_CHOICES.values -> selected.toInt()
            else -> throw PatchException("Unknown video size: $selected")
        }
        if (forcedSize > 0) {
            // Persist the choice before the first video import. The gallery
            // path calls targetSizeForDurationMs() while preparing the draft,
            // so the helper must know the forced size before the transformer
            // override runs.
            LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
                addInstructions(
                    0,
                    """
                        const/16 v0, $forcedSize
                        invoke-static {v0}, $VIDEO_CROP->setForcedSize(I)V
                    """.trimIndent()
                )
            }
        }

        // The stock pipeline rejects videos at or above 6 MB (`6291456`) at
        // several stages: the post-transform validation, the review/send
        // media preparation (`w8d.d`) and the upload stage (`qd2`). Gallery
        // imports are transcoded under the 6 MiB Storage rule, but raise the
        // client checks anyway so encoder overshoot is not rejected locally
        // before the server sees it.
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
                BuilderInstruction31i(Opcode.CONST_WIDE_32, register, 9_800_000)
            )
        }
        raiseVideoLimit(LocketVideoCropOutputCheckFingerprint, "video output validation")
        raiseVideoLimit(LocketVideoMediaPrepCheckFingerprint, "video media preparation")
        raiseVideoLimit(LocketVideoUploadCheckFingerprint, "video upload")

        // The send pipeline extracts the media file's real duration and
        // compares it with the Gold allowance stored in the GoldAccess value,
        // aborting with "Gold access changed" above that cap. The 60 s camera
        // allowance is shared with the record-video flow, so raising it would
        // also raise the requested camera clip length. Skip just this send
        // check instead: the server still accepts long gallery imports and
        // the camera keeps its 60 s limit.
        val sendCheck = LocketSendDurationCheckFingerprint.matchSingle().method
        val sendBody = sendCheck.instructions.toList()
        val durationCheckIndex = sendBody.indexOfFirst { instruction ->
            (instruction as? ReferenceInstruction)?.reference?.toString() == "Lqx8;->d(J)Z"
        }
        if (durationCheckIndex < 0) {
            throw PatchException("Could not locate the send-time video duration check.")
        }
        val moveResult = sendBody.getOrNull(durationCheckIndex + 1)
        if (moveResult?.opcode != Opcode.MOVE_RESULT) {
            throw PatchException("Send-time video duration check has no move-result.")
        }
        val resultRegister = (moveResult as OneRegisterInstruction).registerA
        sendCheck.replaceInstructions(
            durationCheckIndex,
            """
                const/4 v$resultRegister, 0x1
                nop
            """.trimIndent()
        )

        // The same send pipeline also reports the standard Gold length to the
        // backend as part of the upload metadata. Keep that report at one hour
        // so long gallery imports are not rejected server-side, without
        // changing the 60 s GoldAccess limit the camera reads.
        val sendBodyAfterCheck = sendCheck.instructions.toList()
        val reportedLimitIndex = sendBodyAfterCheck.indexOfLast { instruction ->
            (instruction as? ReferenceInstruction)?.reference?.toString() == "Lu56;->e:J"
        }
        if (reportedLimitIndex < 0) {
            throw PatchException("Could not locate the reported Gold video duration.")
        }
        val reportedRegister =
            (sendBodyAfterCheck[reportedLimitIndex] as OneRegisterInstruction).registerA
        sendCheck.replaceInstructions(
            reportedLimitIndex,
            "const-wide/32 v$reportedRegister, 0x36ee80"
        )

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
        if (forcedSize > 0) {
            // Pin the size parameter at the method entry: the first block
            // copies it into v3 before the state dispatch, and resume
            // entries pass 0 for it. Overriding both keeps the identity
            // guard, the plan and the stock transformer on the same size.
            implementation.addInstruction(
                0,
                BuilderInstruction21s(Opcode.CONST_16, paramRegs[5], forcedSize)
            )
        }
        val body = implementation.instructions.toList()

        // Apply the staged bitrate to the encoder settings the transformer
        // constructs (only present when the stock path customizes them).
        // Done first so the earlier guard insertion cannot shift indices.
        val encoderInitIndex = body.indexOfFirst { instruction ->
            (instruction as? ReferenceInstruction)
                ?.reference
                ?.toString()
                ?.contains("Lalf;-><init>") == true
        }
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
                check-cast v$encoderRegister, Lalf;
            """.trimIndent()
        )

        // Apply the staged adaptive audio rate to the format the audio
        // encoder factory builds from. The factory method's first
        // parameter register (p1, after `this`) holds the format.
        LocketAudioEncoderFactoryFingerprint.matchSingle().method.apply {
            addInstructions(
                0,
                """
                    invoke-static {p1}, $VIDEO_CROP->applyPendingAudioBitrate(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object p1
                    check-cast p1, Lzl5;
                """.trimIndent()
            )
        }

        // Identity guard at the first-entry branch: the state-0 block starts
        // by wrapping the continuation result (Lzed;->c). Parameters still
        // hold (input, output, poster, duration, size, continuation) there,
        // and v9 is dead (its dispatch constant is overwritten by the MIME
        // check result before any read on this path).
        val stateZeroSites = body.indices.filter { index ->
            val reference = (body[index] as? ReferenceInstruction)?.reference
            reference is MethodReference &&
                reference.definingClass == "Lzed;" &&
                reference.name == "c"
        }
        if (stateZeroSites.size != 1) {
            val samples = body.filterIsInstance<ReferenceInstruction>()
                .mapNotNull { it.reference?.toString() }
                .filter { it.contains("zed") }
                .distinct()
            throw PatchException(
                "Expected 1 transformer first-entry site, found ${stateZeroSites.size}; " +
                    "zed references: $samples"
            )
        }
        // Inserted with builder instructions: the parameter registers sit
        // above v15 here, so they are first copied into dead low registers
        // (v11-v14 are only assigned later on this path). v9 is also dead
        // at the first-entry branch (its dispatch constant is overwritten
        // by the MIME check result before any read). Instructions are
        // inserted in reverse order at the same index.
        // Insert after the invoke + move-result pair: the first-entry label
        // stays on the invoke itself, so inserting before it would leave
        // the guard unreachable (dispatch jumps straight to the invoke).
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
        // Stage first and label it, so the guard's false branch lands on the
        // staging call (later insertions before it keep the label attached).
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
            BuilderInstruction22x(Opcode.MOVE_FROM16, 14, paramRegs[5])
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
    }
}
