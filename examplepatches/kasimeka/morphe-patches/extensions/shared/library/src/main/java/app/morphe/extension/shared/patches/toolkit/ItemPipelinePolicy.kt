package app.morphe.extension.shared.patches.toolkit

/** Resolved timestamp source for an exported item. */
internal sealed interface MediaDate {
    data class Taken(val millis: Long) : MediaDate

    data class FromModified(val millis: Long) : MediaDate

    data class FromUpload(val millis: Long) : MediaDate

    data object Unknown : MediaDate

    fun millisOrZero(): Long =
        when (this) {
            is Taken -> millis
            is FromModified -> millis
            is FromUpload -> millis
            Unknown -> 0L
        }
}

/**
 * The decisions `processEntry` makes about where an item comes from and whether its copy is good
 * enough.
 */
internal object ItemPipelinePolicy {
    private const val FILE_SCHEME = "file://"
    private const val MIN_COPY_PERCENT = 90L
    private const val PERCENT = 100L
    // 1990-01-01T00:00:00Z; timestamps earlier than this are treated as epoch/corrupt sentinels.
    private const val MIN_PLAUSIBLE_MILLIS = 631_152_000_000L
    private const val MAX_FUTURE_SKEW_MILLIS = 86_400_000L

    /** Picks the best plausible timestamp: taken date, then local mtime, then cloud upload date. */
    @JvmStatic
    fun pickDate(
        captureMillis: Long,
        localMtimeMillis: Long,
        uploadMillis: Long,
        nowMillis: Long,
    ): MediaDate =
        when {
            captureMillis > 0L -> MediaDate.Taken(captureMillis)
            isPlausible(localMtimeMillis, nowMillis) -> MediaDate.FromModified(localMtimeMillis)
            isPlausible(uploadMillis, nowMillis) -> MediaDate.FromUpload(uploadMillis)
            else -> MediaDate.Unknown
        }

    private fun isPlausible(millis: Long, nowMillis: Long): Boolean =
        millis >= MIN_PLAUSIBLE_MILLIS && millis <= nowMillis + MAX_FUTURE_SKEW_MILLIS

    /** The on-device path a remote URL points at, or null when it is not a local file reference. */
    @JvmStatic
    fun localPath(remoteUrl: String?): String? =
        when {
            remoteUrl == null -> null
            remoteUrl.startsWith(FILE_SCHEME) -> remoteUrl.removePrefix(FILE_SCHEME)
            remoteUrl.startsWith("/") -> remoteUrl
            else -> null
        }

    /**
     * A thumbnail stands in only for a quota-free photo outside Safe Offload, never for a real
     * copy.
     */
    @JvmStatic
    fun mayUseThumbnail(isVideo: Boolean, quotaBytes: Long, safeOffload: Boolean): Boolean =
        !isVideo && quotaBytes <= 0L && !safeOffload

    /**
     * Only quota-charging items need a tag to break cloud dedup; the rest count as already
     * distinct.
     */
    @JvmStatic fun needsDedupTag(quotaBytes: Long): Boolean = quotaBytes > 0L

    /**
     * A copy within 10% of the original's size (or of unknown original size) is complete enough to
     * re-upload.
     */
    @JvmStatic
    fun copyIsComplete(committedBytes: Long, originalBytes: Long): Boolean =
        committedBytes > 0L &&
            (originalBytes <= 0L || committedBytes * PERCENT >= originalBytes * MIN_COPY_PERCENT)

    @JvmStatic
    fun missingSourceMessage(previousError: String?): String =
        previousError?.takeIf { it.isNotEmpty() } ?: "Source media not found or inaccessible"

    /** True when [pathOrUri] points inside our own export folder (never self-copy). */
    @JvmStatic
    fun isExportOutputPath(pathOrUri: String?): Boolean =
        pathOrUri != null && pathOrUri.contains("GooglePhotos_Export", ignoreCase = true)

    /**
     * Whether a local device copy is at least full quality compared to the remote item so we can
     * copy it directly and skip downloading (and undo Storage Saver compression when re-uploaded).
     */
    @JvmStatic
    @Suppress("LongParameterList")
    fun isFullQualityLocalCopy(
        exactDedupMatch: Boolean,
        isVideo: Boolean,
        localBytes: Long,
        remoteBytes: Long,
        localWidth: Int,
        localHeight: Int,
        remoteWidth: Int,
        remoteHeight: Int,
    ): Boolean {
        if (localBytes <= 0L) return false
        val hasRemoteDims = !isVideo && remoteWidth > 0 && remoteHeight > 0
        val dimsAtLeastRemote =
            if (!hasRemoteDims) {
                true
            } else if (localWidth <= 0 || localHeight <= 0) {
                false
            } else {
                // Compare sorted (short, long) sides so EXIF 90° rotation doesn't reject originals.
                val localShort = minOf(localWidth, localHeight)
                val localLong = maxOf(localWidth, localHeight)
                val remoteShort = minOf(remoteWidth, remoteHeight)
                val remoteLong = maxOf(remoteWidth, remoteHeight)
                localShort >= remoteShort && localLong >= remoteLong
            }

        return if (exactDedupMatch) {
            when {
                remoteBytes <= 0L || localBytes >= remoteBytes -> true
                hasRemoteDims -> dimsAtLeastRemote && copyIsComplete(localBytes, remoteBytes)
                else -> copyIsComplete(localBytes, remoteBytes)
            }
        } else {
            // Filename + timestamp match (e.g. Storage Saver cloud copy vs full-res local original):
            // require local file to be at least as large and at least as high resolution.
            (remoteBytes <= 0L || localBytes >= remoteBytes) && dimsAtLeastRemote
        }
    }
}
