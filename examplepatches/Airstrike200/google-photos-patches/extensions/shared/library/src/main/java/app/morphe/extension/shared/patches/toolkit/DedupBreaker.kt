@file:Suppress("MagicNumber") // the media formats' byte layouts

package app.morphe.extension.shared.patches.toolkit

import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStream
import java.io.RandomAccessFile
import java.util.zip.CRC32

/**
 * Writes a comment into a media file in a way its format ignores, so the copy's bytes, and with
 * them Photos' dedup key, differ from the original's. A file that does not parse is left as it was.
 */
internal object DedupBreaker {
    @JvmStatic
    @Throws(IOException::class)
    fun tag(file: File, token: String): Boolean =
        // The file keeps its modified time, which Photos uses to date a file with no embedded date.
        MtimeGuard.preserving(file) { Container.detect(file)?.tag(file, token) ?: false }
}

private val PNG_SIGNATURE = byteArrayOf(-119, 80, 78, 71, 13, 10, 26, 10)
private val PNG_IEND = byteArrayOf(0, 0, 0, 0, 73, 69, 78, 68, -82, 66, 96, -126)
private val EBML_MAGIC = byteArrayOf(0x1A, 0x45, -33, -93)
private const val JPEG_SOI_BYTES = 2L
private const val JPEG_MAX_COMMENT = 65_533
private const val GIF_MAX_BLOCK = 255
private const val EBML_MAX_VOID = 126
private const val COPY_BUFFER = 65_536

private enum class Container {
    /**
     * A COM segment in front of all others. Behind the APPn segments it would come between a
     * second picture at the end of the file, such as an Ultra HDR photo's gain map, and the header
     * that says how far away it is: the photo would lose its HDR.
     */
    JPEG {
        override fun tag(file: File, token: String): Boolean =
            RandomAccessFile(file, "rw").use { input ->
                if (!jpegHeaderIsWellFormed(input)) return false
                val payload = token.toByteArray(Charsets.UTF_8)
                val payloadLength = minOf(payload.size, JPEG_MAX_COMMENT)
                shiftTail(input, JPEG_SOI_BYTES, payloadLength + 4)
                input.seek(JPEG_SOI_BYTES)
                input.write(0xFF)
                input.write(0xFE)
                input.writeShort(payloadLength + 2)
                input.write(payload, 0, payloadLength)
                true
            }
    },

    /** A trailing `free` box, once every box is known to be well formed. */
    ISO_BMFF {
        override fun tag(file: File, token: String): Boolean {
            val length = file.length()
            if (!RandomAccessFile(file, "r").use(::boxesAreWellFormed)) {
                return false
            }
            val payload = token.toByteArray(Charsets.UTF_8)
            val size = 8L + payload.size
            appendOrRestore(file, length) { output ->
                output.write(bigEndianInt(size) + "free".toByteArray(Charsets.US_ASCII))
                output.write(payload)
            }
            return true
        }
    },

    /** A `tEXt` chunk just before `IEND`. */
    PNG {
        override fun tag(file: File, token: String): Boolean {
            val text = "Comment\u0000$token".toByteArray(Charsets.ISO_8859_1)
            val type = "tEXt".toByteArray(Charsets.US_ASCII)
            val crc =
                CRC32().apply {
                    update(type)
                    update(text)
                }
            return RandomAccessFile(file, "rw").use { output ->
                val length = output.length()
                val valid =
                    length >= PNG_SIGNATURE.size + PNG_IEND.size && endsWith(output, PNG_IEND)
                val end = length - PNG_IEND.size
                valid &&
                    rewriteOrRestore(
                        output,
                        length,
                        {
                            output.seek(end)
                            output.write(PNG_IEND)
                        },
                    ) {
                        output.setLength(end)
                        output.seek(end)
                        output.writeInt(text.size)
                        output.write(type)
                        output.write(text)
                        output.writeInt(crc.value.toInt())
                        output.write(PNG_IEND)
                    }
            }
        }
    },

    /** A comment extension just before the trailer. */
    GIF {
        override fun tag(file: File, token: String): Boolean {
            val payload = token.toByteArray(Charsets.UTF_8)
            val blockLength = minOf(payload.size, GIF_MAX_BLOCK)
            if (blockLength == 0) {
                return false
            }
            return RandomAccessFile(file, "rw").use { output ->
                val length = output.length()
                val valid =
                    length >= 14 &&
                        isGif(readHeader(output, 6)) &&
                        endsWith(output, byteArrayOf(0x3B))
                val trailer = length - 1
                valid &&
                    rewriteOrRestore(
                        output,
                        length,
                        {
                            output.seek(trailer)
                            output.write(0x3B)
                        },
                    ) {
                        output.seek(trailer)
                        output.write(byteArrayOf(0x21, -2, blockLength.toByte()))
                        output.write(payload, 0, blockLength)
                        output.write(byteArrayOf(0x00, 0x3B))
                    }
            }
        }
    },

    /** A trailing `JUNK` chunk, with the RIFF size raised to cover it. */
    WEBP {
        override fun tag(file: File, token: String): Boolean {
            val payload = token.toByteArray(Charsets.UTF_8)
            if (payload.isEmpty()) {
                return false
            }
            val pad = payload.size and 1
            return RandomAccessFile(file, "rw").use { output ->
                val length = output.length()
                val header = if (length >= 12) readHeader(output, 12) else ByteArray(12)
                val riffSize = littleEndianInt(header, 4)
                val newRiffSize = riffSize + 8L + payload.size + pad
                val valid =
                    length >= 12 &&
                        isWebp(header) &&
                        riffSize + 8L == length &&
                        riffChunksAreWellFormed(output, length) &&
                        newRiffSize < 0xFFFFFFFFL
                val restore = {
                    output.seek(4)
                    output.write(header, 4, 4)
                }
                valid &&
                    rewriteOrRestore(output, length, restore) {
                        output.seek(length)
                        output.write(
                            "JUNK".toByteArray(Charsets.US_ASCII) +
                                littleEndianInt(payload.size.toLong())
                        )
                        output.write(payload)
                        if (pad != 0) {
                            output.write(0)
                        }
                        output.seek(4)
                        output.write(littleEndianInt(newRiffSize))
                    }
            }
        }
    },

    /** A trailing Void element. */
    EBML {
        override fun tag(file: File, token: String): Boolean {
            val payload = token.toByteArray(Charsets.UTF_8)
            val voidLength = minOf(payload.size, EBML_MAX_VOID)
            if (voidLength == 0) {
                return false
            }
            return RandomAccessFile(file, "rw").use { output ->
                val length = output.length()
                val valid = length >= 16 && readHeader(output, 4).contentEquals(EBML_MAGIC)
                valid &&
                    rewriteOrRestore(output, length, {}) {
                        output.seek(length)
                        output.write(0xEC)
                        output.write(0x80 or voidLength)
                        output.write(payload, 0, voidLength)
                    }
            }
        }
    };

    @Throws(IOException::class) abstract fun tag(file: File, token: String): Boolean

    companion object {
        fun detect(file: File): Container? {
            val header = ByteArray(12)
            val length = RandomAccessFile(file, "r").use { it.read(header) }
            val bytes = header.copyOf(maxOf(0, length))
            return when {
                bytes.size >= 2 && bytes[0] == 0xFF.toByte() && bytes[1] == 0xD8.toByte() -> JPEG
                bytes.size >= 6 && isGif(bytes) -> GIF
                bytes.size < 8 -> null
                bytes.copyOfRange(4, 8).contentEquals("ftyp".toByteArray(Charsets.US_ASCII)) ->
                    ISO_BMFF
                bytes.copyOf(8).contentEquals(PNG_SIGNATURE) -> PNG
                bytes.size >= 12 && isWebp(bytes) -> WEBP
                bytes.copyOf(4).contentEquals(EBML_MAGIC) -> EBML
                else -> null
            }
        }
    }
}

private data class JpegSegment(val marker: Int, val length: Int)

private fun jpegHeaderIsWellFormed(input: RandomAccessFile): Boolean {
    var position = JPEG_SOI_BYTES
    while (true) {
        input.seek(position)
        val segment = readJpegSegment(input) ?: return false
        if (segment.marker !in 0xE0..0xEF) {
            return true
        }
        position = input.filePointer + segment.length - 2
    }
}

private fun readJpegSegment(input: RandomAccessFile): JpegSegment? {
    if (input.read() != 0xFF) {
        return null
    }
    var marker = input.read()
    while (marker == 0xFF) {
        marker = input.read()
    }
    val standalone = marker < 0xC0 || marker == 0xD8 || marker == 0xD9 || marker in 0xD0..0xD7
    if (standalone || input.length() - input.filePointer < 2) {
        return null
    }
    val length = input.readUnsignedShort()
    return JpegSegment(marker, length).takeIf {
        length >= 2 && length - 2 <= input.length() - input.filePointer
    }
}

private fun shiftTail(input: RandomAccessFile, from: Long, by: Int) {
    // Moves everything from [from] on [by] bytes later, copying from the end backwards.
    val buffer = ByteArray(COPY_BUFFER)
    var position = input.length()
    input.setLength(position + by)
    while (position > from) {
        val size = minOf(buffer.size.toLong(), position - from).toInt()
        position -= size
        input.seek(position)
        input.readFully(buffer, 0, size)
        input.seek(position + by)
        input.write(buffer, 0, size)
    }
}

private fun boxesAreWellFormed(input: RandomAccessFile): Boolean {
    val length = input.length()
    var position = 0L
    while (position < length) {
        position += boxSize(input, position, length) ?: return false
    }
    return true
}

private fun boxSize(input: RandomAccessFile, position: Long, length: Long): Long? {
    // The box's whole size, or null when it is truncated, open-ended (size 0) or runs past the end.
    if (length - position < 8) {
        return null
    }
    input.seek(position)
    val compact = input.readInt().toLong() and 0xFFFFFFFFL
    input.skipBytes(4)
    val large = compact == 1L
    if (compact == 0L || large && length - position < 16) {
        return null
    }
    val size = if (large) input.readLong() else compact
    val header = if (large) 16 else 8
    return size.takeIf { it >= header && it <= length - position }
}

private fun riffChunksAreWellFormed(input: RandomAccessFile, length: Long): Boolean {
    var position = 12L
    while (position < length) {
        position += riffChunkSpan(input, position, length) ?: return false
    }
    return true
}

private fun riffChunkSpan(input: RandomAccessFile, position: Long, length: Long): Long? {
    // The chunk's header plus padded body, or null when it is truncated or runs past the end.
    if (length - position < 8L) {
        return null
    }
    val chunk = ByteArray(8)
    input.seek(position)
    input.readFully(chunk)
    val size = littleEndianInt(chunk, 4)
    val padded = size + (size and 1L)
    return if (padded > length - (position + 8L)) null else 8L + padded
}

private fun appendOrRestore(file: File, length: Long, write: (OutputStream) -> Unit) {
    try {
        FileOutputStream(file, true).use(write)
    } catch (e: IOException) {
        RandomAccessFile(file, "rw").use { it.setLength(length) }
        throw e
    }
}

private fun rewriteOrRestore(
    output: RandomAccessFile,
    length: Long,
    restore: () -> Unit,
    write: () -> Unit,
): Boolean {
    // A failed write truncates back to the old length and puts back what [write] overwrote.
    return try {
        write()
        true
    } catch (e: IOException) {
        output.setLength(length)
        restore()
        throw e
    }
}

private fun readHeader(input: RandomAccessFile, size: Int): ByteArray =
    ByteArray(size).also {
        input.seek(0)
        input.readFully(it)
    }

private fun endsWith(input: RandomAccessFile, tail: ByteArray): Boolean {
    val end = ByteArray(tail.size)
    input.seek(input.length() - tail.size)
    input.readFully(end)
    return end.contentEquals(tail)
}

private fun isGif(header: ByteArray): Boolean =
    String(header, 0, 6, Charsets.US_ASCII).let { it == "GIF87a" || it == "GIF89a" }

private fun isWebp(header: ByteArray): Boolean =
    String(header, 0, 4, Charsets.US_ASCII) == "RIFF" &&
        String(header, 8, 4, Charsets.US_ASCII) == "WEBP"

private fun bigEndianInt(value: Long): ByteArray =
    byteArrayOf(
        (value ushr 24).toByte(),
        (value ushr 16).toByte(),
        (value ushr 8).toByte(),
        value.toByte(),
    )

private fun littleEndianInt(value: Long): ByteArray = bigEndianInt(value).reversedArray()

private fun littleEndianInt(bytes: ByteArray, offset: Int): Long =
    (3 downTo 0).fold(0L) { acc, i -> acc.shl(8).or(bytes[offset + i].toLong().and(0xFFL)) }
