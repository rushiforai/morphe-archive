/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavinhoque33, 2026-11-30.
 */

package app.morphe.extension.shared.patches.glassmenus;

/**
 * How closely the frosted picture and the tint of a menu that lies over a playing video follow that video.
 * The list preference stores the constant name.
 * <p>
 * {@link #SMOOTH} is the original behavior and the default.
 */
public enum GlassVideoRate {
    /**
     * A new snapshot follows the last at video cadence for as long as the video changes. A video that
     * stands still is looked at every {@link #refreshMs}. The snapshots are smaller and sampled more coarsely to
     * keep each one cheap, they replace each other without a crossfade, and the tint follows along a short line.
     */
    REAL_TIME(800, 0, 512, 12, 160),
    SMOOTH(800, 400, 768, 24, 600),
    BATTERY_SAVER(2500, 400, 768, 24, 600),
    /** One snapshot when the menu opens, and another when its window returns to the front. */
    STATIC(0, 400, 768, 24, 600);

    /** How often a menu over a video asks for a new snapshot on a timer. 0 never does. */
    final long refreshMs;
    /** How long a snapshot fades into the next one. 0 replaces it at once. */
    final long crossfadeMs;
    /** The longest edge of a snapshot of the window, in pixels. */
    final int copyEdge;
    /** The panel's color is sampled on a grid of this many points per side. */
    final int sampleGrid;
    /** How long the fill takes to glide to a new tint. */
    final long tintGlideMs;

    GlassVideoRate(long refreshMs, long crossfadeMs, int copyEdge, int sampleGrid, long tintGlideMs) {
        this.refreshMs = refreshMs;
        this.crossfadeMs = crossfadeMs;
        this.copyEdge = copyEdge;
        this.sampleGrid = sampleGrid;
        this.tintGlideMs = tintGlideMs;
    }

    /**
     * Keep up with every changing frame. A high refresh display can sample the same 24/30 fps picture twice;
     * allow one video frame from that copy's start before deciding that playback stopped.
     */
    long followDelayMs(boolean moving, boolean wasMoving, long startedAt, long now) {
        if (!followsEveryFrame()) return -1;
        if (moving) return 0;
        if (!wasMoving) return -1;

        return Math.max(0, 42 - (now - startedAt));
    }

    /** True when a snapshot of a changing video is followed by the next one without waiting for the timer. */
    boolean followsEveryFrame() {
        return this == REAL_TIME;
    }

    /**
     * Maps the progress of the tint glide to how far the fill has moved. The glide starts over at each snapshot,
     * and a smoothstep hardly leaves its start, so a fill that follows every frame would never catch up.
     */
    float easeTint(float progress) {
        if (followsEveryFrame()) return progress;

        return progress * progress * (3f - 2f * progress);
    }
}
