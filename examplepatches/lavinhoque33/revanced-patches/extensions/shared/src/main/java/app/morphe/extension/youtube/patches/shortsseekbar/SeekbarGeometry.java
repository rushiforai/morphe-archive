/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches.shortsseekbar;

final class SeekbarGeometry {
    private SeekbarGeometry() {
    }

    /** Only the space above the native bar is usable. The navigation inset is already below it. */
    static int lift(int naturalTop, int safeTop, int percent) {
        return Math.round(Math.max(0, naturalTop - safeTop) * (percent / 100f));
    }
}
