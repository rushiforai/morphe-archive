package app.morphe.extension.shared.patches.toolkit

import java.io.DataInputStream
import java.io.EOFException
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.zip.CRC32

/**
 * Inserts a metadata marker that decoders skip, so an exported copy's bytes and dedup key differ
 * from the original. Pixels are never re-encoded.
 */
internal object ExportStamp {
    enum class Format {
        JPEG,
        PNG,
        GIF,
        WEBP,
        ISO_BMFF,
        UNSTAMPABLE,
    }

    /** What a Safe Offload stamp says, followed by the dedup key of the original. */
    const val SOURCE_PREFIX = "morphe-safe-offload source="

    private const val HEAD_BYTES = 12
    private const val PNG_IHDR_END = 33
    private const val PNG_IHDR_TYPE_OFFSET = 12
    private const val JPEG_COM_MAX = 65_533
    private const val JPEG_SOI_BYTES = 2
    private const val GIF_SUBBLOCK_MAX = 255
    private const val GIF_TRAILER = 0x3B
    private const val BUFFER_BYTES = 262_144
    private const val WEBP_HEADER_BYTES = 8
    private const val ISO_BOX_HEADER_BYTES = 8
    private const val FTYP_OFFSET = 4
    private const val WEBP_FORM_OFFSET = 8
    private const val BYTE_MASK = 0xFF
    private const val BITS_PER_BYTE = 8
    private const val JPEG_SOI_SECOND = 0xD8
    private const val PNG_SIGNATURE_FIRST = 0x89
    private const val JPEG_COM_MARKER = 0xFE
    private const val GIF_EXTENSION_INTRODUCER = 0x21
    private const val GIF_COMMENT_LABEL = 0xFE

    private val latin1 = Charsets.ISO_8859_1

    @JvmStatic
    fun detect(head: ByteArray): Format =
        when {
            matches(head, 0, BYTE_MASK, JPEG_SOI_SECOND) -> Format.JPEG
            matches(head, 0, PNG_SIGNATURE_FIRST, 'P'.code, 'N'.code, 'G'.code) -> Format.PNG
            matches(head, 0, 'G'.code, 'I'.code, 'F'.code, '8'.code) -> Format.GIF
            matches(head, 0, 'R'.code, 'I'.code, 'F'.code, 'F'.code) &&
                matches(head, WEBP_FORM_OFFSET, 'W'.code, 'E'.code, 'B'.code, 'P'.code) ->
                Format.WEBP
            matches(head, FTYP_OFFSET, 'f'.code, 't'.code, 'y'.code, 'p'.code) -> Format.ISO_BMFF
            else -> Format.UNSTAMPABLE
        }

    /**
     * Replaces the file with a stamped copy. Returns false, leaving the file untouched, when no
     * stamp applies. The file keeps its modified time: Photos dates a file with no embedded date by
     * it, and the replacement would otherwise be dated with the moment of stamping.
     */
    @JvmStatic
    @Throws(IOException::class)
    fun stampFile(file: File, text: String): Boolean {
        val format = detect(readHead(file))
        if (format == Format.UNSTAMPABLE) {
            return false
        }
        return MtimeGuard.preserving(file) { replaceWithStamped(file, format, text) }
    }

    @Throws(IOException::class)
    private fun replaceWithStamped(file: File, format: Format, text: String): Boolean {
        val tmp = File(file.path + ".stamp")
        try {
            file.inputStream().use { input ->
                tmp.outputStream().use { output ->
                    writeStamped(format, file.length(), input, output, text)
                }
            }
            if (!tmp.renameTo(file)) {
                throw IOException("Could not replace export with stamped copy")
            }
        } finally {
            tmp.delete()
        }
        return true
    }

    @JvmStatic
    @Throws(IOException::class)
    fun writeStamped(
        format: Format,
        fileLength: Long,
        input: InputStream,
        out: OutputStream,
        text: String,
    ) =
        when (format) {
            Format.JPEG -> stampJpeg(input, out, text)
            Format.PNG -> stampPng(input, out, text)
            Format.GIF -> stampGif(fileLength, input, out, text)
            Format.WEBP -> stampWebp(fileLength, input, out, text)
            Format.ISO_BMFF -> stampIso(input, out, text)
            Format.UNSTAMPABLE -> throw IOException("No stamp for format $format")
        }

    private fun stampJpeg(input: InputStream, out: OutputStream, text: String) {
        copy(input, out, JPEG_SOI_BYTES.toLong())
        out.write(jpegComment(text))
        input.copyTo(out, BUFFER_BYTES)
    }

    private fun stampPng(input: InputStream, out: OutputStream, text: String) {
        val ihdr = readExact(input, PNG_IHDR_END)
        if (!matches(ihdr, PNG_IHDR_TYPE_OFFSET, 'I'.code, 'H'.code, 'D'.code, 'R'.code)) {
            throw IOException("PNG without IHDR")
        }
        out.write(ihdr)
        out.write(pngText(text))
        input.copyTo(out, BUFFER_BYTES)
    }

    private fun stampGif(fileLength: Long, input: InputStream, out: OutputStream, text: String) {
        copy(input, out, fileLength - 1)
        if (input.read() != GIF_TRAILER) {
            throw IOException("GIF without trailer")
        }
        out.write(gifComment(text))
        out.write(GIF_TRAILER)
    }

    private fun stampWebp(fileLength: Long, input: InputStream, out: OutputStream, text: String) {
        val chunk = webpChunk(text)
        readExact(input, WEBP_HEADER_BYTES)
        out.write("RIFF".toByteArray(latin1))
        out.write(littleEndian32(fileLength - WEBP_HEADER_BYTES + chunk.size))
        input.copyTo(out, BUFFER_BYTES)
        out.write(chunk)
    }

    private fun stampIso(input: InputStream, out: OutputStream, text: String) {
        input.copyTo(out, BUFFER_BYTES)
        out.write(isoFreeBox(text))
    }

    @JvmStatic
    fun jpegComment(text: String): ByteArray {
        val payload = truncate(text, JPEG_COM_MAX)
        val segmentLength = payload.size + 2
        return byteArrayOf(
            BYTE_MASK.toByte(),
            JPEG_COM_MARKER.toByte(),
            (segmentLength shr BITS_PER_BYTE).toByte(),
            segmentLength.toByte(),
        ) + payload
    }

    @JvmStatic
    fun pngText(text: String): ByteArray {
        val type = "tEXt".toByteArray(latin1)
        val data = "morphe".toByteArray(latin1) + byteArrayOf(0) + text.toByteArray(latin1)
        val crc = CRC32()
        crc.update(type)
        crc.update(data)
        return bigEndian32(data.size.toLong()) + type + data + bigEndian32(crc.value)
    }

    @JvmStatic
    fun gifComment(text: String): ByteArray {
        val payload = truncate(text, GIF_SUBBLOCK_MAX)
        return byteArrayOf(
            GIF_EXTENSION_INTRODUCER.toByte(),
            GIF_COMMENT_LABEL.toByte(),
            payload.size.toByte(),
        ) + payload + byteArrayOf(0)
    }

    @JvmStatic
    fun webpChunk(text: String): ByteArray {
        val payload = text.toByteArray(latin1)
        val pad = if (payload.size % 2 == 1) byteArrayOf(0) else byteArrayOf()
        return "MRPH".toByteArray(latin1) + littleEndian32(payload.size.toLong()) + payload + pad
    }

    @JvmStatic
    fun isoFreeBox(text: String): ByteArray {
        val payload = text.toByteArray(latin1)
        return bigEndian32((payload.size + ISO_BOX_HEADER_BYTES).toLong()) +
            "free".toByteArray(latin1) +
            payload
    }

    private fun truncate(text: String, max: Int): ByteArray =
        text.toByteArray(latin1).let { if (it.size <= max) it else it.copyOf(max) }

    private fun bigEndian32(value: Long): ByteArray =
        ByteBuffer.allocate(Int.SIZE_BYTES).putInt(value.toInt()).array()

    private fun littleEndian32(value: Long): ByteArray =
        ByteBuffer.allocate(Int.SIZE_BYTES)
            .order(ByteOrder.LITTLE_ENDIAN)
            .putInt(value.toInt())
            .array()

    private fun matches(bytes: ByteArray, offset: Int, vararg expected: Int): Boolean =
        bytes.size >= offset + expected.size &&
            expected.indices.all { bytes[offset + it].toInt() and BYTE_MASK == expected[it] }

    private fun readHead(file: File): ByteArray =
        file.inputStream().use { input ->
            val head = ByteArray(HEAD_BYTES)
            var read = 0
            while (read < head.size) {
                val n = input.read(head, read, head.size - read)
                if (n < 0) {
                    break
                }
                read += n
            }
            head.copyOf(read)
        }

    private fun readExact(input: InputStream, count: Int): ByteArray {
        val bytes = ByteArray(count)
        try {
            DataInputStream(input).readFully(bytes)
        } catch (e: EOFException) {
            throw IOException("Truncated file", e)
        }
        return bytes
    }

    private fun copy(input: InputStream, out: OutputStream, count: Long) {
        val buffer = ByteArray(BUFFER_BYTES)
        var left = count
        while (left > 0) {
            val n = input.read(buffer, 0, minOf(buffer.size.toLong(), left).toInt())
            if (n < 0) {
                throw IOException("Truncated file")
            }
            out.write(buffer, 0, n)
            left -= n
        }
    }
}
