package app.dimen.patches.shinoneku.framerate

import app.dimen.patches.shinoneku.shared.Constants.COMPATIBILITY_SHINONEKU
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.logging.Logger

private const val LIBIL2CPP = "lib/arm64-v8a/libil2cpp.so"

/**
 * One AArch64 instruction of [CALCULATE_CURRENT_FRAME_RATE], compared under [mask].
 */
private class Word(val value: Int, val mask: Int = -1) {
    fun matches(word: Int) = word and mask == value
}

/** Any `bl`: the call targets differ between builds. */
private val BL = Word(0x94000000.toInt(), 0xFC000000.toInt())

/** `mov w0, w20`, the original argument of `Application.set_targetFrameRate`. */
private const val MOV_W0_W20 = 0x2A1403E0

private const val MOVZ_W0 = 0x52800000
private const val MOVZ_W0_MASK = 0xFFE0001F.toInt()

/** `movz w0, #value`. */
private fun movzW0(value: Int) = MOVZ_W0 or (value shl 5)

/**
 * The game's only write to `UnityEngine.Application.targetFrameRate` is in
 * `Neon.GraphicOption.CalculateCurrentFrameRate` (RVA 0x67DBA24 in 1.1.0, Unity 6000.3.23f1).
 * It runs at startup (`[RuntimeInitializeOnLoadMethod] GraphicOption.InitializeOnLoad`) and
 * passes `GraphicOption._targetFrameRate`, which the constructor hard-codes to 30.
 *
 * `null` marks [PATCHED_INDEX], the `mov w0, w20` that is replaced with `movz w0, #fps`.
 */
private val CALCULATE_CURRENT_FRAME_RATE: List<Word?> = listOf(
    Word(0xB9402274.toInt()), // ldr  w20, [x19, #0x20]   ; this._targetFrameRate
    Word(0xB940E408.toInt()), // ldr  w8, [x0, #0xe4]
    Word(0x35000048),         // cbnz w8, #+8
    BL,                       // bl   il2cpp_runtime_class_init
    null,                     // mov  w0, w20             ; <- patched
    Word(0xAA1F03E1.toInt()), // mov  x1, xzr
    BL,                       // bl   UnityEngine.Application.set_targetFrameRate
    Word(0x2A1F03E0),         // mov  w0, wzr
    Word(0xAA1F03E1.toInt()), // mov  x1, xzr
    BL,                       // bl   UnityEngine.QualitySettings.set_vSyncCount
    Word(0xAA1F03E0.toInt()), // mov  x0, xzr
    Word(0xB9001E7F.toInt()), // str  wzr, [x19, #0x1c]    ; this._vSyncCount = 0
    BL,                       // bl   UnityEngine.Application.get_targetFrameRate
    Word(0x1E620000),         // scvtf d0, w0
    Word(0x1E6E1001),         // fmov d1, #1.0
    Word(0x1E601820),         // fdiv d0, d1, d0
    Word(0xFD001660.toInt()), // str  d0, [x19, #0x28]     ; this._inverseTargetFrameRate
)

private val PATCHED_INDEX = CALCULATE_CURRENT_FRAME_RATE.indexOf(null)

/** File offset of [CALCULATE_CURRENT_FRAME_RATE] in 1.1.0 (RVA 0x67DBA5C), checked before scanning. */
private const val KNOWN_OFFSET_1_1_0 = 0x67D7A5CL

private fun matchesAt(words: IntArray, start: Int) = CALCULATE_CURRENT_FRAME_RATE.withIndex().all { (i, expected) ->
    val word = words[start + i]
    // Also accept a build this patch already changed.
    expected?.matches(word) ?: (word == MOV_W0_W20 || word and MOVZ_W0_MASK == MOVZ_W0)
}

private fun RandomAccessFile.readWords(offset: Long, buffer: ByteArray, byteCount: Int, words: IntArray): Int {
    seek(offset)
    readFully(buffer, 0, byteCount)
    val wordCount = byteCount / 4
    ByteBuffer.wrap(buffer, 0, byteCount).order(ByteOrder.LITTLE_ENDIAN).asIntBuffer().get(words, 0, wordCount)
    return wordCount
}

private fun RandomAccessFile.matchesAt(offset: Long): Boolean {
    val byteCount = CALCULATE_CURRENT_FRAME_RATE.size * 4
    if (offset < 0 || offset + byteCount > length()) return false
    val words = IntArray(CALCULATE_CURRENT_FRAME_RATE.size)
    readWords(offset, ByteArray(byteCount), byteCount, words)
    return matchesAt(words, 0)
}

/**
 * Find every 4-byte aligned offset of [CALCULATE_CURRENT_FRAME_RATE], stopping at the second, in chunks so
 * that the whole library is never held in memory.
 */
private fun RandomAccessFile.findAll(): List<Long> {
    val matches = mutableListOf<Long>()
    val chunkWords = 1 shl 20 // 4 MiB.
    val overlapWords = CALCULATE_CURRENT_FRAME_RATE.size - 1
    val buffer = ByteArray((chunkWords + overlapWords) * 4)
    val words = IntArray(chunkWords + overlapWords)
    val end = length() and 3L.inv()

    var chunkStart = 0L
    while (chunkStart < end) {
        val byteCount = minOf(buffer.size.toLong(), end - chunkStart).toInt()
        val wordCount = readWords(chunkStart, buffer, byteCount, words)
        // Starts past chunkWords are scanned again by the next chunk.
        for (i in 0 until minOf(chunkWords, wordCount - overlapWords)) {
            if (matchesAt(words, i)) {
                matches += chunkStart + i * 4L
                if (matches.size > 1) return matches
            }
        }
        chunkStart += chunkWords * 4L
    }
    return matches
}

@Suppress("unused")
val unlockFrameRatePatch = patch(
    name = "Unlock frame rate",
    description = "Raises the game's fixed 30 FPS limit to the selected frame rate. " +
        "120 FPS needs a display that supports 120 Hz.",
) {
    compatibleWith(COMPATIBILITY_SHINONEKU)

    val targetFrameRate by intOption(
        key = "targetFrameRate",
        default = 60,
        values = mapOf(
            "60 FPS" to 60,
            "120 FPS" to 120,
        ),
        title = "Target frame rate",
        description = "The frame rate the game runs at instead of 30 FPS.",
        required = true,
    ) { it == 60 || it == 120 }

    execute {
        val fps = targetFrameRate!!

        if (listApkEntries(LIBIL2CPP).isEmpty()) {
            throw PatchException(
                "$LIBIL2CPP is not in this APK. Patch the full arm64-v8a app (all splits merged), not base.apk alone."
            )
        }

        val library = resourceFile(LIBIL2CPP)
        RandomAccessFile(library, "rw").use { file ->
            val offset = if (file.matchesAt(KNOWN_OFFSET_1_1_0)) {
                KNOWN_OFFSET_1_1_0
            } else {
                val matches = file.findAll()
                matches.singleOrNull() ?: throw PatchException(
                    if (matches.isEmpty()) {
                        "GraphicOption.CalculateCurrentFrameRate was not found in $LIBIL2CPP. " +
                            "This app version is not supported (built for Unity 6000.3.23f1)."
                    } else {
                        "GraphicOption.CalculateCurrentFrameRate matched more than once in $LIBIL2CPP. This app version is not supported."
                    }
                )
            }

            val instructionOffset = offset + PATCHED_INDEX * 4L
            file.seek(instructionOffset)
            file.write(ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(movzW0(fps)).array())

            Logger.getLogger("UnlockFrameRatePatch").info(
                "Set Application.targetFrameRate to $fps at $LIBIL2CPP offset 0x${instructionOffset.toString(16)}"
            )
        }
    }
}
