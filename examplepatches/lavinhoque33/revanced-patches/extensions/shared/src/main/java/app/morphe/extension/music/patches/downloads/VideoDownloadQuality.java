/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-28.
 */
package app.morphe.extension.music.patches.downloads;

/**
 * The tallest picture a playlist or album download may save as its video, named as the app names its own download
 * qualities. The cap is an "up to": a video that is offered only at a lower rung, or only in a format this device
 * cannot decode, is saved at the highest rung that is. Captured when a playlist download or sync batch starts, never
 * consulted by playback, and never applied to a copy that is already saved.
 */
public enum VideoDownloadQuality {
    LOW(144), MEDIUM(360), MEDIUM_HIGH(480), HIGH(720), FULL_HD(1080);

    private final int rung;

    VideoDownloadQuality(int rung) {
        this.rung = rung;
    }

    /** The height class of the picture, as the label of a video stream names it: 144, 360, 480, 720 or 1080. */
    int rung() {
        return rung;
    }
}
