package patapon888.morphe.patches.bestfiends.offline

import app.morphe.patcher.patch.PatchException
import java.io.File
import java.io.RandomAccessFile

/**
 * A function in a native library that is overwritten in place.
 *
 * @param offset File offset of the function.
 * @param original Expected first bytes of the function.
 * @param replacement Bytes to write at [offset]. Not longer than the function.
 */
internal class NativeFunctionPatch(
    val path: String,
    private val offset: Long,
    original: String,
    private val replacement: ByteArray,
) {
    private val original = original.hexToBytes()

    constructor(path: String, offset: Long, original: String, replacement: String) :
        this(path, offset, original, replacement.hexToBytes())

    fun apply(library: File) = RandomAccessFile(library, "rw").use { file ->
        val current = ByteArray(original.size)
        if (file.length() < offset + maxOf(original.size, replacement.size)) throw mismatch()
        file.seek(offset)
        file.readFully(current)
        // Writing at a wrong offset would corrupt the game, so only the known library is patched.
        if (!current.contentEquals(original)) throw mismatch()

        file.seek(offset)
        file.write(replacement)
    }

    private fun mismatch() = PatchException(
        "$path is not the library of Best Fiends 12.0.1. Use an unmodified APK of that version."
    )
}

private fun String.hexToBytes() =
    split(" ").map { it.toInt(16).toByte() }.toByteArray()
