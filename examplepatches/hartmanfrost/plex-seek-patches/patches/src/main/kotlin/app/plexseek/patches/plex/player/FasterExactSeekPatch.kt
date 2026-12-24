package app.plexseek.patches.plex.player

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.literal
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intSliderOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.plexseek.patches.shared.Constants.COMPATIBILITY_PLEX
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val EXTENSION_CLASS = "Lapp/plexseek/extension/SeekTuning;"

// media3 C.BUFFER_FLAG_HAS_SUPPLEMENTAL_DATA and C.BUFFER_FLAG_NOT_DEPENDED_ON.
private const val BUFFER_FLAG_HAS_SUPPLEMENTAL_DATA = 0x10000000
private const val BUFFER_FLAG_NOT_DEPENDED_ON = 0x4000000

/**
 * `MediaCodecVideoRenderer.shouldDiscardDecoderInputBuffer(DecoderInputBuffer)` of media3 1.11.
 *
 * For a sample before the seek position (or one that is predicted to be late) it returns true,
 * and the sample never reaches the decoder, if the extractor flagged it as not depended on.
 * Plex's FFmpeg extractor does not set that flag, so nothing is ever discarded.
 *
 * ```java
 * if (buffer.hasSupplementalData()) return false;
 * boolean bufferDiscarded = false;
 * if (buffer.notDependedOn()) {          // <- hooked
 *   bufferDiscarded = true;
 *   buffer.clear();
 * } else if (av1SampleDependencyParser != null && codecInfo.mimeType.equals("video/av01") ...
 * ```
 */
private object ShouldDiscardDecoderInputBufferFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("L"),
    filters = listOf(
        literal(BUFFER_FLAG_HAS_SUPPLEMENTAL_DATA),
        literal(BUFFER_FLAG_NOT_DEPENDED_ON),
        string("video/av01"),
    )
)

@Suppress("unused")
val fasterExactSeekPatch = patch(
    name = "Faster exact seeking",
    description = "Seeking stays frame exact, but the frames between the previous keyframe and the seek " +
        "position are decoded faster: the decoder is told to run above the film's frame rate, and frames " +
        "no other frame depends on are not decoded at all.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PLEX)

    extendWith("extensions/plexseek.mpe")

    val decoderOperatingRate by intSliderOption(
        key = "decoderOperatingRate",
        min = 0,
        max = 480,
        default = 240,
        step = 30,
        title = "Video decoder operating rate (frames per second)",
        description = "The rate the hardware decoder is asked to be ready for. Plex asks for the frame rate " +
            "of the film. 0 keeps that."
    )

    val skipNonReferenceFrames by booleanOption(
        key = "skipNonReferenceFrames",
        default = true,
        title = "Skip non-reference frames before the seek position",
        description = "Leaves out the frames no other frame is predicted from while decoding up to the seek " +
            "position. Only H.264. Turn off if the picture breaks up right after a seek."
    )

    execute {
        Fingerprint(definingClass = EXTENSION_CLASS, name = "optDecoderOperatingRate", returnType = "I")
            .method.returnEarly(decoderOperatingRate!!)
        Fingerprint(definingClass = EXTENSION_CLASS, name = "optSkipNonReferenceFrames", returnType = "Z")
            .method.returnEarly(skipNonReferenceFrames!!)

        val discardMatch = ShouldDiscardDecoderInputBufferFingerprint.match()
        val videoRenderer = discardMatch.classDef

        // 1. Treat H.264 non-reference frames as "not depended on".
        discardMatch.method.let { method ->
            val instructions = method.implementation!!.instructions
            val bufferType = method.parameterTypes.single().toString()
            val flagIndex = discardMatch.instructionMatches[1].index

            // const FLAG; invoke buffer.getFlag(FLAG); move-result vR; if-eqz vR
            val resultIndex = flagIndex + 2
            val result = instructions.getOrNull(resultIndex)
            val branch = instructions.getOrNull(resultIndex + 1)
            if (result?.opcode != Opcode.MOVE_RESULT || branch?.opcode != Opcode.IF_EQZ) {
                throw PatchException("${videoRenderer.type}: unexpected code after the not-depended-on flag check")
            }
            val register = (result as OneRegisterInstruction).registerA

            // buffer.data, the first ByteBuffer field of the buffer the method reads.
            val dataField = instructions.firstNotNullOfOrNull { instruction ->
                if (instruction.opcode != Opcode.IGET_OBJECT) return@firstNotNullOfOrNull null
                val field = (instruction as ReferenceInstruction).reference as FieldReference
                field.takeIf { it.definingClass == bufferType && it.type == "Ljava/nio/ByteBuffer;" }
            } ?: throw PatchException("${videoRenderer.type}: sample data field not found")

            method.addInstructionsWithLabels(
                resultIndex + 1,
                """
                    if-nez v$register, :flagged
                    iget-object v$register, p1, $dataField
                    invoke-static/range { v$register .. v$register }, $EXTENSION_CLASS->isNonReferenceFrame(Ljava/nio/ByteBuffer;)Z
                    move-result v$register
                """,
                ExternalLabel("flagged", branch)
            )
        }

        // 2. getCodecOperatingRateV23(float targetPlaybackSpeed, Format format, Format[] streamFormats)
        val operatingRate = videoRenderer.methods.singleOrNull {
            it.returnType == "F" && it.parameterTypes.size == 3 &&
                it.parameterTypes[0].toString() == "F" && it.parameterTypes[2].toString().startsWith("[")
        } ?: throw PatchException("${videoRenderer.type}: getCodecOperatingRateV23 not found")

        val returns = operatingRate.implementation!!.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN }
        if (returns.isEmpty()) throw PatchException("${videoRenderer.type}: operating rate is never returned")

        // Later indices first, so earlier ones stay valid.
        returns.reversed().forEach { (index, instruction) ->
            val register = (instruction as OneRegisterInstruction).registerA
            operatingRate.addInstructionsAtControlFlowLabel(
                index,
                """
                    invoke-static/range { v$register .. v$register }, $EXTENSION_CLASS->operatingRate(F)F
                    move-result v$register
                """
            )
        }
    }
}
