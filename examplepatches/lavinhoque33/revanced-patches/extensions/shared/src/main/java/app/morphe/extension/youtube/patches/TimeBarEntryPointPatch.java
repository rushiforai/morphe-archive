/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches;

import app.morphe.extension.youtube.settings.Settings;

/**
 * The button beside the timestamp of the player opens either the chapters of the video or, for a video
 * without chapters, the "In this video" key moments. The app shows one of the two at a time with the same
 * button, so each kind has its own switch and hiding one never touches the other.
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

    static boolean showEntryPoint(boolean show, boolean isChapter, boolean hideChapters, boolean hideInThisVideo) {
        if (!show) return false;

        return isChapter ? !hideChapters : !hideInThisVideo;
    }
}
