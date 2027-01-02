package tw.pamogug.manager.points

/**
 * An enforcement point as a person looks at it, with the words of patch/tools/camera_points/FORMAT.md.
 * Only those that Maps announces too: never one that nobody has checked.
 */
data class MapPoint(
    val id: String,
    /** "official" or "community". */
    val layer: String,
    /** "speed", "enforcement" or "zone". */
    val kind: String,
    val items: List<String>,
    val lat: Double,
    val lng: Double,
    /** Where the traffic it watches is heading, 0 is north. Two for both ways, none if unknown. */
    val to: List<Int>,
    /** It watches both ways, which can be known without [to]. */
    val bothWays: Boolean,
    /** km/h, of the fast lane if the slow one has its own. */
    val limit: Int?,
    val limitSlow: Int?,
    /** "fast" or "slow" if it watches only that lane. */
    val lane: String?,
    val address: String,
    val status: String,
    /** An official one that users corrected. */
    val reported: Boolean,
    /** On the list of the National Police Agency, and on one of a county's own police. */
    val national: Boolean,
    val county: Boolean,
)
