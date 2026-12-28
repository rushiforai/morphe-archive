/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/commit/ee26db0
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches;

/** One search field's motion, timed from the last edit rather than the last frame. */
final class SearchCursorMotion {
    private static final int MOVE_MS = 160;
    private static final int HOLD_MS = 500;
    private static final int FADE_MS = 600;
    private static final int STEPS = 16;
    private static final int[] FADE_TIMES = new int[STEPS + 1];

    static {
        // Invert the cosine curve once. Each scheduled frame changes opacity by one equal step.
        for (int i = 1; i <= STEPS; i++) {
            FADE_TIMES[i] = (int) Math.round(FADE_MS * Math.acos(1 - 2d * i / STEPS) / Math.PI);
        }
    }

    private int offset = -1;
    private float start;
    private int target;
    private long movedAt;
    float x;
    int alpha;
    long delay;

    void reset() {
        offset = -1;
    }

    void update(long now, int newOffset, int newTarget) {
        if (offset != newOffset || target != newTarget) {
            start = offset < 0 ? newTarget : x;
            target = newTarget;
            offset = newOffset;
            movedAt = now;
        }

        long elapsed = now - movedAt;
        if (elapsed < MOVE_MS && start != target) {
            float remaining = 1 - (float) elapsed / MOVE_MS;
            x = target + (start - target) * remaining * remaining;
            alpha = 255;
            delay = 0;
            return;
        }

        x = target;
        if (elapsed < HOLD_MS) {
            alpha = 255;
            delay = HOLD_MS + FADE_TIMES[1] - elapsed;
            return;
        }

        long fade = elapsed - HOLD_MS;
        int phase = (int) (fade % FADE_MS);
        int step = 0;
        while (FADE_TIMES[step + 1] <= phase) step++;

        int opacity = fade / FADE_MS % 2 == 0 ? STEPS - step : step;
        alpha = Math.round(255f * opacity / STEPS);
        delay = FADE_TIMES[step + 1] - phase;
    }
}
