/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 * Modified by lavinhoque33, 2026-12-11.
 */

package app.morphe.extension.youtube.patches;

import app.morphe.extension.youtube.settings.Settings;

/**
 * The button beside the timestamp of the player opens either the chapters of the video or, for a video
 * without chapters, the "In this video" key moments. The app shows one of the two at a time with the same
 * button, so each kind has its own switch and hiding one never touches the other.
 * <p>
 * YouTube 20.05 and 21.13 have no shared button: the chapter title and "In this video" are two text views
 * that the app shows and hides on their own, and each has its own hook with the same switches.
 */
@SuppressWarnings("unused")
public final class TimeBarEntryPointPatch {
    private static final boolean HIDE_CHAPTERS_BUTTON = Settings.HIDE_CHAPTERS_BUTTON.get();
    private static final boolean HIDE_IN_THIS_VIDEO_BUTTON = Settings.HIDE_IN_THIS_VIDEO_BUTTON.get();

    /**
     * Injection point.
     * <p>
     * Called right before the app shows or hides the button.
     *
     * @param show      Whether the app wants the button to be shown.
     * @param isChapter Whether the button opens the chapters, otherwise it opens "In this video".
     * @return Whether the button is shown.
     */
    public static boolean showTimeBarEntryPoint(boolean show, boolean isChapter) {
        return showEntryPoint(show, isChapter, HIDE_CHAPTERS_BUTTON, HIDE_IN_THIS_VIDEO_BUTTON);
    }

    /**
     * Injection point of YouTube 20.05 and 21.13.
     * <p>
     * Called right before the app shows or hides the chapter title next to the timestamp.
     *
     * @param show Whether the app wants the chapter title to be shown.
     * @return Whether the chapter title is shown.
     */
    public static boolean showTimeBarChapterTitle(boolean show) {
        return showText(show, HIDE_CHAPTERS_BUTTON);
    }

    /**
     * Injection point of YouTube 20.05 and 21.13.
     * <p>
     * Called right before the app shows or hides "In this video" next to the timestamp.
     *
     * @param show Whether the app wants "In this video" to be shown.
     * @return Whether "In this video" is shown.
     */
    public static boolean showTimeBarInThisVideo(boolean show) {
        return showText(show, HIDE_IN_THIS_VIDEO_BUTTON);
    }

    static boolean showEntryPoint(boolean show, boolean isChapter, boolean hideChapters, boolean hideInThisVideo) {
        return showText(show, isChapter ? hideChapters : hideInThisVideo);
    }

    static boolean showText(boolean show, boolean hide) {
        return show && !hide;
    }
}
