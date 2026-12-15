/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

import app.fakh.extension.shared.Features;

/** Whether the row of the notification list being composed is one that has been read, so its text is drawn faded. */
@SuppressWarnings("unused")
public final class ReadNotifications {
    // Whether the row being composed has been read.
    private static boolean read;

    private ReadNotifications() {
    }

    /**
     * Takes the state of the row about to be composed.
     *
     * @param unread The notification's unread flag.
     */
    public static void unread(boolean unread) {
        read = !unread;
    }

    /**
     * Whether the row last given to {@link #unread} is drawn faded.
     *
     * @return True for a read notification while the switch is on.
     */
    public static boolean dims() {
        return read && Features.on("fakh_dim_read_notifications");
    }
}
