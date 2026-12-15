/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches;

/** Playback positions only; caption templates and synthetic resamples never update this clock. */
final class CaptionPlaybackClock {
    private static final long CLOCK_LAG_MS = 1000;

    private volatile long time = -1;
    private long tickAt;
    private long beforeNativeSeek = -1;
    private long seekOrigin;
    private boolean seekPending;

    static long lag(float speed) {
        return Math.max(CLOCK_LAG_MS, Math.round(speed * CLOCK_LAG_MS));
    }

    long time() {
        return time;
    }

    void requestSeek(long position) {
        seekOrigin = position;
        seekPending = true;
    }

    void clearSeek() {
        seekPending = false;
    }

    boolean consumeSeek(long position) {
        if (!seekPending || position == seekOrigin) return false;
        clearSeek();
        return true;
    }

    void nativeSeek(long position, long now) {
        beforeNativeSeek = time;
        time = position;
        tickAt = now;
    }

    boolean tick(long position, long now, float speed, boolean paused) {
        long delta = position - time;
        long lag = lag(speed);
        if (!seekPending && beforeNativeSeek >= 0 && now - tickAt <= CLOCK_LAG_MS
                && Math.abs(position - beforeNativeSeek) <= lag && Math.abs(delta) > lag) {
            // The native callback arrived first. Discard the already queued clock from before the seek.
            return false;
        }

        beforeNativeSeek = -1;
        double expectedAdvance = paused ? 0 : (now - tickAt) * (double) speed;
        boolean discontinuity = consumeSeek(position)
                || time >= 0 && (delta < -lag || delta > expectedAdvance + lag);
        time = position;
        tickAt = now;
        return discontinuity;
    }

    void clear() {
        time = -1;
        beforeNativeSeek = -1;
        clearSeek();
    }
}
