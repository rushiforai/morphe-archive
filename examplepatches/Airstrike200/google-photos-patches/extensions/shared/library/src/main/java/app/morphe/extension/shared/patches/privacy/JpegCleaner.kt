package app.morphe.extension.shared.patches.privacy

import java.io.EOFException
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

/**
 * Copies a JPEG without its metadata. The compressed picture is copied byte for byte. Kept are the
 * parts a decoder needs, the colour profile and which way up the photo is; EXIF, XMP, IPTC,
 * comments and maker data are not. Neither is anything after the picture: the clip of a motion
 * photo carries its own location.
 */
internal object JpegCleaner {
    private const val PREFIX = 0xFF
    private const val START = 0xD8
    private const val END = 0xD9
    private const val SCAN = 0xDA
    private const val APP0 = 0xE0
    private const val APP1 = 0xE1
    private const val APP2 = 0xE2
    private const val APP14 = 0xEE
    private const val JFIF_HEAD = 14
    private const val JFIF_THUMBNAIL = 12
    private const val LENGTH_BYTES = 2
    private const val BUFFER = 64 * 1024

    // Frame, Huffman, quantisation, arithmetic, restart, line count and hierarchy segments.
    private val PICTURE = (0xC0..0xCF) + (0xDA..0xDF)

    // Markers that stand alone, without a length: TEM and the restart markers.
    private val BARE = setOf(0x01) + (0xD0..0xD7)
    private val JFIF = "JFIF\u0000".toByteArray(Charsets.ISO_8859_1)
    private val PROFILE = "ICC_PROFILE\u0000".toByteArray(Charsets.ISO_8859_1)
    private val ADOBE = "Adobe".toByteArray(Charsets.ISO_8859_1)

    /** Throws when [input] is not a JPEG with a picture in it. */
    @Throws(IOException::class)
    fun clean(input: InputStream, output: OutputStream) {
        val source = Source(input)
        if (source.read() != PREFIX || source.read() != START) throw IOException("Not a JPEG")
        output.write(PREFIX)
        output.write(START)
        var marker = source.nextMarker()
        var oriented = false
        var pictured = false
        while (marker != END) {
            if (marker == Source.EOF) {
                // A picture cut short still shows its top part, as the original does.
                if (!pictured) throw EOFException("JPEG ends before its picture")
                break
            }
            if (marker !in BARE) {
                val segment = source.segment()
                val exif = marker == APP1 && MinimalExif.startsHere(segment)
                if (exif && !oriented) {
                    oriented = writeOrientation(segment, output)
                }
                kept(marker, segment)?.let { write(marker, it, output) }
            }
            if (marker == SCAN) {
                pictured = true
                marker = source.copyScan(output)
            } else {
                marker = source.nextMarker()
            }
        }
        output.write(PREFIX)
        output.write(END)
    }

    private fun writeOrientation(segment: ByteArray, output: OutputStream): Boolean {
        val orientation = MinimalExif.orientation(segment, start = 6)
        if (orientation == MinimalExif.UPRIGHT) return false
        write(APP1, MinimalExif.block(orientation), output)
        return true
    }

    /** What to keep of [segment]; null for nothing. */
    private fun kept(marker: Int, segment: ByteArray): ByteArray? =
        when {
            marker in PICTURE -> segment
            marker == APP0 && segment.startsWith(JFIF) && segment.size >= JFIF_HEAD ->
                segment.copyOf(JFIF_HEAD).also {
                    // Its thumbnail, which an edit can leave showing the photo as it was.
                    it[JFIF_THUMBNAIL] = 0
                    it[JFIF_THUMBNAIL + 1] = 0
                }
            marker == APP2 && segment.startsWith(PROFILE) -> segment
            marker == APP14 && segment.startsWith(ADOBE) -> segment
            else -> null
        }

    private fun write(marker: Int, segment: ByteArray, output: OutputStream) {
        val length = segment.size + LENGTH_BYTES
        output.write(PREFIX)
        output.write(marker)
        output.write(length ushr Byte.SIZE_BITS)
        output.write(length and 0xFF)
        output.write(segment)
    }

    private fun ByteArray.startsWith(prefix: ByteArray): Boolean =
        size >= prefix.size && prefix.indices.all { this[it] == prefix[it] }

    /** A buffered reader: the picture is megabytes, too much for a locked call per byte. */
    private class Source(private val input: InputStream) {
        private val buffer = ByteArray(BUFFER)
        private var next = 0
        private var end = 0

        fun read(): Int = if (next < end || fill()) buffer[next++].toInt() and 0xFF else EOF

        /** The marker the next segment starts with, or [EOF]; stray bytes before it are skipped. */
        fun nextMarker(): Int {
            var byte = read()
            while (byte != EOF) {
                if (byte == PREFIX) {
                    byte = afterPrefix()
                    if (byte != 0) return byte
                }
                byte = read()
            }
            return EOF
        }

        fun segment(): ByteArray {
            val high = read()
            val low = read()
            if (high == EOF || low == EOF) throw EOFException("JPEG ends inside a segment")
            val size = (high shl Byte.SIZE_BITS or low) - LENGTH_BYTES
            if (size < 0) throw IOException("JPEG segment with no length")
            val bytes = ByteArray(size)
            var filled = 0
            while (filled < size) {
                if (next == end && !fill()) throw EOFException("JPEG ends inside a segment")
                val count = minOf(size - filled, end - next)
                buffer.copyInto(bytes, filled, next, next + count)
                next += count
                filled += count
            }
            return bytes
        }

        /** Copies the compressed data after a scan header; returns the marker that ends it. */
        fun copyScan(output: OutputStream): Int {
            while (next < end || fill()) {
                val from = next
                while (next < end && buffer[next] != PREFIX.toByte()) next++
                output.write(buffer, from, next - from)
                if (next < end) {
                    next++
                    val byte = afterPrefix()
                    // A 0 marks a plain FF byte of the data; restart markers belong to it too.
                    if (byte != 0 && byte !in BARE) return byte
                    output.write(PREFIX)
                    output.write(byte)
                }
            }
            return EOF
        }

        /** The byte after an FF, past any further FFs, which are padding. */
        private fun afterPrefix(): Int {
            var byte = read()
            while (byte == PREFIX) byte = read()
            return byte
        }

        private fun fill(): Boolean {
            next = 0
            end = maxOf(0, input.read(buffer))
            return end > 0
        }

        companion object {
            const val EOF = -1
        }
    }
}
