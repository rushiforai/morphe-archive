package app.morphe.extension.shared.patches.creations

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.SimpleTimeZone
import java.util.TimeZone
import kotlin.math.abs

/** Capture time of a creation's source media; [offsetMs] is absent when Photos has no offset. */
internal data class CreationTime(val utcMs: Long, val offsetMs: Long?)

/** What an exported creation is, named the way Photos names its own exports. */
internal enum class CreationKind(val suffix: String, val extension: String) {
    COLLAGE("-COLLAGE", ".jpg"),
    ANIMATION("-ANIMATION", ".mp4"),
}

/** Where and how one exported creation is written. */
internal data class ExportTarget(
    val mimeType: String,
    val kind: CreationKind,
    val fileName: String,
    val time: CreationTime,
)

/** File names, timestamps and URL rewrites for exported creations. */
internal object CreationNaming {
    private const val FILE_STAMP = "yyyyMMdd_HHmmss"
    private const val EXIF_STAMP = "yyyy:MM:dd HH:mm:ss"
    private const val DEFAULT_MIME = "image/jpeg"
    private const val MP4_MIME = "video/mp4"
    private const val MS_PER_MINUTE = 60_000L
    private const val MINUTES_PER_HOUR = 60
    private const val EARLIEST_PLAUSIBLE_MS = 946_684_800_000L // 2000-01-01
    private const val ONE_YEAR_MS = 86_400_000L * 365
    private const val SCHEME_SEPARATOR = "://"
    private const val ORIGINAL_QUALITY = "=d"
    private const val MIN_URI_KEY_LENGTH = 10
    private val UNSAFE_FILE_CHARS = Regex("[^a-zA-Z0-9._-]")
    private val SIZE_PARAM = Regex("""=s\d+""")
    private val WIDTH_HEIGHT_PARAM = Regex("""=w\d+-h\d+""")

    fun isPlausible(timestampMs: Long, nowMs: Long): Boolean =
        timestampMs > EARLIEST_PLAUSIBLE_MS && timestampMs < nowMs + ONE_YEAR_MS

    fun fileName(time: CreationTime, kind: CreationKind): String =
        "IMG_${format(FILE_STAMP, time)}${kind.suffix}${kind.extension}"

    fun exportTarget(resolvedMime: String?, time: CreationTime): ExportTarget {
        val mime = resolvedMime ?: DEFAULT_MIME
        val kind = if (mime.startsWith("video/")) CreationKind.ANIMATION else CreationKind.COLLAGE
        val normalized =
            if (kind == CreationKind.ANIMATION && mime == "video/mpeg") MP4_MIME else mime
        return ExportTarget(normalized, kind, fileName(time, kind), time)
    }

    /**
     * "IMG_x-COLLAGE" of "IMG_x-COLLAGE.jpg"; MediaStore names duplicates "IMG_x-COLLAGE (1).jpg".
     */
    fun baseName(fileName: String): String = fileName.substringBeforeLast('.')

    fun exifDateTime(time: CreationTime): String = format(EXIF_STAMP, time)

    fun exifOffset(offsetMs: Long): String {
        val totalMinutes = (offsetMs / MS_PER_MINUTE).toInt()
        // The sign rides on the hours, so offsets under one hour west print as "+00:mm".
        return "%+03d:%02d"
            .format(
                Locale.US,
                totalMinutes / MINUTES_PER_HOUR,
                abs(totalMinutes % MINUTES_PER_HOUR),
            )
    }

    fun sanitizeFileName(input: String): String =
        input.ifEmpty { "item" }.replace(UNSAFE_FILE_CHARS, "_")

    /** The media key in the last path segment of a Fife URL, e.g. "AF1Qip" of ".../AF1Qip=d". */
    fun keyFromUriPath(path: String): String? {
        val segment = path.substringAfterLast('/', missingDelimiterValue = "")
        val eq = segment.indexOf('=')
        val key = if (eq > 0) segment.substring(0, eq) else segment
        return key.takeIf { it.length > MIN_URI_KEY_LENGTH }
    }

    /** Rewrites a Fife (googleusercontent) URL to request the original-quality bytes. */
    fun originalQualityUrl(url: String): String {
        if (!url.contains("googleusercontent.com") && !url.contains("lh3.google")) {
            return url
        }
        val eq = url.lastIndexOf('=')
        val slashAfterHost =
            url.indexOf('/', url.indexOf(SCHEME_SEPARATOR) + SCHEME_SEPARATOR.length)
        return when {
            eq <= 0 || eq <= slashAfterHost -> url + ORIGINAL_QUALITY
            url.substring(eq).none { it == '&' || it == '?' } ->
                url.substring(0, eq) + ORIGINAL_QUALITY
            else ->
                url.replace(SIZE_PARAM, ORIGINAL_QUALITY)
                    .replace(WIDTH_HEIGHT_PARAM, ORIGINAL_QUALITY)
        }
    }

    private fun format(pattern: String, time: CreationTime): String {
        val formatter = SimpleDateFormat(pattern, Locale.US)
        formatter.timeZone =
            time.offsetMs?.let { SimpleTimeZone(it.toInt(), "photo_tz") } ?: TimeZone.getDefault()
        return formatter.format(Date(time.utcMs))
    }
}
