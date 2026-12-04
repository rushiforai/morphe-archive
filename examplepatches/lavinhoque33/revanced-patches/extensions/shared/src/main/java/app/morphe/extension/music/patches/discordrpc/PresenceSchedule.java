/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-02.
 */
package app.morphe.extension.music.patches.discordrpc;

/**
 * When a changed playback state is sent to Discord.
 * <p>
 * The state is sent once it stopped changing for {@link #SETTLE_MS}, so a rapid run of skips or the pause
 * and play blip of a track change shows one update. A state that keeps changing is still sent after
 * {@link #MAX_DEFER_MS}, and no two updates are closer than {@link #MIN_INTERVAL_MS}, which is what
 * Discord allows (5 presence updates per 20 seconds).
 */
final class PresenceSchedule {

    static final long SETTLE_MS = 2_000;
    static final long MAX_DEFER_MS = 10_000;
    static final long MIN_INTERVAL_MS = 5_000;

    private PresenceSchedule() {
    }

    /**
     * @param nowMs           Current time.
     * @param firstChangeAtMs When the oldest state that was not sent yet changed.
     * @param lastChangeAtMs  When the newest state changed.
     * @param lastSentAtMs    When the last update was sent, or 0 if none was.
     * @return Milliseconds to wait before the state is sent, 0 to send it now.
     */
    static long delayMs(long nowMs, long firstChangeAtMs, long lastChangeAtMs, long lastSentAtMs) {
        final long settledAt = Math.min(lastChangeAtMs + SETTLE_MS, firstChangeAtMs + MAX_DEFER_MS);
        final long allowedAt = lastSentAtMs + MIN_INTERVAL_MS;
        return Math.max(0, Math.max(settledAt, allowedAt) - nowMs);
    }

    /**
     * @return Milliseconds to wait before an update that is not a playback change, such as one after the
     *         artwork was found or a connection became ready. It only waits for the interval between updates.
     */
    static long intervalDelayMs(long nowMs, long lastSentAtMs) {
        return Math.max(0, lastSentAtMs + MIN_INTERVAL_MS - nowMs);
    }
}
