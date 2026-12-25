package app.morphe.extension.shared.patches.toolkit

import java.io.File
import java.io.RandomAccessFile
import java.security.MessageDigest
import java.util.Base64

/**
 * Recognises a file that versions up to 1.4.5 stamped in place in the user's own folder. Its bytes
 * no longer match its cloud original, so its own dedup key finds nothing; without the stamp they
 * match again.
 */
internal object InPlaceStamp {
    // A dedup key: a SHA-1 in base64 without padding.
    private const val KEY_CHARS = 27
    private const val HEAD_BYTES = 12
    private const val JPEG_STAMP_AT = 2L
    private const val PNG_STAMP_AT = 33L
    private const val WEBP_SIZE_AT = 4L
    private const val WEBP_SIZE_END = 8L
    private const val WEBP_HEADER_BYTES = 8L
    private const val BUFFER_BYTES = 256 * 1024
    private const val BYTE_MASK = 0xFF
    private const val BITS_PER_BYTE = 8

    /**
     * The dedup key [file] had before it was stamped; null when it carries no stamp, or when what
     * is left without the stamp is not the file the stamp names (it was edited since, or is an
     * exported copy, which carries a second tag). Trashing a cloud original relies on this, so the
     * stamp's word alone is never taken.
     */
    fun originalKeyOf(file: File): String? =
        RandomAccessFile(file, "r").use { input ->
            val format = ExportStamp.detect(readUpTo(input, 0L, HEAD_BYTES))
            val size = stampOf(format, "A".repeat(KEY_CHARS))?.size ?: return null
            val length = input.length()
            val at =
                when (format) {
                    ExportStamp.Format.JPEG -> JPEG_STAMP_AT
                    ExportStamp.Format.PNG -> PNG_STAMP_AT
                    ExportStamp.Format.GIF -> length - 1 - size
                    else -> length - size
                }
            if (at < 0L || at + size > length) return null
            val found = readUpTo(input, at, size)
            val named =
                String(found, Charsets.ISO_8859_1)
                    .substringAfter(ExportStamp.SOURCE_PREFIX, "")
                    .take(KEY_CHARS)
            val isStamp =
                named.length == KEY_CHARS && stampOf(format, named)?.contentEquals(found) == true
            named.takeIf { isStamp && keyWithout(input, format, at, size) == named }
        }

    private fun stampOf(format: ExportStamp.Format, key: String): ByteArray? {
        val text = ExportStamp.SOURCE_PREFIX + key
        return when (format) {
            ExportStamp.Format.JPEG -> ExportStamp.jpegComment(text)
            ExportStamp.Format.PNG -> ExportStamp.pngText(text)
            ExportStamp.Format.GIF -> ExportStamp.gifComment(text)
            ExportStamp.Format.WEBP -> ExportStamp.webpChunk(text)
            ExportStamp.Format.ISO_BMFF -> ExportStamp.isoFreeBox(text)
            ExportStamp.Format.UNSTAMPABLE -> null
        }
    }

    private fun keyWithout(
        input: RandomAccessFile,
        format: ExportStamp.Format,
        at: Long,
        size: Int,
    ): String {
        val digest = MessageDigest.getInstance("SHA-1")
        val length = input.length()
        if (format == ExportStamp.Format.WEBP) {
            // Stamping also raised the size in the RIFF header.
            val riffSize = length - size - WEBP_HEADER_BYTES
            hash(input, digest, 0L, WEBP_SIZE_AT)
            repeat(Int.SIZE_BYTES) {
                digest.update((riffSize shr (it * BITS_PER_BYTE) and BYTE_MASK.toLong()).toByte())
            }
            hash(input, digest, WEBP_SIZE_END, at)
        } else {
            hash(input, digest, 0L, at)
            hash(input, digest, at + size, length)
        }
        return Base64.getUrlEncoder().withoutPadding().encodeToString(digest.digest())
    }

    private fun hash(input: RandomAccessFile, digest: MessageDigest, from: Long, until: Long) {
        val buffer = ByteArray(BUFFER_BYTES)
        var left = until - from
        input.seek(from)
        while (left > 0L) {
            val read = input.read(buffer, 0, minOf(buffer.size.toLong(), left).toInt())
            if (read < 0) return
            digest.update(buffer, 0, read)
            left -= read
        }
    }

    private fun readUpTo(input: RandomAccessFile, at: Long, count: Int): ByteArray {
        val bytes = ByteArray(minOf(count.toLong(), input.length() - at).toInt())
        input.seek(at)
        input.readFully(bytes)
        return bytes
    }
}
