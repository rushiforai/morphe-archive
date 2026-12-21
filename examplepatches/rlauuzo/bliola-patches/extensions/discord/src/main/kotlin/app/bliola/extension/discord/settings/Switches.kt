// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.settings

import app.reseam.discord.phoenix.Phoenix

/** When turning a switch changes what Discord shows. */
enum class Applies { AT_ONCE, AFTER_RESTART }

/** One feature the menu turns on and off. The feature registers everything it changes inside [gated]. */
class Switch internal constructor(
    val key: String,
    val group: String,
    val label: String,
    val description: String,
    val applies: Applies,
    private val launched: Boolean
) {
    /** What the menu shows, and what the feature does from the next launch on. */
    @Volatile
    var saved = launched
        internal set

    /**
     * Why the switch cannot be used now, such as Nitro that already includes the feature, or null. The menu then
     * shows the switch grayed, with this reason.
     */
    @Volatile
    var unavailableReason: () -> String? = { null }

    /** What the grayed switch shows: on when the feature works without Bliola, off when it cannot work at all. */
    @Volatile
    var onWhileUnavailable = true

    /** Runs on the main thread after the menu saved a change, for a feature whose change Phoenix does not draw. */
    var onChange: () -> Unit = {}

    /** Whether this switch can currently be toggled in the menu. */
    val available get() = unavailableReason() == null

    /**
     * Whether the feature acts now. A feature that applies after a restart keeps its value at launch, as Phoenix
     * keeps what it already loaded and would otherwise show a mix of changed and unchanged content.
     */
    val enabled get() = if (applies == Applies.AT_ONCE) saved else launched

    /** Whether the feature acts otherwise than the menu shows until Discord restarts. */
    val pendingRestart get() = available && enabled != saved

    /**
     * Runs [register] so the hooks it adds act only while [enabled]. A feature that applies after a restart and was
     * off at launch cannot act before the next launch, so it adds no hooks.
     */
    fun gated(register: () -> Unit) {
        if (applies == Applies.AFTER_RESTART && !launched) return
        Phoenix.gated({ enabled }, register)
    }
}

/** A section of switches in the menu. */
data class SwitchGroup(val name: String, val switches: List<Switch>)

/**
 * The switches of this patched app. [read] and [write] keep each one's value by its key, and [refresh] makes
 * Phoenix show the change of a switch that applies at once.
 */
class SwitchBoard(
    private val read: (String) -> Boolean?,
    private val write: (String, Boolean) -> Unit,
    private val refresh: () -> Unit
) {
    private val added = mutableListOf<Switch>()

    /** Grouped by section name, in the order the menu lists them. */
    val groups
        get() = added
            .groupBy { it.group }
            .entries
            .sortedBy { it.key }
            .map { (name, items) -> SwitchGroup(name, items.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.label })) }

    val pendingRestart get() = added.any { it.pendingRestart }

    /** The [groups] with only the switches that have [query] in their label, description or group name. */
    fun search(query: String) = groups
        .map { group ->
            group.copy(switches = group.switches.filter { switch ->
                listOf(switch.label, switch.description, switch.group).any { it.contains(query, ignoreCase = true) }
            })
        }
        .filter { it.switches.isNotEmpty() }

    /** Starts at the value [read] keeps for [key], or at [default] when there is none. */
    fun add(key: String, group: String, label: String, description: String, default: Boolean, applies: Applies) =
        Switch(key, group, label, description, applies, read(key) ?: default).also { added += it }

    fun set(switch: Switch, on: Boolean) {
        switch.saved = on
        write(switch.key, on)
        switch.onChange()
        if (switch.applies == Applies.AT_ONCE) refresh()
    }
}
