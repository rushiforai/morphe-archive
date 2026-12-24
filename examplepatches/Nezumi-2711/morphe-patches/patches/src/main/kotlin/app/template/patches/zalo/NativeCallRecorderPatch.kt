package app.template.patches.zalo

import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import java.nio.file.Files

private const val LIBRARY = "lib/arm64-v8a/libzrtc.so"

/** Stands for a BL with any target in a pattern; no pattern contains the word 0 or starts with a BL. */
private const val ANY_BL = 0
private const val BL_MASK = 0xfc000000.toInt()
private const val BL_OPCODE = 0x94000000.toInt()
private const val NOP = 0xd503201f.toInt()
private const val MOV_W2_22152 = 0x528ad102

/** CreateFileRecorder allocates 22176 bytes for the recorder. Only checked: the constructor fix relies on it. */
private val ALLOCATION = intArrayOf(0x2a0003f5, 0x528ad400, 0x2a0103f4, ANY_BL, 0xaa0003f3.toInt())

private val CONSTRUCTOR = intArrayOf(
    0x91006288.toInt(), 0xf9000a80.toInt(), 0xaa0803e0.toInt(), 0x2a1f03e1, 0x5281e702, 0x5285aa09,
    0x8b090293.toInt(), ANY_BL, 0xaa1303e0.toInt(),
)

private val STOP_RECORDING = intArrayOf(
    0xa9be7bfd.toInt(), 0xf9000bf3.toInt(), 0x910003fd.toInt(), 0x52800021, 0xaa0003f3.toInt(), ANY_BL,
    0x6f00e400, 0xf9400a60.toInt(), 0xf900267f.toInt(),
)

/** zrtc::AudioDevice::recordAudio(false). */
private val RECORD_AUDIO_STOP = intArrayOf(
    0xf94002c0.toInt(), 0xaa1f03e1.toInt(), 0xf9400008.toInt(), 0xf9400108.toInt(), 0xd63f0100.toInt(),
    0xf94002c0.toInt(), ANY_BL, 0xf90002df.toInt(), 0x390022df,
)

/** Returns the offset of the only place where [pattern] occurs as consecutive instructions. */
private fun findPattern(bytes: ByteArray, name: String, pattern: IntArray): Int {
    val first = pattern[0]
    var match = -1
    var matches = 0
    for (offset in 0..bytes.size - pattern.size * 4 step 4) {
        if (readUInt32LittleEndian(bytes, offset) != first) continue
        var index = 1
        while (index < pattern.size) {
            val word = readUInt32LittleEndian(bytes, offset + index * 4)
            val expected = pattern[index]
            val matched = if (expected == ANY_BL) (word and BL_MASK) == BL_OPCODE else word == expected
            if (!matched) break
            index++
        }
        if (index == pattern.size) {
            match = offset
            matches++
        }
    }
    check(matches == 1) { "Unexpected Zalo native call recorder pattern ($name): $matches matches" }
    return match
}

/**
 * Fixes crashes in Zalo's native 1-1 call recorder (webrtc::FileRecorderImpl in libzrtc.so, ARM64) by
 * rewriting three instructions.
 */
internal val nativeCallRecorderPatch = patch {
    execute {
        check(LIBRARY in listApkEntries("lib/arm64-v8a/")) { "Missing $LIBRARY" }
        val file = resourceFile(LIBRARY).toPath()
        val bytes = Files.readAllBytes(file)
        checkArm64Elf(bytes)

        // Find everything before writing anything.
        findPattern(bytes, "allocation", ALLOCATION)
        val constructor = findPattern(bytes, "constructor", CONSTRUCTOR)
        val stopRecording = findPattern(bytes, "StopRecording", STOP_RECORDING)
        val recordAudioStop = findPattern(bytes, "recordAudio stop", RECORD_AUDIO_STOP)

        // The memset from object offset 24 now covers the whole 22176-byte object. The constructor leaves the
        // two mix buffer fill counters (offsets 22056 and 22060) uninitialised, so in reused memory the audio
        // thread copies to a random address and the app crashes, typically on the second recording.
        writeUInt32LittleEndian(bytes, constructor + 4 * 4, MOV_W2_22152)
        // Skip WriteMixAudioData: this flush runs on the stopping thread without the lock the audio threads
        // use for the mix buffers. At most about 0.12 s of audio is lost at the end.
        writeUInt32LittleEndian(bytes, stopRecording + 5 * 4, NOP)
        // Skip DestroyFileRecorder: the mic and playout threads may still be using the recorder and nothing
        // locks them out. About 22 KB per recording stays allocated until the process ends; StopRecording has
        // already closed the file.
        writeUInt32LittleEndian(bytes, recordAudioStop + 6 * 4, NOP)

        Files.write(file, bytes)
    }
}
