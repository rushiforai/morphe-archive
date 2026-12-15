package app.morphed.extension.twitch.adblock;

/**
 * The count on the label while the stream holds on an ad cut out: the time to the ad's end, by the clock. Once it
 * runs it only ever goes down, second by second: each poll tells how much ad is left, and a new count only takes over
 * when it is more than a segment's unevenness shorter (a real correction); a longer one never does. Past its end with
 * the ad still on, it says so as a state, not a number.
 */
public final class AdCountdown {
    /** A new count up to this much shorter than the running one is the playlist's unevenness: the running one goes on. */
    static final long EVEN_MS = 3_000;

    private static final long NONE = Long.MIN_VALUE;
    private long endsAt = NONE; // (clock ms) when the ad ends, or NONE: not told

    /** A poll's count: adLeftMs of ad left now (Long.MIN_VALUE: not given; a running count is kept then). */
    public synchronized void told(long adLeftMs, long now) {
        if (adLeftMs == Long.MIN_VALUE) return;
        long fresh = now + adLeftMs;
        if (endsAt == NONE || fresh < endsAt - EVEN_MS && endsAt > now) endsAt = fresh;
    }

    /** Forgets the count: the stream plays again. */
    public synchronized void clear() {
        endsAt = NONE;
    }

    /** "ad ends in 0:32"; past its count, that the stream comes back after it; its end not told, that it waits. */
    public synchronized String text(long now) {
        if (endsAt == NONE) return "waiting for the ad to end";
        long left = endsAt - now;
        if (left <= 0) return "ad ending, the stream is coming back";
        long seconds = Math.max(1, (left + 999) / 1000);
        return "ad ends in " + seconds / 60 + ":" + (seconds % 60 < 10 ? "0" : "") + seconds % 60;
    }

    /** Ms until the text changes by itself (the next second), or -1: it doesn't. */
    public synchronized long nextTick(long now) {
        if (endsAt == NONE || endsAt <= now) return -1;
        long into = (endsAt - now) % 1000;
        return (into == 0 ? 1000 : into) + 5;
    }
}
