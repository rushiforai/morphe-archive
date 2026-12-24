package app.morphe.extension.shared.patches.flags

import app.morphe.extension.shared.patches.flags.PhotoFlagsRegistry.CuratedFlag
import app.morphe.extension.shared.patches.flags.PhotoFlagsRegistry.FlagType

/** One flag shown in the manager: a curated Morphe flag or one the user added. */
sealed interface FlagItem {
    val key: String
    val value: FlagValue
    val title: String
    val searchText: String

    fun withValue(value: FlagValue): FlagItem

    data class Curated(val flag: CuratedFlag, override val value: FlagValue) : FlagItem {
        override val key: String = flag.key
        override val title: String = flag.title
        override val searchText: String =
            listOfNotNull(key, flag.title, flag.description, flag.triggerTarget, value.display)
                .joinToString(" ")
                .lowercase()

        override fun withValue(value: FlagValue): FlagItem = copy(value = value)
    }

    data class Custom(override val key: String, override val value: FlagValue) : FlagItem {
        override val title: String = key
        override val searchText: String = "$key ${value.display}".lowercase()

        override fun withValue(value: FlagValue): FlagItem = copy(value = value)
    }
}

/** Whether the curated presets are listed: [CLEARED] after a reset until they are loaded again. */
enum class PresetState {
    LOADED,
    CLEARED,
}

/** Everything the manager lists, read once from storage. */
data class FlagSnapshot(val curated: List<FlagItem>, val custom: List<FlagItem>) {
    val isEmpty: Boolean
        get() = curated.isEmpty() && custom.isEmpty()

    val customKeys: Set<String>
        get() = custom.mapTo(LinkedHashSet()) { it.key }
}

/** This snapshot with [entries]' values written over the matching flags. */
fun FlagSnapshot.with(entries: List<FlagEntry>): FlagSnapshot {
    val values = entries.associate { it.key to it.value }
    val update = { item: FlagItem -> values[item.key]?.let { item.withValue(it) } ?: item }
    return FlagSnapshot(curated.map(update), custom.map(update))
}

/** A row of the manager's list. */
sealed interface FlagRow {
    data class Header(val title: String) : FlagRow

    data class Flag(val item: FlagItem) : FlagRow
}

/** What the flag manager shows, worked out from stored values. */
object FlagList {
    /**
     * The manager's flags from [stored] preference values: the [registry]'s curated flags (when
     * [presets] are loaded) and the tracked [customKeys], sorted.
     */
    fun snapshot(
        stored: Map<String, Any?>,
        customKeys: Set<String>,
        presets: PresetState,
        registry: List<CuratedFlag>,
    ): FlagSnapshot {
        val curatedKeys = registry.mapTo(HashSet()) { it.key }
        val curated =
            when (presets) {
                PresetState.LOADED ->
                    registry.map { flag ->
                        val value =
                            stored[flag.key]?.let { FlagValue.normalized(it) }
                                ?: FlagValue.from(flag.defaultValue ?: false)
                        FlagItem.Curated(flag, value)
                    }
                PresetState.CLEARED -> emptyList()
            }
        val custom =
            customKeys
                .filter { !it.startsWith("_") && it !in curatedKeys }
                .sorted()
                .map { FlagItem.Custom(it, FlagValue.normalized(stored[it])) }
        return FlagSnapshot(curated, custom)
    }

    /** Stored text values that [snapshot] read as another type, to write back typed. */
    fun repairs(stored: Map<String, Any?>, snapshot: FlagSnapshot): List<FlagEntry> =
        (snapshot.curated + snapshot.custom)
            .filter { stored[it.key] is String && it.value !is FlagValue.Text }
            .map { FlagEntry(it.key, it.value) }

    /** The flags matching [query], curated first. */
    fun shown(snapshot: FlagSnapshot, query: String): List<FlagItem> {
        val needle = query.trim().lowercase()
        return (snapshot.curated + snapshot.custom).filter { needle in it.searchText }
    }

    /** The list rows for [shown]: curated flags under their category, then the custom flags. */
    fun rows(shown: List<FlagItem>): List<FlagRow> {
        val curatedRows =
            shown
                .filterIsInstance<FlagItem.Curated>()
                .groupBy { it.flag.category.orEmpty() }
                .flatMap { (category, items) ->
                    listOf(FlagRow.Header(categoryTitle(category))) + items.map { FlagRow.Flag(it) }
                }
        val custom = shown.filterIsInstance<FlagItem.Custom>()
        val customRows =
            if (custom.isEmpty()) {
                emptyList()
            } else {
                listOf(FlagRow.Header("Custom flags")) + custom.map { FlagRow.Flag(it) }
            }
        return curatedRows + customRows
    }

    /** The line under a flag's title. */
    fun summary(item: FlagItem): String =
        when (item) {
            is FlagItem.Custom -> {
                "${item.value.kind.label}: ${item.value.display}"
            }
            is FlagItem.Curated -> {
                val description = item.flag.description.orEmpty()
                if (item.value is FlagValue.Bool) {
                    description
                } else {
                    "${item.value.display} · $description"
                }
            }
        }

    /** The status line above the list. */
    fun status(snapshot: FlagSnapshot, shownCount: Int, query: String): String {
        val total = snapshot.curated.size + snapshot.custom.size
        return when {
            snapshot.isEmpty -> "No flags yet. Load the recommended presets or add one from More."
            query.isBlank() ->
                "${snapshot.curated.size} Morphe flags, ${snapshot.custom.size} custom"
            else -> "$shownCount of $total flags match"
        }
    }

    /** [item] turned [to] on or off, or null when it has no on and off. */
    fun switched(item: FlagItem, to: FlagSwitch): FlagEntry? {
        val value =
            when (item) {
                is FlagItem.Curated -> curatedSwitch(item.flag, to)
                is FlagItem.Custom -> item.value.switched(to)
            }
        return value?.let { FlagEntry(item.key, it) }
    }

    private fun curatedSwitch(flag: CuratedFlag, to: FlagSwitch): FlagValue? =
        when (flag.type) {
            FlagType.BOOLEAN -> FlagValue.Bool(to == FlagSwitch.ON)
            FlagType.LONG ->
                FlagValue.Whole(
                    when (to) {
                        FlagSwitch.ON -> (flag.defaultValue as? Number)?.toLong() ?: 1L
                        FlagSwitch.OFF -> 0L
                    }
                )
            FlagType.STRING,
            FlagType.FLOAT,
            null -> null
        }

    private fun categoryTitle(category: String): String =
        // Registry categories start with an emoji.
        category.dropWhile { !it.isLetterOrDigit() }.trim().ifEmpty { category }
}
