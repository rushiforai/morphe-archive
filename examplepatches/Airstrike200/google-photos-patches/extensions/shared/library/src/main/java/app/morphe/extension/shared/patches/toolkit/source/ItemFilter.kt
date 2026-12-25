package app.morphe.extension.shared.patches.toolkit.source

import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem
import app.morphe.extension.shared.requests.ExportSafety
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

/** Whether items must have a property, must not have it, or either. */
internal enum class Need {
    EITHER,
    WITH,
    WITHOUT;

    fun allows(has: Boolean): Boolean = this == EITHER || (this == WITH) == has
}

internal enum class ItemKind {
    ANY,
    PHOTO,
    VIDEO,
    MOTION_PHOTO;

    fun allows(item: MediaItem): Boolean {
        if (this == ANY) return true
        // A motion photo has a duration too, which would make it a video.
        val video =
            !item.isMicroVideo &&
                ExportSafety.isVideo(item.filename, item.mimeType, item.duration)
        return when (this) {
            ANY -> true
            PHOTO -> !video
            VIDEO -> video
            MOTION_PHOTO -> item.isMicroVideo
        }
    }
}

/** The order items are listed and worked through, which decides who falls outside a limit. */
internal enum class ItemOrder {
    LARGEST,
    NEWEST,
    OLDEST,
}

/** An inclusive range; a missing end is open. A value Photos does not know (0) is in no range. */
internal data class Span(val min: Long? = null, val max: Long? = null) {
    val isOpen: Boolean
        get() = min == null && max == null

    fun allows(value: Long): Boolean =
        isOpen || (value > 0L && (min == null || value >= min) && (max == null || value <= max))

    companion object {
        val OPEN = Span()
    }
}

internal enum class DateKind {
    TAKEN,
    UPLOADED,
}

/** Whole days, both ends included; [outside] turns the range around. */
internal data class DateRange(
    val kind: DateKind = DateKind.TAKEN,
    val from: LocalDate? = null,
    val to: LocalDate? = null,
    val outside: Boolean = false,
) {
    val isOpen: Boolean
        get() = from == null && to == null

    fun withFrom(day: LocalDate?): DateRange = copy(from = day).inOrder()

    fun withTo(day: LocalDate?): DateRange = copy(to = day).inOrder()

    /** The range's first and last millisecond, with days starting at midnight in [zone]. */
    fun millis(zone: ZoneId): Span =
        Span(
            from?.atStartOfDay(zone)?.toInstant()?.toEpochMilli(),
            to?.plusDays(1)?.atStartOfDay(zone)?.toInstant()?.toEpochMilli()?.minus(1L),
        )

    /** Photos stores the time an item was taken as wall-clock time written as if it were UTC. */
    fun allowsTaken(captureTimestamp: Long): Boolean =
        kind != DateKind.TAKEN ||
            isOpen ||
            (captureTimestamp > 0L &&
                millis(ZoneOffset.UTC).allows(captureTimestamp) != outside)

    private fun inOrder(): DateRange =
        if (from != null && to != null && from > to) copy(from = to, to = from) else this
}

/**
 * A rule on a name or a description: some words, any of which counts, or a regular expression.
 * Upper and lower case are the same.
 */
internal data class TextRule(
    val text: String = "",
    val without: Boolean = false,
    val regex: Boolean = false,
) {
    val isEmpty: Boolean
        get() = text.isBlank()

    private val words by lazy { text.split(',').map(String::trim).filter(String::isNotEmpty) }
    private val pattern by lazy { Regex(text.trim(), RegexOption.IGNORE_CASE) }

    fun allows(value: String): Boolean = isEmpty || finds(value) != without

    private fun finds(value: String): Boolean =
        if (regex) {
            pattern.containsMatchIn(value)
        } else {
            words.any { value.contains(it, ignoreCase = true) }
        }

    companion object {
        val NONE = TextRule()
    }
}

/** A rectangle on the map, in degrees. */
internal data class MapArea(
    val south: Double,
    val north: Double,
    val west: Double,
    val east: Double,
) {
    fun contains(latitude: Double, longitude: Double): Boolean {
        // An area whose west side is east of its east side crosses the date line.
        val inWidth =
            if (west <= east) longitude in west..east else longitude >= west || longitude <= east
        return latitude in south..north && inWidth
    }
}

/**
 * What narrows a source down before an action runs on it. An item is in only when every part allows
 * it. The upload date, albums, favourites and the archive are not known from an item alone;
 * [FilterSql] asks Photos' database for those.
 */
internal data class ItemFilter(
    val search: String = "",
    val kind: ItemKind = ItemKind.ANY,
    val favourite: Need = Need.EITHER,
    val archived: Need = Need.EITHER,
    val bytes: Span = Span.OPEN,
    val lengthMs: Span = Span.OPEN,
    val width: Span = Span.OPEN,
    val height: Span = Span.OPEN,
    val dates: DateRange = DateRange(),
    val fileName: TextRule = TextRule.NONE,
    val description: TextRule = TextRule.NONE,
    val location: Need = Need.EITHER,
    val area: MapArea? = null,
    val albumsLeftOut: List<PhotosAlbum> = emptyList(),
    val sharedLeftOut: Boolean = false,
    val order: ItemOrder = ItemOrder.LARGEST,
    val maxItems: Int? = null,
    val maxTotalBytes: Long? = null,
) {
    /** Whether it changes anything at all, the order included. */
    val isSet: Boolean
        get() = this != NONE

    fun withoutLimits(): ItemFilter = copy(maxItems = null, maxTotalBytes = null)

    /** Whether everything [item] itself says is allowed. */
    fun allows(item: MediaItem): Boolean =
        kind.allows(item) &&
            bytes.allows(sizeOf(item)) &&
            lengthMs.allows(item.duration) &&
            width.allows(item.width.toLong()) &&
            height.allows(item.height.toLong()) &&
            dates.allowsTaken(item.captureTimestamp) &&
            allowsText(item) &&
            allowsPlace(item)

    /** [items] in order, cut to the limits. An item too big for what is left is passed over. */
    fun arrange(items: List<MediaItem>): List<MediaItem> {
        val sorted =
            when (order) {
                ItemOrder.LARGEST -> items.sortedByDescending { it.sizeBytes }
                ItemOrder.NEWEST -> items.sortedByDescending { it.captureTimestamp }
                ItemOrder.OLDEST ->
                    items.sortedWith(
                        compareBy<MediaItem> { it.captureTimestamp <= 0L }
                            .thenBy { it.captureTimestamp }
                    )
            }
        if (maxItems == null && maxTotalBytes == null) return sorted
        val picked = ArrayList<MediaItem>()
        var left = maxTotalBytes ?: Long.MAX_VALUE
        for (item in sorted) {
            if (maxItems != null && picked.size >= maxItems) break
            val size = sizeOf(item)
            if (size <= left) {
                picked.add(item)
                left -= size
            }
        }
        return picked
    }

    private fun allowsText(item: MediaItem): Boolean {
        val wanted = search.trim()
        val found =
            wanted.isEmpty() ||
                item.filename.contains(wanted, ignoreCase = true) ||
                item.caption.contains(wanted, ignoreCase = true)
        return found && fileName.allows(item.filename) && description.allows(item.caption)
    }

    private fun allowsPlace(item: MediaItem): Boolean {
        val known = item.latitude != 0.0 || item.longitude != 0.0
        return location.allows(known) &&
            (area == null || (known && area.contains(item.latitude, item.longitude)))
    }

    private fun sizeOf(item: MediaItem): Long =
        if (item.sizeBytes > 0L) item.sizeBytes else maxOf(0L, item.quotaBytes)

    companion object {
        val NONE = ItemFilter()
        private const val MB = 1024L * 1024L
        private const val BIG_VIDEO_MB = 500L
        private const val OLD_SCREENSHOT_DAYS = 90L

        fun bigVideos(): ItemFilter =
            ItemFilter(kind = ItemKind.VIDEO, bytes = Span(min = BIG_VIDEO_MB * MB))

        fun oldScreenshots(today: LocalDate): ItemFilter =
            ItemFilter(
                kind = ItemKind.PHOTO,
                fileName = TextRule("screenshot"),
                dates = DateRange(to = today.minusDays(OLD_SCREENSHOT_DAYS)),
            )

        /** WhatsApp names a file like IMG-20261219-WA0000.jpg; the digits keep out "sea-water". */
        fun whatsApp(): ItemFilter =
            ItemFilter(fileName = TextRule("-WA\\d{4}|whatsapp", regex = true))
    }
}
