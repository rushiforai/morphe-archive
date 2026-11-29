/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-11-28.
 * Written by lavinhoque33, 2026-11-10.
 */
package app.morphe.extension.music.patches.downloads;

/**
 * What the Download button of a playlist or album header does and shows. A list is saved for the header once every
 * track has its stream copy and its download has finished: its videos are saved after its audio.
 *
 * <p>A Stream list that is saved, kept incomplete or being downloaded removes when the button is tapped, so the
 * button never keeps the plain Download arrow then: a saved list shows the green check, every other list that
 * removes shows the remove icon of {@link HeaderRemoveIcon}. The tap and the look are decided together here.
 */
final class HeaderDownloadState {
    enum Tap {
        /** Start the download. */
        DOWNLOAD,
        /** Ask whether to remove the list: it is saved, kept incomplete, or its Stream download runs. */
        REMOVE,
        /** A download of the list that is not a Stream download is running; say so. */
        IN_PROGRESS
    }

    /** What the button shows. */
    enum Look {
        /** The stock Download arrow. */
        STOCK,
        /** The stock arrow with the green check of a saved list. */
        CHECK,
        /** The remove icon in place of the arrow. */
        REMOVE_ICON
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
        if (streamRunning || (streamCopy && retained)) return Tap.REMOVE;
        if (running) return Tap.IN_PROGRESS;

        return streamCopy && saved ? Tap.REMOVE : Tap.DOWNLOAD;
    }

    /**
     * @param checkmarks Downloaded checkmarks are on.
     * @param saved      {@link #isSaved}.
     * @param tap        {@link #tapOf}.
     */
    static Look lookOf(boolean checkmarks, boolean saved, Tap tap) {
        if (checkmarks && saved) return Look.CHECK;

        return tap == Tap.REMOVE ? Look.REMOVE_ICON : Look.STOCK;
    }
}
