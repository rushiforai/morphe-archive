package app.morphe.extension.shared.patches.toolkit

/**
 * When an item's date must be written into its bytes, and which embedded dates count as real.
 *
 * Photos shows an item's `capture_timestamp`, but that date does not always live inside the
 * original's bytes: files whose date was fixed by touching the modified time, or by a filename,
 * download with no embedded date at all. A re-upload then falls back to the copy's modified time,
 * which is the moment it was downloaded. So the date has to be written into the copy.
 */
internal object DateStampPolicy {
    // 1990-01-01T00:00:00Z; embedded dates before this are epoch or "unset" sentinels.
    private const val MIN_PLAUSIBLE_MILLIS = 631_152_000_000L
    private const val MILLIS_PER_SECOND = 1_000L
    private const val MIN_PLAUSIBLE_YEAR = 1990
    private val MONTHS = 1..12
    private val DAYS = 1..31
    private val HOURS = 0..23
    private val MINUTES = 0..59
    private val SECONDS = 0..60 // 60 is a leap second

    // Positions of the six date fields in an EXIF date.
    private const val YEAR = 0
    private const val MONTH = 1
    private const val DAY = 2
    private const val HOUR = 3
    private const val MINUTE = 4
    private const val SECOND = 5
    // Seconds between 1904-01-01 (ISO-BMFF / QuickTime epoch) and 1970-01-01 (Unix epoch).
    internal const val EPOCH_1904_TO_1970_SECONDS = 2_082_844_800L

    private val EXIF_DATE = Regex("""^(\d{4}):(\d{2}):(\d{2})[ T](\d{2}):(\d{2}):(\d{2})""")

    /**
     * Whether the staged copy's bytes get [date] written into them.
     *
     * Dates that came from a local modified time or the upload time always are, as before. Photos'
     * own capture date is too, whenever the copy's bytes are being rewritten anyway (a dedup tag
     * or a Safe Offload stamp) or are a thumbnail with no metadata at all. A plain copy of a
     * quota-free original stays byte-identical to it, so it can never turn into a duplicate if the
     * export folder is later backed up; its date is carried by the file time instead.
     */
    @JvmStatic
    fun shouldEmbed(
        date: MediaDate,
        staged: StagedCopy,
        quotaBytes: Long,
        safeOffload: Boolean,
    ): Boolean =
        when {
            date.millisOrZero() <= 0L -> false
            date !is MediaDate.Taken -> true
            else ->
                staged == StagedCopy.THUMBNAIL ||
                    ItemPipelinePolicy.needsDedupTag(quotaBytes) ||
                    safeOffload
        }

    /**
     * True when [raw] is an EXIF `yyyy:MM:dd HH:mm:ss` date a reader can use. Blank values,
     * `0000:00:00 00:00:00` and dates before 1990 are what editors leave behind when they strip a
     * date, and Photos ignores them, so they count as missing.
     */
    @JvmStatic
    fun isUsableExifDate(raw: String?): Boolean {
        val match = EXIF_DATE.find(raw?.trim().orEmpty()) ?: return false
        val parts = match.groupValues.drop(1).map(String::toInt)
        return parts[YEAR] >= MIN_PLAUSIBLE_YEAR &&
            parts[MONTH] in MONTHS &&
            parts[DAY] in DAYS &&
            parts[HOUR] in HOURS &&
            parts[MINUTE] in MINUTES &&
            parts[SECOND] in SECONDS
    }

    /**
     * True when [seconds] since 1904 is a creation time a reader can use. Zero, and the value that
     * maps to 1970-01-01, are what muxers write when they have no date.
     */
    @JvmStatic
    fun isUsableQuickTimeSeconds(seconds: Long): Boolean =
        seconds - EPOCH_1904_TO_1970_SECONDS >= MIN_PLAUSIBLE_MILLIS / MILLIS_PER_SECOND
}
