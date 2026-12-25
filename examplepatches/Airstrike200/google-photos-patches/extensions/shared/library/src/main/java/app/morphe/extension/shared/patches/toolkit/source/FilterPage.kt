package app.morphe.extension.shared.patches.toolkit.source

import android.app.Activity
import android.text.InputType
import android.widget.Toast
import app.morphe.extension.shared.patches.toolkit.StorageScanner.AccountInfo
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme
import app.morphe.extension.shared.ui.DropdownField
import app.morphe.extension.shared.ui.ListPage
import app.morphe.extension.shared.ui.RadioChoice
import java.time.LocalDate
import java.util.concurrent.Executor

/**
 * The page a filter is put together on: one field for each part, showing what it is set to. Closing
 * the page, in whichever way, applies the filter.
 */
internal class FilterPage(
    private val activity: Activity,
    theme: Theme,
    private val io: Executor,
    private val account: AccountInfo,
    private val support: FilterSupport,
    private val initial: ItemFilter,
) {
    private val page = ListPage(activity, theme)
    private val rows = page.rows
    private val dialogs = FilterDialogs(activity, theme)
    private val refreshers = ArrayList<() -> Unit>()
    private var filter = initial
        set(value) {
            field = value
            refreshers.forEach { it() }
        }

    fun show(onChanged: (ItemFilter) -> Unit) {
        addQuickPicks()
        addKind()
        addSizes()
        addDates()
        addText()
        addPlace()
        addAlbums()
        addLimits()
        page.add(rows.filledButton("Apply filters") { page.dismiss() })
        page.add(rows.outlinedButton("Clear all filters") { filter = ItemFilter.NONE })
        page.show("Filters", "An item has to pass every filter you set") {
            if (filter != initial) onChanged(filter)
        }
    }

    private fun addQuickPicks() {
        page.add(rows.header("Quick picks (replace the filters below)"))
        page.add(
            rows.card {
                addView(
                    rows.row("Big videos", "500 MB or more") { filter = ItemFilter.bigVideos() }
                        .view
                )
                addView(
                    rows.row("Old screenshots", "Taken more than 90 days ago") {
                            filter = ItemFilter.oldScreenshots(LocalDate.now())
                        }
                        .view
                )
                addView(
                    rows.row("WhatsApp files", "Names like IMG-20261219-WA0000") {
                            filter = ItemFilter.whatsApp()
                        }
                        .view
                )
            }
        )
    }

    private fun addKind() {
        section(
            "What",
            field("Name or description has", { filter.search.ifBlank { ANY } }) {
                dialogs.ask(
                    "Search",
                    "Items whose file name or description has this text.",
                    listOf(FilterDialogs.Field("Text", filter.search)),
                    { filter = filter.copy(search = "") },
                ) { (text) ->
                    filter = filter.copy(search = text.trim())
                    null
                }
            },
            field("Type", { FilterText.kind(filter.kind) }) {
                pick("Type", ItemKind.values(), filter.kind, FilterText::kind) {
                    filter = filter.copy(kind = it)
                }
            },
            need(support.favourite, "Favourites", { filter.favourite }) {
                filter = filter.copy(favourite = it)
            },
            need(support.archived, "Archived items", { filter.archived }) {
                filter = filter.copy(archived = it)
            },
        )
    }

    private fun addSizes() {
        section(
            "Size",
            field("File size", { FilterText.span(filter.bytes, FilterText::bytes) ?: ANY }) {
                askSpan(
                    "File size",
                    "In megabytes. Leave one empty for no limit.",
                    filter.bytes,
                    { plain(it, FilterInput.MB) },
                    { FilterInput.size(it, FilterInput.MB) },
                    NUMBER,
                ) {
                    filter = filter.copy(bytes = it)
                }
            },
            field("Video length", { FilterText.span(filter.lengthMs, FilterText::length) ?: ANY }) {
                askSpan(
                    "Video length",
                    "Seconds, or minutes and seconds like 1:30. Photos have no length, so a " +
                        "length leaves them out.",
                    filter.lengthMs,
                    FilterText::length,
                    FilterInput::length,
                    InputType.TYPE_CLASS_TEXT,
                ) {
                    filter = filter.copy(lengthMs = it)
                }
            },
            field("Width in pixels", { FilterText.span(filter.width, Long::toString) ?: ANY }) {
                askPixels("Width in pixels", filter.width) { filter = filter.copy(width = it) }
            },
            field("Height in pixels", { FilterText.span(filter.height, Long::toString) ?: ANY }) {
                askPixels("Height in pixels", filter.height) { filter = filter.copy(height = it) }
            },
        )
    }

    private fun addDates() {
        val kinds =
            DateKind.values().filter { it == DateKind.TAKEN || support.uploadDate }.toTypedArray()
        section(
            "Date",
            field("Date to look at", { name(filter.dates.kind) }) {
                pick("Date to look at", kinds, filter.dates.kind, ::name) {
                    setDates(filter.dates.copy(kind = it))
                }
            },
            field("From", { filter.dates.from?.let(FilterText::day) ?: ANY_DAY }) {
                dialogs.askDay(filter.dates.from) { setDates(filter.dates.withFrom(it)) }
            },
            field("To", { filter.dates.to?.let(FilterText::day) ?: ANY_DAY }) {
                dialogs.askDay(filter.dates.to) { setDates(filter.dates.withTo(it)) }
            },
            field("Keep", { inOrOut(filter.dates.outside) }) {
                pick("Keep", arrayOf(false, true), filter.dates.outside, ::inOrOut) {
                    setDates(filter.dates.copy(outside = it))
                }
            },
        )
    }

    private fun addText() {
        section(
            "Text",
            field("File name", { shown(filter.fileName) }) {
                dialogs.askRule("File name", "file name", filter.fileName) {
                    filter = filter.copy(fileName = it)
                }
            },
            field("Description", { shown(filter.description) }) {
                    dialogs.askRule("Description", "description", filter.description) {
                        filter = filter.copy(description = it)
                    }
                }
                .takeIf { support.description },
        )
    }

    private fun addPlace() {
        if (!support.location) return
        section(
            "Place",
            field("Location", { place(filter.location) }) {
                pick("Location", Need.values(), filter.location, ::place) {
                    filter = filter.copy(location = it)
                }
            },
            field("Map area", { filter.area?.let(::shown) ?: ANY }, ::askArea),
        )
    }

    private fun addAlbums() {
        section(
            "Albums",
            field(
                "Leave out albums",
                { filter.albumsLeftOut.joinToString { it.title }.ifEmpty { "None" } },
                ::askAlbums,
            ),
            field("Items in shared albums", { sharing(filter.sharedLeftOut) }) {
                    pick(
                        "Items in shared albums",
                        arrayOf(false, true),
                        filter.sharedLeftOut,
                        ::sharing,
                    ) {
                        filter = filter.copy(sharedLeftOut = it)
                    }
                }
                .takeIf { support.sharedAlbums },
        )
    }

    private fun addLimits() {
        section(
            "Order and limit",
            field("Order", { FilterText.order(filter.order) }) {
                pick("Order", ItemOrder.values(), filter.order, FilterText::order) {
                    filter = filter.copy(order = it)
                }
            },
            field("Number of items", { filter.maxItems?.let { "At most $it" } ?: NO_LIMIT }) {
                askLimit(
                    "Number of items",
                    "Takes the first ones in the order above.",
                    "At most",
                    filter.maxItems?.toString().orEmpty(),
                    InputType.TYPE_CLASS_NUMBER,
                    FilterInput::whole,
                ) {
                    filter = filter.copy(maxItems = it?.toInt())
                }
            },
            field(
                "Total size",
                { filter.maxTotalBytes?.let { "At most ${FilterText.bytes(it)}" } ?: NO_LIMIT },
            ) {
                askLimit(
                    "Total size",
                    "Takes items in the order above until they add up to this many gigabytes.",
                    "At most (GB)",
                    filter.maxTotalBytes?.let { plain(it, FilterInput.GB) }.orEmpty(),
                    NUMBER,
                    { FilterInput.size(it, FilterInput.GB) },
                ) {
                    filter = filter.copy(maxTotalBytes = it)
                }
            },
        )
    }

    private fun section(title: String, vararg fields: DropdownField?) {
        page.add(rows.header(title))
        page.add(rows.card { fields.filterNotNull().forEach { addView(it.view) } })
    }

    private fun field(label: String, value: () -> String, onClick: () -> Unit): DropdownField {
        val field = rows.dropdown(label, value(), onClick = onClick)
        refreshers.add { rows.setDropdownValue(field, value()) }
        return field
    }

    private fun need(
        supported: Boolean,
        label: String,
        current: () -> Need,
        onPicked: (Need) -> Unit,
    ): DropdownField? =
        field(label, { name(current()) }) {
                pick(label, Need.values(), current(), ::name, onPicked)
            }
            .takeIf { supported }

    private fun <T> pick(
        title: String,
        choices: Array<T>,
        current: T,
        name: (T) -> String,
        onPicked: (T) -> Unit,
    ) {
        rows.showRadioDialog(title, choices.map { RadioChoice(name(it)) }, choices.indexOf(current)) {
            onPicked(choices[it])
        }
    }

    private fun askPixels(title: String, current: Span, onSpan: (Span) -> Unit) {
        askSpan(
            title,
            "Leave one empty for no limit.",
            current,
            Long::toString,
            FilterInput::whole,
            InputType.TYPE_CLASS_NUMBER,
            onSpan,
        )
    }

    @Suppress("LongParameterList") // the three kinds of range differ only in these
    private fun askSpan(
        title: String,
        note: String,
        current: Span,
        shown: (Long) -> String,
        read: (String) -> Typed<Long>,
        inputType: Int,
        onSpan: (Span) -> Unit,
    ) {
        dialogs.ask(
            title,
            note,
            listOf(
                FilterDialogs.Field("At least", current.min?.let(shown).orEmpty(), inputType),
                FilterDialogs.Field("At most", current.max?.let(shown).orEmpty(), inputType),
            ),
            { onSpan(Span.OPEN) },
        ) { (least, most) ->
            val min = read(least)
            val max = read(most)
            val span = Span(valueOf(min), valueOf(max))
            when {
                min is Typed.Unreadable || max is Typed.Unreadable -> "Enter numbers above 0"
                span.min != null && span.max != null && span.min > span.max ->
                    "“At least” is larger than “At most”"
                else -> {
                    onSpan(span)
                    null
                }
            }
        }
    }

    @Suppress("LongParameterList") // the two limits differ only in these
    private fun askLimit(
        title: String,
        note: String,
        hint: String,
        current: String,
        inputType: Int,
        read: (String) -> Typed<Long>,
        onLimit: (Long?) -> Unit,
    ) {
        dialogs.ask(
            title,
            note,
            listOf(FilterDialogs.Field(hint, current, inputType)),
            { onLimit(null) },
        ) { (text) ->
            val typed = read(text)
            if (typed is Typed.Unreadable) {
                "Enter a number above 0"
            } else {
                onLimit(valueOf(typed))
                null
            }
        }
    }

    private fun askArea() {
        val area = filter.area
        dialogs.ask(
            "Map area",
            "In degrees, as Google Maps shows them (Cairo is 30.04, 31.24). Fill in all four.",
            listOf(
                FilterDialogs.Field("South edge (latitude)", area?.south.shown(), SIGNED),
                FilterDialogs.Field("North edge (latitude)", area?.north.shown(), SIGNED),
                FilterDialogs.Field("West edge (longitude)", area?.west.shown(), SIGNED),
                FilterDialogs.Field("East edge (longitude)", area?.east.shown(), SIGNED),
            ),
            { filter = filter.copy(area = null) },
        ) { texts ->
            val edges =
                texts.mapIndexed { index, text ->
                    valueOf(FilterInput.degrees(text, if (index < 2) LATITUDE else LONGITUDE))
                }
            val (south, north, west, east) = edges
            when {
                south == null || north == null || west == null || east == null ->
                    "Fill in all four: latitude −90 to 90, longitude −180 to 180"
                south > north -> "The south edge is above the north edge"
                else -> {
                    filter = filter.copy(area = MapArea(south, north, west, east))
                    null
                }
            }
        }
    }

    private fun askAlbums() {
        io.execute {
            val albums = Sources.albums(account)
            activity.runOnUiThread {
                when {
                    activity.isFinishing || activity.isDestroyed -> Unit
                    albums.isEmpty() ->
                        Toast.makeText(activity, "No albums found", Toast.LENGTH_SHORT).show()
                    else ->
                        dialogs.askAlbums(albums, filter.albumsLeftOut) {
                            filter = filter.copy(albumsLeftOut = it)
                        }
                }
            }
        }
    }

    private fun setDates(dates: DateRange) {
        filter = filter.copy(dates = dates)
    }

    private fun shown(rule: TextRule): String =
        FilterText.rule(rule)?.replaceFirstChar(Char::uppercase) ?: ANY

    private fun shown(area: MapArea): String =
        "${area.south} to ${area.north}, ${area.west} to ${area.east}"

    private fun Double?.shown(): String = this?.toString().orEmpty()

    private fun name(need: Need): String =
        when (need) {
            Need.EITHER -> "Included"
            Need.WITH -> "Only these"
            Need.WITHOUT -> "Left out"
        }

    private fun place(need: Need): String =
        when (need) {
            Need.EITHER -> ANY
            Need.WITH -> "Only items with a location"
            Need.WITHOUT -> "Only items without one"
        }

    private fun name(kind: DateKind): String =
        when (kind) {
            DateKind.TAKEN -> "Date taken"
            DateKind.UPLOADED -> "Date uploaded"
        }

    private fun inOrOut(outside: Boolean): String =
        if (outside) "Everything outside these days" else "Only these days"

    private fun sharing(leftOut: Boolean): String = if (leftOut) "Left out" else "Included"

    private fun plain(bytes: Long, unit: Long): String =
        (bytes.toDouble() / unit).toString().removeSuffix(".0")

    private fun <T> valueOf(typed: Typed<T>): T? = (typed as? Typed.Value)?.value

    private companion object {
        const val ANY = "Any"
        const val ANY_DAY = "Any day"
        const val NO_LIMIT = "No limit"
        const val LATITUDE = 90.0
        const val LONGITUDE = 180.0
        const val NUMBER = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        const val SIGNED = NUMBER or InputType.TYPE_NUMBER_FLAG_SIGNED
    }
}
