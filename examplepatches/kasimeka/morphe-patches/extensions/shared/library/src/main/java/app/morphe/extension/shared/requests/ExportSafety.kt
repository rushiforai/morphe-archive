package app.morphe.extension.shared.requests

import java.util.Locale

/** Safe export file names and MIME types. */
object ExportSafety {
    private const val MAX_NAME_LENGTH = 150
    private const val MAX_KEPT_EXTENSION_LENGTH = 12
    private const val FALLBACK_NAME = "photo.jpg"
    private const val FALLBACK_MIME = "image/jpeg"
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
