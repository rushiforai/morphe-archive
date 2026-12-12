package app.morphe.extension.shared.patches.toolkit

/**
 * The decisions `processEntry` makes about where an item comes from and whether its copy is good
 * enough.
 */
internal object ItemPipelinePolicy {
    private const val FILE_SCHEME = "file://"
    private const val MIN_COPY_PERCENT = 90L
    private const val PERCENT = 100L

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
