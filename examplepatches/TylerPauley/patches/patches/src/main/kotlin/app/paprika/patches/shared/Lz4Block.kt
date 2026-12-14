package app.paprika.patches.shared

/**
 * LZ4 block codec.
 *
 * .NET for Android stores every assembly as a "XALZ" blob: a 12 byte header
 * (magic, descriptor index, uncompressed length) followed by a raw LZ4 block.
 * Replacing a managed assembly therefore needs both directions: a decoder to read
 * the current assembly out of the store, and an encoder to put the edited one back.
 *
 * The encoder is the greedy hash-chain-free variant (the same shape as LZ4's
 * `LZ4_compress_default`), which is what keeps the rebuilt store within a few
 * percent of the original. Every encode is round-trip verified by the caller
 * before it is written, so a codec bug fails the patch instead of corrupting the APK.
 */
internal object Lz4Block {
    private const val MIN_MATCH = 4
    private const val MAX_DISTANCE = 0xFFFF
    private const val HASH_BITS = 16
    private const val LAST_LITERALS = 5
    private const val MATCH_FIND_LIMIT = 12

    fun decompress(source: ByteArray, sourceOffset: Int, sourceLength: Int, outputSize: Int): ByteArray {
        val output = ByteArray(outputSize)
        var ip = sourceOffset
        val iend = sourceOffset + sourceLength
        var op = 0
        var guard = 0

        while (true) {
            if (ip >= iend || op >= outputSize) break
            if (++guard > outputSize + 16) throw IllegalStateException("LZ4 stream did not terminate")

            val token = source[ip++].toInt() and 0xFF
            var literals = token ushr 4
            if (literals == 15) {
                while (true) {
                    if (ip >= iend) throw IllegalStateException("LZ4 literal length runs past the input")
                    val extra = source[ip++].toInt() and 0xFF
                    literals += extra
                    if (extra != 255) break
                }
            }
            if (ip + literals > iend) throw IllegalStateException("LZ4 literals run past the input")
            if (op + literals > outputSize) throw IllegalStateException("LZ4 literals run past the output")
            System.arraycopy(source, ip, output, op, literals)
            ip += literals
            op += literals
            if (op >= outputSize) break

            if (ip + 2 > iend) throw IllegalStateException("LZ4 offset runs past the input")
            val distance = (source[ip].toInt() and 0xFF) or ((source[ip + 1].toInt() and 0xFF) shl 8)
            ip += 2
            if (distance == 0 || distance > op) throw IllegalStateException("LZ4 match distance $distance is out of range")

            var matchLength = token and 0x0F
            if (matchLength == 15) {
                while (true) {
                    if (ip >= iend) throw IllegalStateException("LZ4 match length runs past the input")
                    val extra = source[ip++].toInt() and 0xFF
                    matchLength += extra
                    if (extra != 255) break
                }
            }
            matchLength += MIN_MATCH

            // The final match may be truncated by the output boundary, as LZ4 decoders do.
            if (op + matchLength > outputSize) matchLength = outputSize - op
            var match = op - distance
            var remaining = matchLength
            while (remaining-- > 0) output[op++] = output[match++]
        }

        return output
    }

    fun compress(source: ByteArray): ByteArray {
        val output = Bytes.Buffer(source.size / 2 + 64)
        val table = IntArray(1 shl HASH_BITS) { -1 }
        val length = source.size
        var anchor = 0
        var position = 0

        if (length >= MATCH_FIND_LIMIT + LAST_LITERALS) {
            val limit = length - LAST_LITERALS
            while (position < limit - MATCH_FIND_LIMIT) {
                val hash = hash(readInt(source, position))
                val reference = table[hash]
                table[hash] = position
                if (reference < 0 || position - reference > MAX_DISTANCE ||
                    readInt(source, reference) != readInt(source, position)
                ) {
                    position++
                    continue
                }

                var matchLength = MIN_MATCH
                while (position + matchLength < limit &&
                    source[reference + matchLength] == source[position + matchLength]
                ) {
                    matchLength++
                }

                writeSequence(output, source, anchor, position - anchor, position - reference, matchLength)
                position += matchLength
                anchor = position
            }
        }

        writeLastLiterals(output, source, anchor, length - anchor)
        return output.toByteArray()
    }

    private fun readInt(source: ByteArray, offset: Int): Int =
        (source[offset].toInt() and 0xFF) or
            ((source[offset + 1].toInt() and 0xFF) shl 8) or
            ((source[offset + 2].toInt() and 0xFF) shl 16) or
            ((source[offset + 3].toInt() and 0xFF) shl 24)

    private fun hash(value: Int): Int = ((value * -1640531535) ushr (32 - HASH_BITS)) and ((1 shl HASH_BITS) - 1)

    private fun writeSequence(
        output: Bytes.Buffer,
        source: ByteArray,
        literalStart: Int,
        literalLength: Int,
        distance: Int,
        matchLength: Int,
    ) {
        val matchCode = matchLength - MIN_MATCH
        val tokenPosition = output.size
        output.writeByte(0)
        output.data[tokenPosition] =
            (((if (literalLength < 15) literalLength else 15) shl 4) or (if (matchCode < 15) matchCode else 15)).toByte()

        if (literalLength >= 15) writeLength(output, literalLength - 15)
        output.write(source, literalStart, literalLength)

        output.writeByte(distance and 0xFF)
        output.writeByte((distance ushr 8) and 0xFF)

        if (matchCode >= 15) writeLength(output, matchCode - 15)
    }

    private fun writeLastLiterals(output: Bytes.Buffer, source: ByteArray, start: Int, literalLength: Int) {
        val tokenPosition = output.size
        output.writeByte(0)
        val code = if (literalLength < 15) literalLength else 15
        output.data[tokenPosition] = (code shl 4).toByte()
        if (literalLength >= 15) writeLength(output, literalLength - 15)
        output.write(source, start, literalLength)
    }

    private fun writeLength(output: Bytes.Buffer, length: Int) {
        var remaining = length
        while (remaining >= 255) {
            output.writeByte(255)
            remaining -= 255
        }
        output.writeByte(remaining)
    }

    /**
     * Encodes [source] and proves the result decodes back to it. Used before every
     * store write so a codec regression cannot ship a broken assembly.
     */
    fun compressVerified(source: ByteArray): ByteArray {
        val compressed = compress(source)
        val decoded = decompress(compressed, 0, compressed.size, source.size)
        if (!decoded.contentEquals(source)) {
            throw IllegalStateException("LZ4 round trip mismatch: the rebuilt assembly does not decode back")
        }
        return compressed
    }
}
