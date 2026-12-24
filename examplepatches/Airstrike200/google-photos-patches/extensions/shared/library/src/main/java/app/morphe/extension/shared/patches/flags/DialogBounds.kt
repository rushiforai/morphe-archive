@file:Suppress("MagicNumber") // layout: window fractions and dp caps

package app.morphe.extension.shared.patches.flags

/** A dialog window size in pixels. */
data class WindowSize(val width: Int, val height: Int)

/** The screen's size in pixels and its density. */
data class ScreenSize(val width: Int, val height: Int, val density: Float)

/** One side of a dialog: a share of the screen, capped at [capDp] when there is a cap. */
class Extent(val fraction: Float, val capDp: Int?) {
    fun pixels(screenPx: Int, density: Float): Int {
        val share = (screenPx * fraction).toInt()
        return capDp?.let { minOf(share, (it * density).toInt()) } ?: share
    }
}

/** The kinds of screen a full dialog is sized for, each with its window's extents. */
enum class ScreenClass(private val width: Extent, private val height: Extent) {
    COMPACT(Extent(0.94f, 520), Extent(0.88f, null)),
    LARGE_PORTRAIT(Extent(0.90f, 720), Extent(0.86f, null)),
    LARGE_LANDSCAPE(Extent(0.92f, 1050), Extent(0.92f, 760));

    fun windowSize(screen: ScreenSize): WindowSize =
        WindowSize(
            width.pixels(screen.width, screen.density),
            height.pixels(screen.height, screen.density),
        )
}
