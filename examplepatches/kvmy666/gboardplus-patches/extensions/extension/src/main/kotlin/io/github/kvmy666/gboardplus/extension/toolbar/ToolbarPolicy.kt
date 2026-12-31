package io.github.kvmy666.gboardplus.extension.toolbar

import kotlin.math.max

/**
 * Pure JVM geometry for the keyboard toolbar. No Android imports, so the formulas are proven
 * without a device.
 *
 * The numbers are the module's own: `buttonSize` is `48dp * buttonMultiplier` with an `18dp`
 * floor, the bar is `60%` of the Enter key row times the height multiplier with a `14dp` floor,
 * and the glyph is `18sp * buttonMultiplier` clamped to `9..40sp` and to `95%` of the bar.
 */
object ToolbarPolicy {
    /**
     * One button's width in pixels. Base 48dp scaled by [multiplier], never below 18dp.
     * Mirrors `GboardPlusHook.kt:1404-1406`.
     */
    @JvmStatic
    fun buttonSizePx(density: Float, multiplier: Float): Int {
        val scaled = (48f * density * multiplier).toInt()
        val floor = (18f * density).toInt()
        return max(scaled, floor)
    }

    /**
     * Bar height in pixels. With a measured Enter key, `60% * enterKeyHeight * multiplier`, never
     * below 14dp; without one, [fallbackPx] (the initial 44dp placeholder). Mirrors
     * `GboardPlusHook.kt:1239-1247`.
     */
    @JvmStatic
    fun toolbarHeightPx(
        enterKeyHeightPx: Int,
        multiplier: Float,
        density: Float,
        fallbackPx: Int
    ): Int {
        if (enterKeyHeightPx <= 0) return fallbackPx
        val scaled = (enterKeyHeightPx * 0.6f * multiplier).toInt()
        val floor = (14f * density).toInt()
        return max(scaled, floor)
    }

    /**
     * Glyph size in sp: `18 * buttonMultiplier` clamped to `9..40` and never more than `95%` of the
     * bar height in dp. Mirrors `GboardPlusHook.kt:1257-1259`.
     */
    @JvmStatic
    fun glyphSp(buttonMultiplier: Float, toolbarHeightPx: Int, density: Float): Float {
        val base = (18f * buttonMultiplier).coerceIn(9f, 40f)
        return base.coerceAtMost(toolbarHeightPx / density * 0.95f)
    }
}
