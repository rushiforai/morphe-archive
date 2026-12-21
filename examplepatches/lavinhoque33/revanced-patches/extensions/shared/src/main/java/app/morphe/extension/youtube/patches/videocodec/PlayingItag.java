/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.videocodec;

/**
 * The itag of the video stream that plays. The player also reports that it has no video format, right after it
 * reported one and while a video loads, so such a report says nothing and must not forget the itag that is known.
 * It is forgotten when another video loads. Nothing here depends on Android, so it can be tested on the JVM.
 */
public final class PlayingItag {

    private volatile int itag;

    /**
     * @param reported The itag of the format the player reports, or 0 if the report has no video format.
     * @return If the report has a video format.
     */
    public boolean onReported(int reported) {
        if (reported <= 0) {
            return false;
        }
        itag = reported;
        return true;
    }

    /**
     * @return The itag of the video stream that plays, or 0 if it is not known.
     */
    public int get() {
        return itag;
    }

    public void reset() {
        itag = 0;
    }
}
