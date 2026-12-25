package app.morphe.extension.shared.patches.toolkit.source

import app.morphe.extension.shared.patches.toolkit.ExportText
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** What someone typed into a filter's field. */
internal sealed interface Typed<out T> {
    data object Blank : Typed<Nothing>

    data object Unreadable : Typed<Nothing>

    data class Value<T>(val value: T) : Typed<T>
}

/** Reads what is typed into the filters, in Western or Arabic digits. */
internal object FilterInput {
    const val MB = 1024L * 1024L
    const val GB = 1024L * MB
    private const val MS = 1000L
    private const val PER_STEP = 60L
    private const val MAX_STEPS = 3
    private const val MAX_WHOLE = 1_000_000_000L

    /** A size above 0 in units of [unit] bytes, such as "1.5". */
    fun size(text: String, unit: Long): Typed<Long> =
        read(text) { plain ->
            plain.toDoubleOrNull()?.takeIf { it > 0.0 && it < MAX_WHOLE }?.let {
                (it * unit).toLong()
            }
        }

    /** A whole number above 0. */
    fun whole(text: String): Typed<Long> =
        read(text) { plain -> plain.toLongOrNull()?.takeIf { it in 1L..MAX_WHOLE } }

    /** A length in milliseconds from seconds ("90"), "1:30" or "1:02:03". */
    fun length(text: String): Typed<Long> =
        read(text) { plain ->
            val steps = plain.split(':').map { it.toLongOrNull() }
            val valid =
                steps.size <= MAX_STEPS && steps.all { it != null && it in 0L..MAX_WHOLE }
            steps
                .takeIf { valid }
                ?.fold(0L) { total, step -> total * PER_STEP + (step ?: 0L) }
                ?.takeIf { it > 0L }
                ?.let { it * MS }
        }

    /** Degrees from -[limit] to [limit]. */
    fun degrees(text: String, limit: Double): Typed<Double> =
        read(text) { plain -> plain.toDoubleOrNull()?.takeIf { it in -limit..limit } }

    fun isRegex(text: String): Boolean = runCatching { Regex(text) }.isSuccess

    private fun <T : Any> read(text: String, parse: (String) -> T?): Typed<T> {
        val plain = plain(text)
        if (plain.isEmpty()) return Typed.Blank
        return parse(plain)?.let { Typed.Value(it) } ?: Typed.Unreadable
    }

    private fun plain(text: String): String =
        text
            .trim()
            .map { c ->
                when {
                    c.isDigit() -> '0' + c.digitToInt()
                    c == '٫' -> '.'
                    else -> c
                }
            }
            .joinToString("")
}

/** Names a filter's parts: on its rows, on the page it narrows and in the confirmation. */
internal object FilterText {
    private const val MS = 1000L
    private const val MINUTE = 60L
    private const val HOUR = 3600L
    private const val MAX_ALBUMS = 3
    private val DAY = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.US)

    /** Everything that is set, in one line; empty when nothing is. */
    fun describe(filter: ItemFilter): String =
        listOfNotNull(
                filter.search.trim().ifEmpty { null }?.let { "has “$it”" },
                kind(filter.kind).takeIf { filter.kind != ItemKind.ANY }?.lowercase(Locale.US),
                need(filter.favourite, "favourites only", "no favourites"),
                need(filter.archived, "archived only", "not archived"),
                span(filter.bytes, ::bytes),
                span(filter.lengthMs, ::length)?.let { "$it long" },
                span(filter.width, Long::toString)?.let { "$it px wide" },
                span(filter.height, Long::toString)?.let { "$it px high" },
                dates(filter.dates),
                rule(filter.fileName)?.let { "name $it" },
                rule(filter.description)?.let { "description $it" },
                need(filter.location, "with a location", "without a location"),
                filter.area?.let { "in a map area" },
                albums(filter.albumsLeftOut),
                "not in a shared album".takeIf { filter.sharedLeftOut },
                order(filter.order).takeIf { filter.order != ItemOrder.LARGEST }?.lowercase(),
                filter.maxItems?.let { "at most $it items" },
                filter.maxTotalBytes?.let { "at most ${bytes(it)} in total" },
            )
            .joinToString(", ")
            .replaceFirstChar(Char::uppercase)

    fun kind(kind: ItemKind): String =
        when (kind) {
            ItemKind.ANY -> "Photos and videos"
            ItemKind.PHOTO -> "Photos"
            ItemKind.VIDEO -> "Videos"
            ItemKind.MOTION_PHOTO -> "Motion photos"
        }

    fun order(order: ItemOrder): String =
        when (order) {
            ItemOrder.LARGEST -> "Largest first"
            ItemOrder.NEWEST -> "Newest first"
            ItemOrder.OLDEST -> "Oldest first"
        }

    fun day(day: LocalDate): String = DAY.format(day)

    /** A range in words, or null when it is open. */
    fun span(span: Span, name: (Long) -> String): String? =
        when {
            span.min != null && span.max != null -> "${name(span.min)} to ${name(span.max)}"
            span.min != null -> "at least ${name(span.min)}"
            span.max != null -> "at most ${name(span.max)}"
            else -> null
        }

    /** Like "1.5 GB", without the ".0" of a whole number. */
    fun bytes(bytes: Long): String = ExportText.formatBytes(bytes).replace(".0 ", " ")

    /** Like "0:45" or "1:02:03". */
    fun length(ms: Long): String {
        val seconds = ms / MS
        val hours = seconds / HOUR
        val minutes = seconds % HOUR / MINUTE
        return if (hours > 0L) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds % MINUTE)
        } else {
            String.format(Locale.US, "%d:%02d", minutes, seconds % MINUTE)
        }
    }

    fun rule(rule: TextRule): String? {
        val text = rule.text.trim()
        return when {
            rule.isEmpty -> null
            rule.regex -> if (rule.without) "doesn't match $text" else "matches $text"
            rule.without -> "doesn't have “$text”"
            else -> "has “$text”"
        }
    }

    fun albums(albums: List<PhotosAlbum>): String? =
        when {
            albums.isEmpty() -> null
            albums.size <= MAX_ALBUMS -> "not in ${albums.joinToString(" or ") { it.title }}"
            else -> "not in ${albums.size} albums"
        }

    fun dates(dates: DateRange): String? {
        val days =
            when {
                dates.from != null && dates.to != null ->
                    "from ${day(dates.from)} to ${day(dates.to)}"
                dates.from != null -> "from ${day(dates.from)}"
                dates.to != null -> "up to ${day(dates.to)}"
                else -> return null
            }
        val verb = if (dates.kind == DateKind.TAKEN) "taken" else "uploaded"
        return if (dates.outside) "not $verb $days" else "$verb $days"
    }

    private fun need(need: Need, with: String, without: String): String? =
        when (need) {
            Need.EITHER -> null
            Need.WITH -> with
            Need.WITHOUT -> without
        }
}
