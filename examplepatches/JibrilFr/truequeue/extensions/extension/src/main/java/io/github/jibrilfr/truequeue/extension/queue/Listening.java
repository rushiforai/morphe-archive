package io.github.jibrilfr.truequeue.extension.queue;

/** Remembers when music was last heard. The times are in milliseconds. */
final class Listening {

    private static final long SAVE_PERIOD = 60_000;
    /** The music can start before the app has the new queue, so an absence only ends a moment later. */
    static final long START_PERIOD = 10_000;

    private boolean isPlaying;
    /** 0 if it is not known. */
    private long lastHeard;
    private long savedAt;

    /** When music started after a silence, and when it was last heard before. */
    private long startedAt;
    private long heardBefore;

    /** @param saved When music was last heard before the app closed, or 0. */
    void restore(long saved) {
        lastHeard = saved;
    }

    /**
     * The music starts, goes on or stops.
     *
     * @return If the time must be saved, since the app can close at any moment. It is not useful to do it every second.
     */
    boolean update(boolean playing, long now) {
        if (!playing && !isPlaying) return false;
        final boolean changed = playing != isPlaying;
        isPlaying = playing;
        // Loading a song also stops the music, but not for long.
        if (changed && playing && now - lastHeard >= START_PERIOD) {
            startedAt = now;
            heardBefore = lastHeard;
        }
        lastHeard = now;
        if (!changed && now - savedAt < SAVE_PERIOD) return false;
        savedAt = now;
        return true;
    }

    private boolean isStarting(long now) {
        return now >= startedAt && now - startedAt < START_PERIOD;
    }

    /** @return When the present absence started, or the one that just ended. It stays the same during an absence. */
    long absenceStart(long now) {
        return isStarting(now) ? heardBefore : lastHeard;
    }

    /** @return If no music has played for at least this long, except in the last seconds. */
    boolean isAway(long now, long duration) {
        if (isPlaying && !isStarting(now)) return false;
        final long start = absenceStart(now);
        final long end = isStarting(now) ? startedAt : now;
        return start > 0 && end - start >= duration;
    }

    long lastHeard() {
        return lastHeard;
    }
}
