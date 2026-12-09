/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-08.
 */

package app.morphe.extension.youtube.swipecontrols.misc

import kotlin.math.max

/** The two horizontal swipe zones of a Short and the area they are cut from. */
data class ShortsZones(
    /** Where a swipe can start: the Short without its insets. */
    val swipeBounds: Rectangle,
    val top: Rectangle,
    val bottom: Rectangle,
)

/**
 * How the swipe zones are cut out of the bounds of a player.
 *
 * The live gesture capture and the settings preview both use these functions, so what the preview draws is
 * what a touch can start in. Sizes in dp are converted by the caller with the density of the screen.
 */
object SwipeZoneGeometry {
    const val INLINE_SIDE_INSET_DP = 20f
    const val INLINE_TOP_INSET_DP = 16f
    const val INLINE_BOTTOM_INSET_DP = 24f

    /**
     * Applied *inside* the swipe bounds on both sides of a horizontal zone,
     * to avoid conflicting with system back gestures.
     */
    const val HORIZONTAL_INNER_DEAD_ZONE_DP = 40f

    /**
     * The part of a player that handles its own touches, such as the portrait watch player and Shorts,
     * where a swipe can start. Its edges stay clear for the system gestures.
     *
     * @param playerBounds the visible bounds of the player.
     * @return the bounds, or null if nothing is left of them.
     */
    @JvmStatic
    fun inlineSwipeBounds(playerBounds: Rectangle, dipToPixels: (Float) -> Int): Rectangle? {
        val sideInset = dipToPixels(INLINE_SIDE_INSET_DP)
        val topInset = dipToPixels(INLINE_TOP_INSET_DP)
        val bottomInset = dipToPixels(INLINE_BOTTOM_INSET_DP)

        val bounds = Rectangle(
            playerBounds.left + sideInset,
            playerBounds.top + topInset,
            playerBounds.width - sideInset * 2,
            playerBounds.height - topInset - bottomInset,
        )
        return bounds.takeIf { it.width > 0 && it.height > 0 }
    }

    /**
     * A zone at the top or the bottom of the swipe bounds, for the horizontal swipes.
     *
     * @param areaPercent the percentage of the height of the swipe bounds the zone takes.
     * @param innerDeadZone the width in pixels that is left out at both sides of the zone.
     */
    @JvmStatic
    fun horizontalZone(
        swipeBounds: Rectangle,
        areaPercent: Int,
        innerDeadZone: Int,
        fromTop: Boolean,
    ): Rectangle {
        val height = max(0, swipeBounds.height * areaPercent / 100)

        return Rectangle(
            swipeBounds.left + innerDeadZone,
            if (fromTop) swipeBounds.top else swipeBounds.bottom - height,
            max(0, swipeBounds.width - innerDeadZone * 2),
            height,
        )
    }

    /**
     * The horizontal zones of a Short, as the live gesture cuts them.
     *
     * @param playerBounds the visible bounds of the Short.
     * @param areaPercent the percentage of the height of the swipe bounds each zone takes.
     * @return the zones, or null if the Short is too small to have any.
     */
    @JvmStatic
    fun shortsZones(playerBounds: Rectangle, areaPercent: Int, dipToPixels: (Float) -> Int): ShortsZones? {
        val swipeBounds = inlineSwipeBounds(playerBounds, dipToPixels) ?: return null
        val innerDeadZone = dipToPixels(HORIZONTAL_INNER_DEAD_ZONE_DP)

        return ShortsZones(
            swipeBounds,
            horizontalZone(swipeBounds, areaPercent, innerDeadZone, fromTop = true),
            horizontalZone(swipeBounds, areaPercent, innerDeadZone, fromTop = false),
        )
    }
}
