/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.videocodec;

/**
 * Tells when a chosen codec did not play. The app can end up with no video format at all for a codec it does not
 * select, which shows a black picture without an error. The clock starts when the formats of the video are
 * filtered, and the choice is given up once, so a codec that fails never makes the video reload again.
 * Nothing here depends on Android, so it can be tested on the JVM.
 */
public final class VideoCodecWatchdog {

    private String requestedVideoId;
    private String armedVideoId;
    private VideoCodec wanted;
    private int generation;

    /**
     * A codec was chosen for a video that is about to load.
     */
    public synchronized void request(String videoId, VideoCodec codec) {
        generation++;
        requestedVideoId = videoId;
        armedVideoId = null;
        wanted = codec;
    }

    /**
     * The formats of the video were filtered. Only the first time after a request starts the watch.
     *
     * @return The number to give {@link #expire} when the time is up, or 0 if there is nothing to watch.
     */
    public synchronized int start(String videoId) {
        if (!videoId.equals(requestedVideoId)) {
            return 0;
        }
        armedVideoId = requestedVideoId;
        requestedVideoId = null;
        return generation;
    }

    /**
     * The player plays a video format.
     *
     * @param codec The codec of the format, or null if it is not known.
     */
    public synchronized void onPlayingCodec(VideoCodec codec) {
        if (armedVideoId != null && codec == wanted) {
            armedVideoId = null;
        }
    }

    /**
     * The choice is not wanted any more, or the video is another one.
     */
    public synchronized void cancel() {
        generation++;
        requestedVideoId = null;
        armedVideoId = null;
    }

    /**
     * The time is up.
     *
     * @param playingVideoId The video that is open now.
     * @return If the codec did not play and the choice must be given up. It is true only once per request.
     */
    public synchronized boolean expire(int expiredGeneration, String playingVideoId) {
        if (generation != expiredGeneration || armedVideoId == null) {
            return false;
        }

        boolean failed = armedVideoId.equals(playingVideoId);
        armedVideoId = null;
        return failed;
    }
}
