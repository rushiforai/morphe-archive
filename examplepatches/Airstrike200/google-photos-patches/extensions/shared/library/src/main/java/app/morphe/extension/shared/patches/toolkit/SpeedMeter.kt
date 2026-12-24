package app.morphe.extension.shared.patches.toolkit

/**
 * Download speed in MB/s, averaged over the last few seconds of samples of a running byte total.
 */
internal class SpeedMeter(private val windowMs: Long = WINDOW_MS) {
    private data class Sample(val atMs: Long, val totalBytes: Long)

    private val samples = ArrayDeque<Sample>()

    /**
     * Records the byte total at [nowMs] and returns the speed across the window; 0 until two
     * samples exist.
     */
    @Synchronized
    fun add(nowMs: Long, totalBytes: Long): Double {
        samples.addLast(Sample(nowMs, totalBytes))
        while (nowMs - samples.first().atMs > windowMs) {
            samples.removeFirst()
        }
        val oldest = samples.first()
        val newest = samples.last()
        val elapsedMs = newest.atMs - oldest.atMs
        if (elapsedMs <= 0L) {
            return 0.0
        }
        return (newest.totalBytes - oldest.totalBytes) /
            BYTES_PER_MB /
            (elapsedMs / MILLIS_PER_SECOND)
    }

    @Synchronized
    fun reset() {
        samples.clear()
    }

    private companion object {
        const val WINDOW_MS = 8000L
        const val BYTES_PER_MB = 1024.0 * 1024.0
        const val MILLIS_PER_SECOND = 1000.0
    }
}
