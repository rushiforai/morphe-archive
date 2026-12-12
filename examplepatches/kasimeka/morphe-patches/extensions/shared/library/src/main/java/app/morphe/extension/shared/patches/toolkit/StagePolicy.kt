package app.morphe.extension.shared.patches.toolkit

/** Whether there is room on the device to stage the rest of a download and then save it. */
internal object StagePolicy {
    private const val MB = 1024L * 1024L
    private const val STAGE_BUFFER_BYTES = 150L * MB
    private const val EXPORT_BUFFER_BYTES = 100L * MB

    /**
     * [stageFreeBytes] is the space where the partial file is kept; [exportFreeBytes] is the space
     * of the pictures folder the finished file is saved to, or null when that folder is not there
     * to measure.
     */
    @JvmStatic
    fun hasRoom(
        stageFreeBytes: Long,
        exportFreeBytes: Long?,
        expectedBytes: Long,
        downloadedBytes: Long,
    ): Boolean {
        val remaining = maxOf(0L, expectedBytes - downloadedBytes)
        if (stageFreeBytes < remaining + STAGE_BUFFER_BYTES) {
            return false
        }
        return exportFreeBytes == null ||
            exportFreeBytes >= maxOf(remaining, expectedBytes) + EXPORT_BUFFER_BYTES
    }
}
