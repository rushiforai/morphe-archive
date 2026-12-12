package app.morphe.extension.shared.patches.toolkit

private const val GB = 1024L * 1024L * 1024L

/** Space to keep free on the phone when a batch is fitted to it: whole gigabytes, at least 2. */
internal class Reserve private constructor(val gigabytes: Int) {
    val bytes: Long
        get() = gigabytes * GB

    /** How much a batch may total out of [freeBytes] while this much stays free. */
    fun budgetOf(freeBytes: Long): Long = maxOf(0L, freeBytes - bytes)

    companion object {
        const val MIN_GB = 2
        private const val DEFAULT_GB = 5

        @JvmField val DEFAULT = Reserve(DEFAULT_GB)

        /** The reserve typed in [text]; null when it is not a whole number of at least [MIN_GB]. */
        @JvmStatic
        fun parse(text: String): Reserve? =
            text.trim().toIntOrNull()?.takeIf { it >= MIN_GB }?.let(::Reserve)
    }
}

/** Whether a download fits the phone's free space, with room for staging files to spare. */
internal sealed interface StoragePlan {
    data object Fits : StoragePlan

    data class TooBig(val neededBytes: Long, val freeBytes: Long) : StoragePlan

    companion object {
        private const val MB = 1024L * 1024L
        private const val MARGIN_BYTES = 500L * MB
        private const val OVERHEAD_PERCENT = 105L
        private const val PERCENT = 100L

        @JvmStatic
        fun forDownload(totalBytes: Long, freeBytes: Long): StoragePlan {
            val needed = totalBytes * OVERHEAD_PERCENT / PERCENT + MARGIN_BYTES
            return if (totalBytes <= 0L || freeBytes >= needed) Fits else TooBig(needed, freeBytes)
        }
    }
}
