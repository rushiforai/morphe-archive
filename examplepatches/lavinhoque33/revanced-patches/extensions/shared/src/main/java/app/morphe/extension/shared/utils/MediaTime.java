/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.shared.utils;

import java.util.Locale;

public final class MediaTime {

    private MediaTime() {
    }

    /**
     * @return The time as the video player shows it, such as 0:05, 12:34 or 1:02:03.
     */
    public static String format(long milliseconds) {
        final long seconds = Math.max(0, milliseconds) / 1000;
        final long hours = seconds / 3600;
        final long minutes = seconds / 60 % 60;
        return hours > 0
                ? String.format(Locale.ROOT, "%d:%02d:%02d", hours, minutes, seconds % 60)
                : String.format(Locale.ROOT, "%d:%02d", minutes, seconds % 60);
    }
}
