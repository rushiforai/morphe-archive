package app.castlebusters.patches.oldskins.bundle

/**
 * LZ4 block format (no frame header), as used by chunk-compressed Unity bundles.
 */
internal object Lz4 {
    fun maxCompressedLength(length: Int) = length + length / 255 + 16

    /** Decodes one block of [srcLength] bytes into exactly [dstLength] bytes of [dst]. */
    fun decompress(src: ByteArray, srcOffset: Int, srcLength: Int, dst: ByteArray, dstLength: Int) {
        var s = srcOffset
        val end = srcOffset + srcLength
        var d = 0
        while (s < end) {
            val token = src[s++].toInt() and 0xFF

            var literals = token ushr 4
            if (literals == 15) {
                var b: Int
                do {
                    b = src[s++].toInt() and 0xFF
                    literals += b
                } while (b == 255)
            }
            System.arraycopy(src, s, dst, d, literals)
            s += literals
            d += literals
            if (s >= end) break

            val offset = (src[s].toInt() and 0xFF) or ((src[s + 1].toInt() and 0xFF) shl 8)
            s += 2
            var length = token and 15
            if (length == 15) {
                var b: Int
                do {
                    b = src[s++].toInt() and 0xFF
                    length += b
                } while (b == 255)
            }
            length += 4

            var m = d - offset
            if (offset == 0 || m < 0) throw IllegalStateException("Corrupt LZ4 block")
            if (offset >= length) {
                System.arraycopy(dst, m, dst, d, length)
                d += length
            } else {
                // Overlapping match: copy forward byte by byte.
                repeat(length) { dst[d++] = dst[m++] }
            }
        }
        check(d == dstLength) { "LZ4 block decoded to $d bytes, expected $dstLength" }
    }

    /**
     * Greedy single-pass compressor. Returns the compressed length written to [dst],
     * which must hold at least [maxCompressedLength] bytes. [table] is scratch space.
     */
    fun compress(src: ByteArray, length: Int, dst: ByteArray, table: IntArray = IntArray(HASH_SIZE)): Int {
        table.fill(-1)
        var anchor = 0
        var i = 0
        var d = 0
        // Spec: the last match starts at least 12 bytes before the end, the last 5 bytes are literals.
        val matchStartLimit = length - 12
        val matchEndLimit = length - 5

        while (i <= matchStartLimit) {
            val sequence = readInt(src, i)
            val h = (sequence * -1640531535) ushr (32 - HASH_BITS)
            val ref = table[h]
            table[h] = i
            if (ref < 0 || i - ref > 65535 || readInt(src, ref) != sequence) {
                i++
                continue
            }

            var start = i
            var refStart = ref
            while (start > anchor && refStart > 0 && src[start - 1] == src[refStart - 1]) {
                start--
                refStart--
            }
            var matchEnd = i + 4
            var r = ref + 4
            while (matchEnd < matchEndLimit && src[matchEnd] == src[r]) {
                matchEnd++
                r++
            }

            d = writeSequence(src, anchor, start - anchor, start - refStart, matchEnd - start, dst, d)
            anchor = matchEnd
            i = matchEnd
        }
        return writeSequence(src, anchor, length - anchor, 0, 0, dst, d)
    }

    private fun writeSequence(
        src: ByteArray, literalStart: Int, literals: Int,
        offset: Int, matchLength: Int, dst: ByteArray, start: Int,
    ): Int {
        var d = start
        val tokenPos = d++
        val matchNibble = if (matchLength == 0) 0 else minOf(matchLength - 4, 15)
        dst[tokenPos] = ((minOf(literals, 15) shl 4) or matchNibble).toByte()
        if (literals >= 15) d = writeLength(literals - 15, dst, d)
        System.arraycopy(src, literalStart, dst, d, literals)
        d += literals
        if (matchLength == 0) return d

        dst[d++] = offset.toByte()
        dst[d++] = (offset ushr 8).toByte()
        if (matchLength - 4 >= 15) d = writeLength(matchLength - 4 - 15, dst, d)
        return d
    }

    private fun writeLength(value: Int, dst: ByteArray, start: Int): Int {
        var rest = value
        var d = start
        while (rest >= 255) {
            dst[d++] = 255.toByte()
            rest -= 255
        }
        dst[d++] = rest.toByte()
        return d
    }

    private fun readInt(b: ByteArray, i: Int) =
        (b[i].toInt() and 0xFF) or ((b[i + 1].toInt() and 0xFF) shl 8) or
            ((b[i + 2].toInt() and 0xFF) shl 16) or (b[i + 3].toInt() shl 24)

    private const val HASH_BITS = 16
    const val HASH_SIZE = 1 shl HASH_BITS
}
