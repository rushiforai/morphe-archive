/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Modified by lavinhoque33, 2026-11-28.
 * Written by lavinhoque33, 2026-11-10.
 */
package app.morphe.extension.music.patches.downloads;

/**
 * What the Download button of a playlist or album header does and shows. A list is saved for the header once every
 * track has its stream copy and its download has finished: its videos are saved after its audio.
 *
 * The overlay and the stock command share one decision, including when checks are hidden.
 */
final class HeaderDownloadState {
    enum Tap { DOWNLOAD, MANAGE, PAUSE, RESUME, IN_PROGRESS }

    /** What the button shows. */
    enum Look {
        /** The stock Download arrow. */
        STOCK,
        /** The stock arrow with the green check of a saved list. */
        CHECK,
        CONTROL
    }

    private HeaderDownloadState() {}

    /**
     * @param registered Every available track of the list has a stream copy.
     * @param running    A download of the list is running.
     */
    static boolean isSaved(boolean registered, boolean running) {
        return registered && !running;
    }

    /**
     * @param streamCopy    Playlist downloads save stream copies.
     * @param saved         {@link #isSaved}.
     * @param streamRunning A Stream download of the list is running and was not removed.
     * @param retained      Stream mode keeps the list in the Stream store, saved whole or not: its download is
     *                      pending, or it was interrupted or lost a copy.
     * @param running       A download of the list is running, whatever its mode.
     */
    static Tap tapOf(boolean streamCopy, boolean saved, boolean streamRunning, boolean retained, boolean running) {
        if (streamRunning) return Tap.PAUSE;
        if (running) return Tap.IN_PROGRESS;

        if (!streamCopy) return Tap.DOWNLOAD;
        if (saved) return Tap.MANAGE;
        return retained ? Tap.RESUME : Tap.DOWNLOAD;
    }

    /**
     * @param checkmarks Downloaded checkmarks are on.
     * @param saved      {@link #isSaved}.
     * @param tap        {@link #tapOf}.
     */
    static Look lookOf(boolean checkmarks, boolean saved, Tap tap) {
        if (checkmarks && saved) return Look.CHECK;

        return switch (tap) {
            case PAUSE, RESUME, MANAGE -> Look.CONTROL;
            default -> Look.STOCK;
        };
    }
}
