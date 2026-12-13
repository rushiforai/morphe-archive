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
        "caps the remaining Media3 transcode so uploads stay under Locket's 6 MiB Storage limit, " +
        "and allows videos up to a maximum length. Video size and the maximum recording " +
        "time can be changed in Locket Extra.",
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

        // The stock pipeline rejects videos at or above 6 MB (`6291456`) at
        // several stages: the post-transform validation, the review/send
        // media preparation (`m9d.d`) and the upload stage (`ud2`). Gallery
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
        // compares it with the Gold allowance stored in the GoldAccess value
        // (gold `f` when the Gold feature is present, standard `e`
        // otherwise), aborting with "Gold access changed" above that cap.
        // The camera recording limit is driven by the same Extra maximum
        // (the Record video patch), so pinning this send-time allowance —
        // both branches, keeping the stock +100 ms tolerance that follows
        // the loads — to the maximum recording time chosen in Locket Extra
        // lets long gallery imports pass up to exactly the length a fresh
        // recording may reach. The allowance load stays in place and its
        // register is overwritten with the Extra value right after, which
        // keeps the stock allowance when Extra is paused.
        val sendCheck = LocketSendDurationCheckFingerprint.matchSingle().method
        val sendBody = sendCheck.instructions.toList()
        val durationCheckIndex = sendBody.indexOfFirst { instruction ->
            (instruction as? ReferenceInstruction)?.reference?.toString() == "Ley8;->d(J)Z"
        }
        if (durationCheckIndex < 0) {
            throw PatchException("Could not locate the send-time video duration check.")
        }
        val moveResult = sendBody.getOrNull(durationCheckIndex + 1)
        if (moveResult?.opcode != Opcode.MOVE_RESULT) {
            throw PatchException("Send-time video duration check has no move-result.")
        }
        val allowanceSites = mutableListOf<Pair<Int, Int>>()
        for ((label, reference) in listOf("gold" to "Lz56;->f:J", "standard" to "Lz56;->e:J")) {
            val allowanceIndex =
                (durationCheckIndex - 1 downTo maxOf(0, durationCheckIndex - 16)).firstOrNull { candidate ->
                    (sendBody[candidate] as? ReferenceInstruction)?.reference?.toString() == reference
                } ?: throw PatchException(
                    "Could not locate the $label Gold allowance in the send-time check."
                )
            val allowanceRegister = (sendBody[allowanceIndex] as OneRegisterInstruction).registerA
            allowanceSites += allowanceIndex to allowanceRegister
        }

        // The same send pipeline also reports the standard Gold length to the
        // backend as part of the upload metadata. Pin that report to the
        // same maximum length so the backend allowance matches the local
        // check, matching the GoldAccess limit the camera reads.
        val reportedLimitIndex = sendBody.indexOfLast { instruction ->
            (instruction as? ReferenceInstruction)?.reference?.toString() == "Lz56;->e:J"
        }
        if (reportedLimitIndex < 0) {
            throw PatchException("Could not locate the reported Gold video duration.")
        }
        val reportedRegister =
            (sendBody[reportedLimitIndex] as OneRegisterInstruction).registerA
        allowanceSites += reportedLimitIndex to reportedRegister

        // Insert from the last site so earlier indices stay valid. Builder
        // instructions are used because the allowance register pair can sit
        // above v15, which the inline smali text parser rejects.
        val effectiveLengthReference = ImmutableMethodReference(
            SETTINGS,
            "effectiveMaxVideoLengthMs",
            listOf("J"),
            "J"
        )
        for ((siteIndex, allowanceRegister) in allowanceSites.sortedByDescending { it.first }) {
            val sendImplementation = sendCheck.implementation
                ?: throw PatchException("Send-time duration check has no mutable implementation.")
            sendImplementation.addInstruction(
                siteIndex + 1,
                BuilderInstruction3rc(
                    Opcode.INVOKE_STATIC_RANGE, allowanceRegister, 2,
                    effectiveLengthReference
                )
            )
            sendImplementation.addInstruction(
                siteIndex + 2,
                BuilderInstruction11x(Opcode.MOVE_RESULT_WIDE, allowanceRegister)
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
        // Pin the size parameter at the method entry to the size chosen in
        // Locket Extra: the first block copies it into v3 before the state
        // dispatch, and resume entries pass 0 for it. Passing the stock
        // parameter through the helper keeps Auto (and paused Extra) on the
        // stock sizing, while a forced size overrides both entry kinds so
        // the identity guard, the plan and the stock transformer agree.
        // Builder instructions for the same reason as the send-time sites:
        // the size parameter register sits above v15.
        implementation.addInstruction(
            0,
            BuilderInstruction3rc(
                Opcode.INVOKE_STATIC_RANGE, paramRegs[5], 1,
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
            BuilderInstruction11x(Opcode.MOVE_RESULT, paramRegs[5])
        )
        val body = implementation.instructions.toList()

        // Apply the staged bitrate to the encoder settings the transformer
        // constructs (only present when the stock path customizes them).
        // Done first so the earlier guard insertion cannot shift indices.
        val encoderInitIndex = body.indexOfFirst { instruction ->
            (instruction as? ReferenceInstruction)
                ?.reference
                ?.toString()
                ?.contains("Lplf;-><init>") == true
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
                check-cast v$encoderRegister, Lplf;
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
                    check-cast p1, Lem5;
                """.trimIndent()
            )
        }

        // Identity guard at the first-entry branch: the state-0 block starts
        // by wrapping the continuation result (Lpfd;->c). Parameters still
        // hold (input, output, poster, duration, size, continuation) there,
        // and v9 is dead (its dispatch constant is overwritten by the MIME
        // check result before any read on this path).
        val stateZeroSites = body.indices.filter { index ->
            val reference = (body[index] as? ReferenceInstruction)?.reference
            reference is MethodReference &&
                reference.definingClass == "Lpfd;" &&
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
