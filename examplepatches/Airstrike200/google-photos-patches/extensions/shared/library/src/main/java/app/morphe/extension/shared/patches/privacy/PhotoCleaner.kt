package app.morphe.extension.shared.patches.privacy

import app.morphe.extension.shared.requests.ExportSafety
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.RandomAccessFile

/** Makes a copy of a shared photo that says nothing about where, when or with what it was taken. */
internal object PhotoCleaner {
    enum class Format {
        JPEG,
        HEIF,

        /** A format that is shared as it is: a video, PNG, GIF, WebP or RAW file. */
        OTHER,
    }

    private const val HEAD = 64
    private const val BRANDS_AT = 8
    private const val BRAND = 4
    private val CLEANED_MIMES = setOf("image/jpeg", "image/jpg", "image/heic", "image/heif", "image/avif")
    private val HEIF_BRANDS =
        setOf("heic", "heix", "heim", "heis", "hevc", "hevx", "mif1", "mif2", "msf1", "avif", "avis")

    /**
     * What the first bytes of a file say it is. Throws for a file [mime] calls a photo this cleans
     * but whose bytes say nothing known: sharing it as it is could give its location away.
     */
    @Throws(IOException::class)
    fun formatOf(head: ByteArray, mime: String?): Format {
        val sniffed = ExportSafety.sniffImageMime(head)
        return when {
            sniffed == "image/jpeg" -> Format.JPEG
            isHeif(head) -> Format.HEIF
            sniffed != null || mime !in CLEANED_MIMES -> Format.OTHER
            else -> throw IOException("Called $mime, but its contents are something else")
        }
    }

    /** The first bytes of [input], enough for [formatOf]. */
    fun headOf(input: InputStream): ByteArray {
        val head = ByteArray(HEAD)
        var filled = 0
        while (filled < HEAD) {
            val count = input.read(head, filled, HEAD - filled)
            if (count < 0) break
            filled += count
        }
        return head.copyOf(filled)
    }

    /** Writes the clean copy of [input] to [target]; on failure [target] is not clean. */
    @Throws(IOException::class)
    fun clean(input: InputStream, format: Format, target: File) {
        when (format) {
            Format.JPEG ->
                target.outputStream().buffered().use { JpegCleaner.clean(input, it) }
            Format.HEIF -> {
                target.outputStream().use { input.copyTo(it) }
                RandomAccessFile(target, "rw").use(HeifCleaner::clean)
            }
            Format.OTHER -> throw IOException("Not a photo this cleans")
        }
    }

    // An MP4 starts the same way, so the brands decide; one HEIF brand among them is enough.
    private fun isHeif(head: ByteArray): Boolean {
        if (head.size < BRANDS_AT + BRAND || ascii(head, BRAND) != "ftyp") return false
        val size = head.take(BRAND).fold(0L) { sum, b -> sum shl 8 or (b.toLong() and 0xFF) }
        val end = minOf(size, head.size.toLong()).toInt()
        // The four bytes after the first brand are its version.
        return (BRANDS_AT..end - BRAND step BRAND)
            .filter { it != BRANDS_AT + BRAND }
            .any { ascii(head, it) in HEIF_BRANDS }
    }

    private fun ascii(bytes: ByteArray, at: Int): String =
        String(bytes, at, BRAND, Charsets.ISO_8859_1)
}
