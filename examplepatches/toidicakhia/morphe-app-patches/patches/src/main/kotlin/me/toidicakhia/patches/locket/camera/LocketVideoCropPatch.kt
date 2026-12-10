package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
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
        "and caps the remaining Media3 transcode so uploads stay under Locket's ~10 MB limit.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    extendWith("extensions/extension.mpe")

    execute {
        val method = LocketVideoTransformFingerprint.matchSingle().method
        val implementation = method.implementation
            ?: throw PatchException("Video transformer entry has no mutable implementation.")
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
        val slotWidths = method.parameters.map { if (it.type == "J" || it.type == "D") 2 else 1 }
        val paramRegs = mutableListOf(implementation.registerCount - 1 - slotWidths.sum())
        var previousWidth = 1
        for (width in slotWidths) {
            paramRegs += paramRegs.last() + previousWidth
            previousWidth = width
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
