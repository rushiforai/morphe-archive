package app.morphe.extension.shared.requests

import java.util.Locale

/** Safe export file names and MIME types. */
object ExportSafety {
    private const val MAX_NAME_LENGTH = 150
    private const val MAX_KEPT_EXTENSION_LENGTH = 12
    private const val FALLBACK_NAME = "photo.jpg"
    private const val FALLBACK_MIME = "image/jpeg"
    private const val RIFF_HEAD = 12
    private const val BOX_HEAD = 12
    private val JPEG_MAGIC = byteArrayOf(-1, -40, -1)
    private val PNG_MAGIC = byteArrayOf(-119, 80, 78, 71, 13, 10, 26, 10)
    private val GIF_MAGIC = "GIF8".toByteArray(Charsets.US_ASCII)
    private val IMAGE_EXTENSIONS =
        mapOf(
            "image/jpeg" to listOf("jpg", "jpeg"),
            "image/png" to listOf("png"),
            "image/gif" to listOf("gif"),
            "image/webp" to listOf("webp"),
            "image/heic" to listOf("heic", "heif"),
            "image/heif" to listOf("heif", "heic"),
            "image/avif" to listOf("avif"),
        )
    private val HEIF_MIMES = setOf("image/heic", "image/heif")
    private val HEIF_EXTENSIONS = setOf("heic", "heif")
    private val UNSAFE_NAME_CHARS = Regex("""[\p{Cntrl}/\\]""")
    private val LEADING_DOTS = Regex("""^\.+""")

    private val KNOWN_MIME_TYPES =
        mapOf(
            "mp4" to "video/mp4",
            "m4v" to "video/mp4",
            "mov" to "video/quicktime",
            "webm" to "video/webm",
            "mkv" to "video/x-matroska",
            "3gp" to "video/3gpp",
            "3gpp" to "video/3gpp",
            "avi" to "video/x-msvideo",
            "ts" to "video/mp2t",
            "wmv" to "video/x-ms-wmv",
            "flv" to "video/x-flv",
            "jpg" to FALLBACK_MIME,
            "jpeg" to FALLBACK_MIME,
            "png" to "image/png",
            "gif" to "image/gif",
            "webp" to "image/webp",
            "heic" to "image/heic",
            "heif" to "image/heif",
            "dng" to "image/x-adobe-dng",
            "bmp" to "image/bmp",
            "avif" to "image/avif",
            "tif" to "image/tiff",
            "tiff" to "image/tiff",
        )

    private enum class MediaKind {
        VIDEO,
        IMAGE,
        OTHER,
    }

    @JvmStatic
    fun filename(value: String?): String {
        val name =
            value
                .orEmpty()
                .replace(UNSAFE_NAME_CHARS, "_")
                .trim { it <= ' ' }
                .replace(LEADING_DOTS, "_")
                .ifEmpty { FALLBACK_NAME }
        return if (name.length > MAX_NAME_LENGTH) truncateKeepingExtension(name) else name
    }

    /** Prefers the extension's media kind; the caller's MIME wins only when it agrees. */
    @JvmStatic
    fun resolveMimeType(filename: String?, fallbackMime: String?): String {
        val extension = extensionOf(filename)
        val extensionMime =
            KNOWN_MIME_TYPES[extension]
                ?: extension.takeIf { it.isNotEmpty() }?.let(::platformMimeType)
        val fallback = fallbackMime?.trim()?.lowercase(Locale.US)?.ifEmpty { null }
        val extensionKind = kindOf(extensionMime)
        return when {
            extensionMime != null && extensionKind != MediaKind.OTHER ->
                fallback?.takeIf { kindOf(it) == extensionKind } ?: extensionMime
            fallback != null && kindOf(fallback) != MediaKind.OTHER -> fallback
            else -> extensionMime ?: FALLBACK_MIME
        }
    }

    /**
     * The image format the first bytes of a file show, or null when they show none of the formats
     * below (videos and RAW files included). The library records the mime type of the cloud copy,
     * which is a JPEG for a HEIC that was backed up in storage saver quality, while the local
     * original staged for export is still HEIC; only the bytes say which one a file really is.
     */
    @JvmStatic
    fun sniffImageMime(head: ByteArray): String? =
        when {
            head.startsWith(JPEG_MAGIC) -> "image/jpeg"
            head.startsWith(PNG_MAGIC) -> "image/png"
            head.startsWith(GIF_MAGIC) -> "image/gif"
            head.size >= RIFF_HEAD && head.ascii(0, 4) == "RIFF" && head.ascii(8, 4) == "WEBP" ->
                "image/webp"
            head.size >= BOX_HEAD && head.ascii(4, 4) == "ftyp" -> brandMime(head.ascii(8, 4))
            else -> null
        }

    /**
     * [filename] with the extension [mime] needs, or as it was when its extension already fits
     * (jpg or jpeg for a JPEG, heic or heif for HEIC). A name MediaStore sees with an extension
     * that disagrees with the mime type gets the mime type's extension appended: `.heic.jpg`.
     */
    @JvmStatic
    fun nameForMime(filename: String, mime: String): String {
        val allowed = IMAGE_EXTENSIONS[mime] ?: return filename
        if (extensionOf(filename) in allowed) return filename
        val dot = filename.lastIndexOf('.')
        val base = if (dot > 0) filename.substring(0, dot) else filename
        return base + "." + allowed.first()
    }

    /**
     * [mime] as [filename]'s extension puts it, for the two names HEIC goes by: MediaStore takes a
     * `.heic` file typed image/heif for a mismatch and saves it as `.heic.heif`.
     */
    @JvmStatic
    fun mimeForName(filename: String, mime: String): String {
        val extension = extensionOf(filename)
        return if (mime in HEIF_MIMES && extension in HEIF_EXTENSIONS) "image/$extension" else mime
    }

    private fun brandMime(brand: String): String? =
        when (brand) {
            "heic",
            "heix",
            "hevc",
            "hevx",
            "heim",
            "heis" -> "image/heic"
            "mif1",
            "msf1" -> "image/heif"
            "avif",
            "avis" -> "image/avif"
            else -> null
        }

    private fun ByteArray.startsWith(prefix: ByteArray): Boolean =
        size >= prefix.size && prefix.indices.all { this[it] == prefix[it] }

    private fun ByteArray.ascii(offset: Int, length: Int): String =
        String(this, offset, length, Charsets.ISO_8859_1)

    @JvmStatic
    fun isVideo(filename: String?, mimeType: String?, durationMs: Long): Boolean =
        durationMs > 0 ||
            mimeType?.lowercase(Locale.US)?.contains("video") == true ||
            kindOf(KNOWN_MIME_TYPES[extensionOf(filename)]) == MediaKind.VIDEO

    private fun truncateKeepingExtension(name: String): String {
        val dot = name.lastIndexOf('.')
        val keepsExtension = dot >= 0 && name.length - dot < MAX_KEPT_EXTENSION_LENGTH
        val extension = if (keepsExtension) name.substring(dot) else ""
        return name.substring(0, MAX_NAME_LENGTH - extension.length) + extension
    }

    private fun extensionOf(filename: String?): String =
        filename.orEmpty().substringAfterLast('.', "").trim().lowercase(Locale.US)

    private fun kindOf(mime: String?): MediaKind =
        when {
            mime == null -> MediaKind.OTHER
            mime.startsWith("video/") -> MediaKind.VIDEO
            mime.startsWith("image/") -> MediaKind.IMAGE
            else -> MediaKind.OTHER
        }

    // Looked up by name so this file stays free of Android imports and runs in JVM tests.
    private fun platformMimeType(extension: String): String? =
        runCatching {
                val mapClass = Class.forName("android.webkit.MimeTypeMap")
                val singleton = mapClass.getMethod("getSingleton").invoke(null)
                mapClass
                    .getMethod("getMimeTypeFromExtension", String::class.java)
                    .invoke(singleton, extension) as? String
            }
            .getOrNull()
}
