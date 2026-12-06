/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-05.
 */

package app.morphe.extension.youtube.swipecontrols

import app.morphe.extension.youtube.shared.ShortsSeekbar
import app.morphe.extension.youtube.shared.VideoInformation
import app.morphe.extension.youtube.swipecontrols.views.SwipeControlsOverlayLayout

/**
 * Seeks a Short for the horizontal swipe gesture.
 *
 * The playback position is reported asynchronously. A swipe sends many small steps, so the target
 * is tracked here for the length of the gesture instead of being read back from the player.
 */
internal object ShortsSeekGesture {
    private var target: Long? = null

    /** Forget the target when a new gesture begins. */
    fun reset() {
        target = null
    }

    /**
     * Moves the Short by the given amount and shows the new position.
     *
     * @param deltaMillis milliseconds to move. Negative values seek backwards.
     */
    fun seekBy(deltaMillis: Int, overlay: SwipeControlsOverlayLayout) {
        val duration = VideoInformation.getVideoLength()
        if (duration <= 0) return

        val start = target ?: VideoInformation.getVideoTime().coerceAtLeast(0)
        val newTarget = (start + deltaMillis).coerceIn(0, duration - 1)
        if (!ShortsSeekbar.seekTo(newTarget)) return

        target = newTarget
        overlay.onSeekPositionChanged(newTarget, duration)
    }
}
