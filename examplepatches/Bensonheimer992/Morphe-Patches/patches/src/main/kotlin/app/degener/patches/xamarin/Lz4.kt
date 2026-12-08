package app.degener.patches.xamarin

/**
 * The LZ4 block format (no frame), which Xamarin.Android uses for compressed assemblies.
 */
internal object Lz4 {
    private const val MIN_MATCH = 4
    private const val LAST_LITERALS = 5
    private const val MATCH_FIND_LIMIT = 12
    private const val MAX_OFFSET = 0xFFFF
    private const val HASH_BITS = 16

    fun decompress(src: ByteArray, offset: Int, length: Int, decompressedLength: Int): ByteArray {
        val dst = ByteArray(decompressedLength)
        var s = offset
        val end = offset + length
        var d = 0
        while (true) {
            val token = src[s++].toInt() and 0xFF
            var literals = token ushr 4
            if (literals == 15) {
                do {
                    val b = src[s++].toInt() and 0xFF
                    literals += b
                } while (b == 255)
            }
            System.arraycopy(src, s, dst, d, literals)
            s += literals
            d += literals
            if (s >= end) break

            val matchOffset = (src[s].toInt() and 0xFF) or (src[s + 1].toInt() and 0xFF shl 8)
            s += 2
            var matchLength = token and 15
            if (matchLength == 15) {
                do {
                    val b = src[s++].toInt() and 0xFF
                    matchLength += b
                } while (b == 255)
            }
            matchLength += MIN_MATCH
            require(matchOffset in 1..d) { "Invalid LZ4 match offset $matchOffset at $d" }
            var from = d - matchOffset
            if (matchOffset >= matchLength) {
                System.arraycopy(dst, from, dst, d, matchLength)
                d += matchLength
            } else {
                // An overlapping match repeats the last matchOffset bytes.
                repeat(matchLength) { dst[d++] = dst[from++] }
            }
        }
        require(d == decompressedLength) { "LZ4 data decompressed to $d bytes, expected $decompressedLength" }
        return dst
    }

    // ponytail: greedy single-probe matcher, a few percent larger than LZ4 HC (which Xamarin uses); fine for one assembly.
    fun compress(src: ByteArray): ByteArray {
        val out = Output(src.size + src.size / 255 + 16)
        val table = IntArray(1 shl HASH_BITS) { -1 }
        val matchEndLimit = src.size - LAST_LITERALS
        var anchor = 0
        var i = 0
        while (i < src.size - MATCH_FIND_LIMIT) {
            val sequence = int(src, i)
            val hash = (sequence * -1640531535) ushr (32 - HASH_BITS)
            val candidate = table[hash]
            table[hash] = i
            if (candidate < 0 || i - candidate > MAX_OFFSET || int(src, candidate) != sequence) {
                i++
                continue
            }
            var matchLength = MIN_MATCH
            while (i + matchLength < matchEndLimit && src[candidate + matchLength] == src[i + matchLength]) matchLength++

            val literals = i - anchor
            out.byte(minOf(literals, 15) shl 4 or minOf(matchLength - MIN_MATCH, 15))
            if (literals >= 15) out.length(literals - 15)
            out.bytes(src, anchor, literals)
            out.byte(i - candidate)
            out.byte((i - candidate) ushr 8)
            if (matchLength - MIN_MATCH >= 15) out.length(matchLength - MIN_MATCH - 15)
            i += matchLength
            anchor = i
        }
        val literals = src.size - anchor
        out.byte(minOf(literals, 15) shl 4)
        if (literals >= 15) out.length(literals - 15)
        out.bytes(src, anchor, literals)
        return out.toByteArray()
    }

    private fun int(b: ByteArray, i: Int) =
        (b[i].toInt() and 0xFF) or (b[i + 1].toInt() and 0xFF shl 8) or
            (b[i + 2].toInt() and 0xFF shl 16) or (b[i + 3].toInt() shl 24)

    private class Output(capacity: Int) {
        private var buffer = ByteArray(capacity)
        private var size = 0

        fun byte(value: Int) {
            buffer[size++] = value.toByte()
        }

        fun length(value: Int) {
            var rest = value
            while (rest >= 255) {
                byte(255)
                rest -= 255
            }
            byte(rest)
        }

        fun bytes(src: ByteArray, offset: Int, length: Int) {
            System.arraycopy(src, offset, buffer, size, length)
            size += length
        }

        fun toByteArray() = buffer.copyOf(size)
    }
}
