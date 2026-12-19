package app.template.patches.cinemana

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_CINEMANA
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private object DownloadDisconnected68 : Fingerprint(
    definingClass = "Lcom/shabakaty/downloader/sd4;",
    name = "t",
)

private const val RECORD68 = "Lcom/shabakaty/downloader/pw0;"
private const val STATUS68 = "Lcom/shabakaty/downloader/xc4;"

@Suppress("unused")
val completedDownloadsPatch = patch(
    name = "Protect completed downloads",
    description = "Prevents the native downloader disconnect handler from marking completed downloads as failed.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CINEMANA)

    execute {
        val method = DownloadDisconnected68.method
        val impl = method.implementation ?: throw PatchException("Stage68 disconnect coroutine has no code")
        val body = impl.instructions.toList()

        // Original Cinemana 5.3.3 sd4.t: loop at code unit 65; the
        // unconditional ERROR assignment starts at 77 (v6 = pw0, v4 = scratch).
        // Validate the actual instructions/registers, including the existing
        // zero-task-ID branch back to the same Iterator.hasNext() call.
        val loop = 34
        val write = 40
        val skip = 43
        val hasNext = (body.getOrNull(loop) as? ReferenceInstruction)?.reference as? MethodReference
        val error = (body.getOrNull(write) as? ReferenceInstruction)?.reference as? FieldReference
        val statusWrite = (body.getOrNull(write + 1) as? ReferenceInstruction)?.reference as? FieldReference
        val taskId = (body.getOrNull(write + 2) as? ReferenceInstruction)?.reference as? FieldReference
        val statusRegs = body.getOrNull(write + 1) as? TwoRegisterInstruction
        val idRegs = body.getOrNull(write + 2) as? TwoRegisterInstruction
        val branch = body.getOrNull(skip)
        if (impl.registerCount != 7 || body.size <= skip ||
            body[loop].opcode != Opcode.INVOKE_INTERFACE ||
            hasNext?.definingClass != "Ljava/util/Iterator;" || hasNext?.name != "hasNext" ||
            hasNext?.returnType != "Z" ||
            body[write].opcode != Opcode.SGET_OBJECT ||
            error?.definingClass != STATUS68 || error?.name != "w" || error?.type != STATUS68 ||
            (body[write] as? OneRegisterInstruction)?.registerA != 4 ||
            body[write + 1].opcode != Opcode.IPUT_OBJECT ||
            statusWrite?.definingClass != RECORD68 || statusWrite?.name != "z" ||
            statusWrite?.type != STATUS68 || statusRegs?.registerA != 4 || statusRegs?.registerB != 6 ||
            body[write + 2].opcode != Opcode.IGET ||
            taskId?.definingClass != RECORD68 || taskId?.name != "r" || taskId?.type != "I" ||
            idRegs?.registerA != 4 || idRegs?.registerB != 6 ||
            branch?.opcode != Opcode.IF_EQZ || (branch as? OneRegisterInstruction)?.registerA != 4 ||
            (branch as? OffsetInstruction)?.codeOffset != -body.subList(loop, skip).sumOf { it.codeUnits }
        ) {
            throw PatchException("Stage68 native disconnect loop changed; refusing unsafe patch")
        }

        // pw0.c() is the original COMPLETED predicate (status xc4.y / -3).
        // Skip the entire mutation and DAO update ONLY for already-complete
        // records. Reuse dead scratch v4 and the native iterator target.
        // All other records retain the exact original path.
        val nextRecord = impl.newLabelForIndex(loop)
        method.addInstructions(write, """
            invoke-virtual {v6}, $RECORD68->c()Z
            move-result v4
        """.trimIndent())
        impl.addInstruction(write + 2, BuilderInstruction21t(Opcode.IF_NEZ, 4, nextRecord))
    }
}
