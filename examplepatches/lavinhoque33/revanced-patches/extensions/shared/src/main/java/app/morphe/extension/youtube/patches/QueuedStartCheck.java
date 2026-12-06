/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-05.
 */

package app.morphe.extension.youtube.patches;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Checks that a queued video the app started in the background was really loaded by the player.
 * <p>
 * The proof is the player loading the video: its player response, which arrives even when no video is on screen,
 * or the video the player started. If neither is seen in time, the video must be the current one, or the request
 * was dropped and the queued video must go back to the queue instead of being lost.
 */
final class QueuedStartCheck {

    /**
     * Time the player has to load the video. A player response normally arrives in a second.
     */
    static final long TIMEOUT_MILLISECONDS = 10000;

    private final String videoId;
    private final Runnable onNotStarted;

    private final AtomicBoolean started = new AtomicBoolean();
    private boolean finished;

    QueuedStartCheck(String videoId, Runnable onNotStarted) {
        this.videoId = videoId;
        this.onNotStarted = onNotStarted;
    }

    /**
     * Called for every player response, off the main thread, and for every video the player starts.
     *
     * @return If the loaded video is the checked one and this is the first time it was seen.
     */
    boolean onVideoLoaded(String loadedVideoId) {
        return videoId.equals(loadedVideoId) && started.compareAndSet(false, true);
    }

    /**
     * Called on the main thread when the time to load the video is over.
     *
     * @param currentVideoId The video the player has now. If it is the checked video, the video did load.
     * @return If the player did not load the video, in which case the video was handed back.
     */
    boolean finish(String currentVideoId) {
        if (finished) {
            return false;
        }
        finished = true;

        if (started.get() || videoId.equals(currentVideoId)) {
            return false;
        }

        onNotStarted.run();
        return true;
    }
}
