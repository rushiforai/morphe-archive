package app.morphe.extension.shared.patches.toolkit

import android.content.Context

/** The free-up's settings, kept across restarts. */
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

    /** Whether runs wait while the phone is on anything but Wi-Fi. On until the user says no. */
    fun wifiOnly(): Boolean = prefs.getBoolean(WIFI_ONLY, true)

    fun setWifiOnly(on: Boolean) {
        prefs.edit().putBoolean(WIFI_ONLY, on).apply()
    }

    /** Whether uploads were taken back, or not asked for, until the phone is on Wi-Fi again. */
    fun heldForWifi(): Boolean = prefs.getBoolean(HELD_FOR_WIFI, false)

    fun setHeldForWifi(held: Boolean) {
        if (held != heldForWifi()) {
            prefs.edit().putBoolean(HELD_FOR_WIFI, held).apply()
        }
    }

    private companion object {
        const val PREFS = "morphe_offload"
        const val CARRIED = "carried_parts"
        const val TRASH_LOCAL = "trash_local_originals"
        const val WIFI_ONLY = "wifi_only"
        const val HELD_FOR_WIFI = "held_for_wifi"
    }
}
