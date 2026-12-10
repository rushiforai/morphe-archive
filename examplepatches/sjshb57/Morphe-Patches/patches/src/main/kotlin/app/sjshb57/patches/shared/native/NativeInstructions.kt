package app.sjshb57.patches.shared.native

import app.morphe.patcher.patch.resourceFile
import java.io.RandomAccessFile

internal fun patchNativeInstructions(
    path: String,
    size: Long,
    offsets: List<Long>,
    expected: ByteArray,
    replacement: ByteArray,
    allowAlreadyPatched: Boolean = false,
) {
    require(expected.isNotEmpty() && expected.size % 4 == 0 && expected.size == replacement.size)
    RandomAccessFile(resourceFile(path), "rw").use { file ->
        check(file.length() == size) { "Unexpected native library size: $path" }
        offsets.forEach { offset ->
            require(offset >= 0 && offset % 4 == 0L && offset <= size - expected.size)
            file.seek(offset)
            val actual = ByteArray(expected.size)
            file.readFully(actual)
            check(actual.contentEquals(expected) || allowAlreadyPatched && actual.contentEquals(replacement)) {
                "Unexpected native instructions in $path at 0x${offset.toString(16)}"
            }
        }
        offsets.forEach { offset ->
            file.seek(offset)
            file.write(replacement)
        }
    }
}

internal fun patchNativePattern(path: String, pattern: String, replacement: String) {
    val expected = pattern.split(' ').map { it.toInt(16).toByte() }.toByteArray()
    val bytes = replacement.split(' ').map { it.toInt(16).toByte() }.toByteArray()
    require(bytes.isNotEmpty() && bytes.size <= expected.size && bytes.size % 4 == 0)
    RandomAccessFile(resourceFile(path), "rw").use { file ->
        val data = ByteArray(Math.toIntExact(file.length()))
        file.readFully(data)
        var match = -1
        for (offset in 0..data.size - expected.size step 4) {
            if (expected.indices.any { data[offset + it] != expected[it] }) continue
            check(match == -1) { "Multiple native pattern matches in $path" }
            match = offset
        }
        check(match >= 0) { "Native pattern not found in $path" }
        file.seek(match.toLong())
        file.write(bytes)
    }
}
