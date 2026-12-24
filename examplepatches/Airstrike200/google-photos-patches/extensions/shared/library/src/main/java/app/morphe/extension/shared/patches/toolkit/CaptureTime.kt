package app.morphe.extension.shared.patches.toolkit

/**
 * Photos stores an item's `capture_timestamp` as the wall-clock time the item shows, written as if
 * it were UTC; the real instant is `utc_timestamp`, and `timezone_offset` is the difference
 * (measured on a device in Cairo: capture = utc + 7,200,000 for every item). Using the stored
 * value as a UTC instant dates a copy two hours late there, so it is converted first.
 */
internal object CaptureTime {
    private const val MIN_OFFSET_MS = -12L * 3_600_000L
    private const val MAX_OFFSET_MS = 14L * 3_600_000L

    /** [utcMillis] is the real instant; [offsetMillis] is the zone it was taken in, if known. */
    data class Resolved(val utcMillis: Long, val offsetMillis: Int?)

    /**
     * The real instant of an item whose stored wall-clock time is [captureMillis]. The offset
     * column wins, then the gap to the stored UTC time; with neither, the stored value is taken as
     * UTC as before. Wall-clock time plus offset stays equal to [captureMillis], the time Photos
     * shows.
     */
    @JvmStatic
    fun resolve(captureMillis: Long, utcMillis: Long?, offsetMillis: Long?): Resolved {
        if (captureMillis <= 0L) return Resolved(captureMillis, null)
        val offset = offsetMillis?.takeIf { it in MIN_OFFSET_MS..MAX_OFFSET_MS }
        if (offset != null) return Resolved(captureMillis - offset, offset.toInt())
        val utc = utcMillis?.takeIf { it > 0L }
        val gap = utc?.let { captureMillis - it }
        if (utc != null && gap != null && gap in MIN_OFFSET_MS..MAX_OFFSET_MS) {
            return Resolved(utc, gap.toInt())
        }
        return Resolved(captureMillis, null)
    }
}
