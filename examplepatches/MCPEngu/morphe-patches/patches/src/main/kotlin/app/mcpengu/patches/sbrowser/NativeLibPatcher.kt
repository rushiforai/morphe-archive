package app.mcpengu.patches.sbrowser

import app.morphe.patcher.patch.PatchException
import java.io.File
import java.nio.ByteBuffer
import java.nio.channels.FileChannel
import java.nio.file.StandardOpenOption

/**
 * Streaming, zero-full-file-allocation binary pattern scanner and in-place patcher for large
 * native libraries (e.g. `libterrace.so`, ~200 MB).
 *
 * Scans the file once in 2 MB chunks using Boyer-Moore-Horspool bad-character tables for all
 * requested patterns simultaneously, and writes only the patched bytes in-place via [FileChannel].
 */
internal object NativeLibPatcher {
    private const val CHUNK_SIZE = 2 * 1024 * 1024

    /**
     * Scans [file] in a single streaming pass and returns up to 2 match offsets for each needle
     * in [needles] (2 matches are sufficient to prove non-uniqueness without scanning further).
     */
    fun findUpToTwoEach(file: File, needles: List<ByteArray>): Map<ByteArray, List<Long>> {
        if (needles.isEmpty()) return emptyMap()
        var maxLen = 0
        for (n in needles) {
            require(n.isNotEmpty()) { "Needle must not be empty" }
            if (n.size > maxLen) maxLen = n.size
        }

        val overlap = (maxLen - 1).coerceAtLeast(0)
        val buf = ByteArray(CHUNK_SIZE + overlap)
        val tables = Array(needles.size) { buildBadCharTable(needles[it]) }
        val matches = Array(needles.size) { ArrayList<Long>(2) }
        var remainingPatterns = needles.size

        FileChannel.open(file.toPath(), StandardOpenOption.READ).use { ch ->
            var carry = 0
            var totalBytesRead = 0L

            while (remainingPatterns > 0) {
                val readStart = carry
                var filled = 0
                while (readStart + filled < buf.size) {
                    val bb = ByteBuffer.wrap(buf, readStart + filled, buf.size - readStart - filled)
                    val n = ch.read(bb)
                    if (n < 0) break
                    filled += n
                }
                if (filled == 0) break

                val totalValid = carry + filled
                val baseOffset = totalBytesRead - carry
                totalBytesRead += filled

                for (p in needles.indices) {
                    val list = matches[p]
                    if (list.size >= 2) continue
                    val needle = needles[p]
                    if (totalValid < needle.size) continue

                    val startIdx = if (baseOffset == 0L) 0 else (carry - (needle.size - 1)).coerceAtLeast(0)
                    val endIdx = totalValid - needle.size
                    val table = tables[p]
                    var idx = startIdx
                    while (idx <= endIdx) {
                        val found = bmhIndexOf(buf, idx, totalValid, needle, table)
                        if (found < 0) break
                        list.add(baseOffset + found)
                        if (list.size >= 2) {
                            remainingPatterns--
                            break
                        }
                        idx = found + 1
                    }
                }

                if (readStart + filled < buf.size) break // EOF reached
                val newCarry = overlap.coerceAtMost(totalValid)
                if (newCarry > 0) {
                    System.arraycopy(buf, totalValid - newCarry, buf, 0, newCarry)
                }
                carry = newCarry
            }
        }

        val result = IdentityHashMapLike(needles.size)
        for (p in needles.indices) {
            result[needles[p]] = matches[p]
        }
        return result
    }

    /**
     * Requires [needle] to appear exactly once in [matches] (from [findUpToTwoEach]),
     * throwing a [PatchException] otherwise.
     */
    fun requireUnique(
        matches: Map<ByteArray, List<Long>>,
        needle: ByteArray,
        notFoundMessage: String,
        ambiguousMessage: String,
    ): Long {
        val offsets = matches[needle] ?: emptyList()
        if (offsets.isEmpty()) throw PatchException(notFoundMessage)
        if (offsets.size > 1) throw PatchException(ambiguousMessage)
        return offsets[0]
    }

    /**
     * Applies [edits] in-place on [file] via a single [FileChannel] open for read/write.
     */
    fun patchInPlace(file: File, block: (FileChannel) -> Unit) {
        FileChannel.open(file.toPath(), StandardOpenOption.READ, StandardOpenOption.WRITE).use { ch ->
            block(ch)
        }
    }

    fun readBytesAt(ch: FileChannel, offset: Long, length: Int): ByteArray {
        val out = ByteArray(length)
        val bb = ByteBuffer.wrap(out)
        var pos = offset
        while (bb.hasRemaining()) {
            val n = ch.read(bb, pos)
            if (n < 0) throw PatchException("Unexpected EOF reading $length bytes at 0x${offset.toString(16)}")
            pos += n
        }
        return out
    }

    fun writeAt(ch: FileChannel, offset: Long, data: ByteArray) {
        val bb = ByteBuffer.wrap(data)
        var pos = offset
        while (bb.hasRemaining()) {
            pos += ch.write(bb, pos)
        }
    }

    private fun buildBadCharTable(needle: ByteArray): IntArray {
        val table = IntArray(256) { needle.size }
        val last = needle.size - 1
        for (i in 0 until last) {
            table[needle[i].toInt() and 0xFF] = last - i
        }
        return table
    }

    private fun bmhIndexOf(
        haystack: ByteArray,
        startIdx: Int,
        limit: Int,
        needle: ByteArray,
        badChar: IntArray,
    ): Int {
        val m = needle.size
        val last = m - 1
        var i = startIdx
        val maxStart = limit - m
        val lastByte = needle[last]
        while (i <= maxStart) {
            val tail = haystack[i + last]
            if (tail == lastByte) {
                var j = last - 1
                while (j >= 0 && haystack[i + j] == needle[j]) j--
                if (j < 0) return i
            }
            i += badChar[tail.toInt() and 0xFF]
        }
        return -1
    }

    private fun IdentityHashMapLike(capacity: Int): java.util.IdentityHashMap<ByteArray, List<Long>> =
        java.util.IdentityHashMap(capacity)
}
