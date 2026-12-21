/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavin33, 2026-12-04
 * Modified by lavin33, 2026-12-04
 */
package app.morphe.extension.music.patches.animatedartwork;

/** The inactivity timeout of the visible full-screen player controls, in uptime milliseconds. */
final class ArtworkControlsTimeout {
    private static final long AUTO_HIDE_DELAY_MS = 5000;
    private static final long INACTIVE = -1;

    private long deadline = INACTIVE;

    /** Returns true when the caller needs to post the first timer callback. */
    boolean restart(long now) {
        boolean needsCallback = !isArmed();
        deadline = now + AUTO_HIDE_DELAY_MS;
        return needsCallback;
    }

    boolean isArmed() {
        return deadline != INACTIVE;
    }

    /** Returns -1 if canceled, zero if due, or the delay before the next check. */
    long remaining(long now) {
        return isArmed() ? Math.max(0, deadline - now) : INACTIVE;
    }

    void cancel() {
        deadline = INACTIVE;
    }
}
