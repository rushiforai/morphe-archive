/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.downloads;

import androidx.annotation.Nullable;

/**
 * Decides when a song counts as played, from the playback position the player reports about once a second: after
 * {@link #COUNT_AFTER_MS} of it were heard. Only steps the player can make by playing are added up, so a song that
 * is loaded and left paused, or skipped through by seeking, is not a play. A song that starts over after it counted
 * can count again.
 */
final class PlayMeter {
    static final long COUNT_AFTER_MS = 30_000L;
    /** The longest step between two reports that is still playback: the reports are a second apart at 1x. */
    static final long MAX_STEP_MS = 5_000L;
    private static final long RESTART_BEFORE_MS = 5_000L;

    private String id = "";
    private long last;
    private long heard;
    private boolean counted;

    /**
     * @param currentId  The song the player has now, empty when none.
     * @param positionMs Its playback position.
     * @return the song to count as played by this report, or null.
     */
    @Nullable
    String sample(String currentId, long positionMs) {
        if (!currentId.equals(id)) {
            // The first report of a song may still carry the position of the one before it.
            id = currentId;
            last = positionMs;
            heard = 0;
            counted = false;
            return null;
        }

        long step = positionMs - last;
        last = positionMs;
        if (step < 0 && counted && positionMs < RESTART_BEFORE_MS) {
            heard = 0;
            counted = false;
        } else if (step > 0 && step <= MAX_STEP_MS) {
            heard += step;
        }
        if (counted || heard < COUNT_AFTER_MS || id.isEmpty()) return null;

        counted = true;
        return id;
    }
}
