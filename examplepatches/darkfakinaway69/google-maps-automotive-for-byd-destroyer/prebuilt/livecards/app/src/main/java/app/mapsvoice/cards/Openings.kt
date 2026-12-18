package app.mapsvoice.cards

/**
 * Doors and windows by seat (owner, 2026-12-17), for a left-hand drive car: the car's "left front" is the driver's. In the
 * car's order; the doors then have the hood and the trunk. BYD Destroyer Services and the Maps card say it in the same words.
 */
internal val SEAT_NAMES = listOf("Driver", "Front passenger", "Rear left", "Rear right")

/** "Driver door open, trunk open", "All doors closed", or only the closed ones the car reports. Null: none reported. 1 = open. */
internal fun doorsText(doors: List<Int?>): String? = openings(SEAT_NAMES.map { "$it door" } + listOf("Hood", "Trunk"), doors, "All doors closed") { "open" }

/** "Driver window 14% open, rear left window 50% open", "All windows closed", or only the closed ones the car reports. Percent open. */
internal fun windowsText(windows: List<Int?>): String? = openings(SEAT_NAMES.map { "$it window" }, windows, "All windows closed") { "$it% open" }

/** What is open; else [allClosed], only if the car reports all four seats; else the closed ones by name. Null or below 0 = not reported. */
private fun openings(names: List<String>, values: List<Int?>, allClosed: String, open: (Int) -> String): String? {
    val reported = names.indices.mapNotNull { i -> values.getOrNull(i)?.takeIf { it >= 0 }?.let { i to it } }
    val opened = reported.filter { it.second > 0 }.map { (i, v) -> "${names[i]} ${open(v)}" }
    val said = opened.ifEmpty {
        if (reported.count { it.first < SEAT_NAMES.size } == SEAT_NAMES.size) return allClosed
        reported.map { (i, _) -> "${names[i]} closed" }
    }
    return said.mapIndexed { n, text -> if (n == 0) text else text.replaceFirstChar { it.lowercase() } }.joinToString(", ").ifEmpty { null }
}
