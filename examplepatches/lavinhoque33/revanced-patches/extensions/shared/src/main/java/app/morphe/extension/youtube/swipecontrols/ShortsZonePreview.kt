/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-08.
 */

package app.morphe.extension.youtube.swipecontrols

import app.morphe.extension.youtube.swipecontrols.SwipeControlsConfigurationProvider.SwipeZoneAction
import app.morphe.extension.youtube.swipecontrols.misc.Rectangle
import app.morphe.extension.youtube.swipecontrols.misc.ShortsZones
import app.morphe.extension.youtube.swipecontrols.misc.SwipeZoneGeometry
import kotlin.math.max
import kotlin.math.min

/**
 * What the settings preview of the Shorts swipe zones shows: a Short of this screen, the zones where
 * a horizontal swipe can start, and the action of each.
 *
 * It is built from the same settings and the same geometry as the live gesture, see
 * [SwipeControlsConfigurationProvider] and [SwipeZoneGeometry]. All sizes are pixels of the screen.
 */
data class ShortsZonePreview(
    /** The Short, which fills the screen. */
    val player: Rectangle,
    val zones: ShortsZones,
    /** The percentage of the swipe height that each zone takes. */
    val areaPercent: Int,
    val topAction: SwipeZoneAction,
    val bottomAction: SwipeZoneAction,
) {
    companion object {
        /**
         * Reads the settings now, so a changed action or area shows without a restart.
         *
         * @param screenWidth the width of the screen. A Short is upright, so the longer side is its height.
         * @param screenHeight the height of the screen.
         * @return the preview, or null if the screen is too small to have zones.
         */
        @JvmStatic
        fun current(screenWidth: Int, screenHeight: Int, dipToPixels: (Float) -> Int): ShortsZonePreview? {
            val player = Rectangle(0, 0, min(screenWidth, screenHeight), max(screenWidth, screenHeight))
            val areaPercent = SwipeControlsConfigurationProvider.shortsHorizontalZonePercent()
            val zones = SwipeZoneGeometry.shortsZones(player, areaPercent, dipToPixels) ?: return null

            return ShortsZonePreview(
                player,
                zones,
                areaPercent,
                SwipeControlsConfigurationProvider.shortsTopAction(),
                SwipeControlsConfigurationProvider.shortsBottomAction(),
            )
        }
    }
}
