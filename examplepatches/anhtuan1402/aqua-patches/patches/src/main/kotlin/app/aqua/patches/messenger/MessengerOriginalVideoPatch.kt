package app.aqua.patches.messenger

import app.aqua.patches.shared.Constants.COMPATIBILITY_MESSENGER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val MEDIA_TRANSCODER = "Lcom/facebook/msys/mci/transcoder/DefaultMediaTranscoder;"
private const val VIDEO_PASSTHROUGH_MARK = "mci_video_passthrough"

private object VideoTranscodeFingerprint : Fingerprint(
    definingClass = MEDIA_TRANSCODER,
    returnType = "V",
    parameters = listOf(
        "Lcom/facebook/msys/mci/TranscodeVideoCompletionCallback;",
        "Lcom/facebook/msys/mci/VideoEdits;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/util/Map;",
    ),
    filters = listOf(
        string(VIDEO_PASSTHROUGH_MARK),
    ),
)

private fun Instruction.wide() = (this as? WideLiteralInstruction)?.wideLiteral
private fun Instruction.field() = (this as? ReferenceInstruction)?.reference as? FieldReference

private fun Method.videoPassthroughSite(): Int {
    val code = implementation?.instructions?.toList()
        ?: throw PatchException("Original video: no code")
    fun narrow(at: Int, value: Int) = (code[at] as? NarrowLiteralInstruction)?.narrowLiteral == value
    fun constantMargin(c: Int) = code[c + 1].opcode == Opcode.IF_GEZ &&
        code[c - 4].opcode == Opcode.CONST_WIDE_16 && code[c - 4].wide() == 8000L &&
        code[c - 2].opcode == Opcode.CONST_WIDE_32 && code[c - 2].wide() == 5_000_000L &&
        code[c - 3].opcode == Opcode.DIV_LONG_2ADDR && code[c - 5].opcode == Opcode.MUL_LONG_2ADDR
    fun configuredMargin(c: Int) = c >= 11 && code[c + 1].opcode == Opcode.IF_LTZ &&
        code[c - 6].opcode == Opcode.CONST_WIDE_16 && code[c - 6].wide() == 8000L &&
        narrow(c - 3, 1000) && code[c - 2].opcode == Opcode.INT_TO_LONG
    // 593 loads the duration one instruction later and uses a two-address divide.
    fun compactMargin(c: Int) = code[c + 1].opcode == Opcode.IF_LTZ &&
        code[c - 5].opcode == Opcode.CONST_WIDE_16 && code[c - 5].wide() == 8000L &&
        code[c - 4].opcode == Opcode.DIV_LONG_2ADDR && code[c - 3].opcode == Opcode.MUL_INT_LIT16 &&
        narrow(c - 3, 1000) && code[c - 2].opcode == Opcode.INT_TO_LONG && code[c - 1].opcode == Opcode.ADD_LONG_2ADDR
    val sites = (9 until code.size - 1).filter { c ->
        code[c].opcode == Opcode.CMP_LONG && (constantMargin(c) || configuredMargin(c) || compactMargin(c))
    }
    val c = sites.singleOrNull()
        ?: throw PatchException("Original video: expected 1 size check, found ${sites.size}")
    val cmp = code[c] as ThreeRegisterInstruction
    val size = cmp.registerB
    val margin = cmp.registerC
    val result = cmp.registerA
    val constant = constantMargin(c)
    val bytesField = code[if (constant) c - 9 else c - 11].field()
    val durationField = code[if (constant) c - 6 else if (compactMargin(c)) c - 7 else c - 8].field()
    val bytes = code[if (constant) c - 9 else c - 11] as? TwoRegisterInstruction
    val inlineMetadataOk = bytes != null && bytes.registerA == size &&
        bytesField?.type == "J" && durationField?.type == "J" &&
        bytesField.definingClass == durationField.definingClass
    // Messenger 591.x hoists the video byte-size iget-wide earlier and keeps it in v16/v17.
    val hoistedMetadataOk = durationField?.type == "J" &&
        margin <= 14 && margin != result && margin + 1 != result
    if (!inlineMetadataOk && !hoistedMetadataOk) {
        throw PatchException("Original video: unexpected metadata reads")
    }
    if (result > 15 || result == size || result == size + 1 || (size + 1 > 15 && !hoistedMetadataOk)) {
        throw PatchException("Original video: registers out of range")
    }
    if ((code[c + 1] as OneRegisterInstruction).registerA != result || (c + 1) in jumpTargets()) {
        throw PatchException("Original video: branch changed")
    }
    return c
}

@Suppress("unused")
val messengerOriginalVideoPatch = patch(
    name = "Send original quality videos",
    description = "Skips Messenger video re-encoding and sends original video files up to 25 MB " +
        "(toggleable in Aqua Settings).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    extendWith("extensions/extension.mpe")

    execute {
        check(VideoTranscodeFingerprint.matchAll(1..1).size == 1)
        val method = VideoTranscodeFingerprint.method
        val c = method.videoPassthroughSite()
        val cmp = method.implementation!!.instructions.elementAt(c) as ThreeRegisterInstruction
        val result = cmp.registerA
        val size = cmp.registerB
        val margin = cmp.registerC
        val callSmali = if (size + 1 <= 15) {
            """
                invoke-static {v$result, v$size, v${size + 1}}, $MESSENGER_PRIVACY->videoPassthrough(IJ)I
                move-result v$result
            """.trimIndent()
        } else {
            // Copy wide file-size register into the dead margin pair so invoke-static stays in v0..v15.
            """
                move-wide/from16 v$margin, v$size
                invoke-static {v$result, v$margin, v${margin + 1}}, $MESSENGER_PRIVACY->videoPassthrough(IJ)I
                move-result v$result
            """.trimIndent()
        }
        method.addInstructions(c + 1, callSmali)

        ensureMessengerEnvInit()
        attachMessengerSettings("attachOriginalVideo")
    }
}
