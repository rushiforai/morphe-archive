package app.morphe.extension.shared.patches.toolkit.dedup

import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem
import app.morphe.extension.shared.patches.toolkit.similarity.SimilarityThreshold

private val BEST_FIRST: Comparator<MediaItem> =
    compareByDescending<MediaItem> { it.isFavorite }
        .thenByDescending { it.width.toLong() * it.height }
        .thenByDescending { if (it.sizeBytes > 0L) it.sizeBytes else it.quotaBytes }

// Taken time is `capture_timestamp`, the time Photos shows and sorts by; the upload time would rank
// a re-upload of an old photo as new. Items without one come last.
private val UNDATED_LAST: Comparator<MediaItem> = compareBy { it.captureTimestamp <= 0L }
private val OLDEST_FIRST = UNDATED_LAST.thenBy { it.captureTimestamp }
private val NEWEST_FIRST = UNDATED_LAST.thenByDescending { it.captureTimestamp }

private val TIE_BREAK: Comparator<MediaItem> =
    compareBy<MediaItem, String?>(nullsLast()) { it.mediaKey }.thenBy { it.dedupKey }

/** Which copy of a group stays. */
internal enum class KeepRule(val label: String, val explanation: String) {
    BEST("Keep best", "favourites first, then the highest resolution, then the largest file"),
    OLDEST("Oldest copy", "the one taken earliest"),
    NEWEST("Newest copy", "the one taken latest");

    /** What the rule keeps, as the Keep row and the trash confirmation say it. */
    val description: String
        get() = "$label: $explanation"

    /** First is kept; full ties go by media key, then dedup key. */
    val order: Comparator<MediaItem>
        get() =
            when (this) {
                BEST -> BEST_FIRST
                OLDEST -> OLDEST_FIRST
                NEWEST -> NEWEST_FIRST
            }.then(TIE_BREAK)

    companion object {
        /** The rule saved as [name]; [BEST] when none is saved or the name is unknown. */
        @JvmStatic
        fun saved(name: String?): KeepRule = values().firstOrNull { it.name == name } ?: BEST
    }
}

/** How many photos from the chosen source a duplicate scan compares. */
internal sealed class CompareLimit {
    /** Compare the [count] largest photos (bounded to [MIN_CUSTOM]..[MAX_CUSTOM]). */
    data class Top(val count: Int) : CompareLimit() {
        init {
            require(count in MIN_CUSTOM..MAX_CUSTOM) {
                "CompareLimit.Top out of bounds: $count"
            }
        }
    }

    /** Compare every photo in the chosen source (capped at [HARD_CAP] to bound work). */
    data object All : CompareLimit()

    val label: String
        get() =
            when (this) {
                is Top -> "$count largest photos"
                All -> "All photos"
            }

    /** Caps [items] to the slice this limit compares. */
    fun <T> slice(items: List<T>): List<T> =
        when (this) {
            is Top -> items.take(count)
            All -> items.take(HARD_CAP)
        }

    fun serialize(): String =
        when (this) {
            is Top -> count.toString()
            All -> ALL_KEY
        }

    companion object {
        const val DEFAULT_COUNT = 100
        const val MIN_CUSTOM = 2
        const val MAX_CUSTOM = 50_000
        const val HARD_CAP = 50_000
        private const val ALL_KEY = "ALL"

        @JvmField val DEFAULT: CompareLimit = Top(DEFAULT_COUNT)

        @JvmField
        val PRESETS: List<CompareLimit> = listOf(Top(100), Top(500), Top(1_000), Top(5_000), All)

        /** Parses a persisted or user-typed limit; returns [DEFAULT] when null, blank or invalid. */
        @JvmStatic
        fun parse(raw: String?): CompareLimit {
            val trimmed = raw?.trim().orEmpty()
            if (trimmed.equals(ALL_KEY, ignoreCase = true)) {
                return All
            }
            val n = trimmed.toIntOrNull() ?: return DEFAULT
            return Top(n.coerceIn(MIN_CUSTOM, MAX_CUSTOM))
        }
    }
}

/** Common similarity presets for the dropdown; any other value shows as Custom. */
internal enum class SimilarityPreset(val label: String, val threshold: SimilarityThreshold) {
    EXACT("Exact (1.00)", SimilarityThreshold.parse("1.0")),
    VERY_HIGH("Very high (0.95)", SimilarityThreshold.parse("0.95")),
    HIGH("High (0.90)", SimilarityThreshold.parse("0.90")),
    MEDIUM("Medium (0.85)", SimilarityThreshold.parse("0.85"));

    companion object {
        @JvmStatic
        fun describe(threshold: SimilarityThreshold): String =
            values().firstOrNull { it.threshold == threshold }?.label ?: "Custom ($threshold)"
    }
}

/** What the Find duplicates page compares with, how many photos it compares, and what it keeps. */
internal data class DedupSettings
@JvmOverloads
constructor(
    val threshold: SimilarityThreshold,
    val keep: KeepRule,
    val limit: CompareLimit = CompareLimit.DEFAULT,
)
