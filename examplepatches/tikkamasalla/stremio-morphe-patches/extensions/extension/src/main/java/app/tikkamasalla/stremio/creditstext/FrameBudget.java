package app.tikkamasalla.stremio.creditstext;

import app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard;

/**
 * Wall-clock cap for one frame attempt (container lookup, ranged read, decode). The cap is
 * enforced through the guard the range source polls before every request and between socket
 * reads: once the attempt is over its time the guard reports cancelled and the walk ends with
 * a CANCELLED failure. Time the guard spends paused (the viewer's buffering) is not counted.
 * Pure: the clock is injected so tests run on a fake one.
 */
final class FrameBudget {
    /** No frame attempt may cost more than this (log: lookups walked 17 s per miss). */
    static final long CAP_MS = 4000L;

    interface Clock {
        long nanoTime();
    }

    static final Clock SYSTEM = new Clock() {
        @Override
        public long nanoTime() {
            return System.nanoTime();
        }
    };

    private final Clock clock;
    private final long capNs;
    private boolean armed;
    private long deadlineNs;
    private long pausedSinceNs = -1;

    FrameBudget(Clock clock, long capMs) {
        this.clock = clock;
        this.capNs = capMs * 1000000L;
    }

    void arm() {
        armed = true;
        pausedSinceNs = -1;
        deadlineNs = clock.nanoTime() + capNs;
    }

    void disarm() {
        armed = false;
        pausedSinceNs = -1;
    }

    boolean armed() {
        return armed;
    }

    boolean expired() {
        return armed && pausedSinceNs < 0 && clock.nanoTime() >= deadlineNs;
    }

    /** Milliseconds left for this attempt, or {@code otherwise} when no attempt is armed. */
    long remainingMs(long otherwise) {
        if (!armed) {
            return otherwise;
        }
        return Math.max(0L, (deadlineNs - clock.nanoTime()) / 1000000L);
    }

    /** The guard to hand to the range source: the real guard plus this cap. */
    PlaybackGuard wrap(final PlaybackGuard real) {
        return new PlaybackGuard() {
            @Override
            public boolean shouldPause() {
                boolean pause = real.shouldPause();
                if (armed) {
                    long now = clock.nanoTime();
                    if (pause) {
                        if (pausedSinceNs < 0) {
                            pausedSinceNs = now;
                        }
                    } else if (pausedSinceNs >= 0) {
                        deadlineNs += now - pausedSinceNs;
                        pausedSinceNs = -1;
                    }
                }
                return pause;
            }

            @Override
            public boolean isCancelled() {
                return real.isCancelled() || expired();
            }
        };
    }
}
