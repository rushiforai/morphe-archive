package app.morphe.extension.shared.patches.toolkit

import android.content.Context

/** The Safe Offload settings, kept across restarts: which parts of an original its copy keeps. */
internal class OffloadPrefs(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Every part until the user switches one off. */
    fun carried(): Set<CarryPart> {
        val saved = prefs.getStringSet(CARRIED, null) ?: return CarryPart.entries.toSet()
        return CarryPart.entries.filterTo(HashSet()) { it.name in saved }
    }

    fun setCarried(parts: Set<CarryPart>) {
        prefs.edit().putStringSet(CARRIED, parts.mapTo(HashSet()) { it.name }).apply()
    }

    /**
     * Whether a verified copy's local original goes to Android's trash. Off until the user asks.
     */
    fun trashLocalOriginals(): Boolean = prefs.getBoolean(TRASH_LOCAL, false)

    fun setTrashLocalOriginals(on: Boolean) {
        prefs.edit().putBoolean(TRASH_LOCAL, on).apply()
    }

    private companion object {
        const val PREFS = "morphe_offload"
        const val CARRIED = "carried_parts"
        const val TRASH_LOCAL = "trash_local_originals"
    }
}
