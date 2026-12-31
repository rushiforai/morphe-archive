/*
 * Copyright 2026 Vetra contributors
 * https://github.com/K1at3s/vetra-instagram-patches
 *
 * Stands in for the HushGram class of the same name, for the features ported from
 * https://github.com/SysAdminDoc/HushGram (GPLv3). See scripts/port-hushgram.py.
 */
package app.hushgram.extension.instagram.misc;

import app.morphe.extension.crimera.sheet.ActivityTracker;

/** HushGram records what it does behind other apps. Here it only answers whether Instagram is in front. */
public final class BackgroundWork {
    public static final String BACKGROUND_PLAY = "background_play";
    public static final String FEED_SEEK_BAR = "feed_seek_bar";
    public static final String OLDER_MESSAGES = "older_messages";
    public static final String MEDIA_CACHE = "media_cache";

    private BackgroundWork() {
    }

    public static boolean inFront() {
        return ActivityTracker.current() != null;
    }

    /** Whether repeated work may go on. A view's own loop stops by itself when the view goes. */
    public static boolean mayRun(String source, Runnable restart) {
        return true;
    }

    public static void ran(String source) {
    }
}
