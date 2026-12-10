package app.morphed.extension.twitch.adblock;

/**
 * The count shown on the black cover while the stream waits on an ad cut out, or while an ad no copy could replace
 * plays: the time to the ad's end, by the clock (a played ad's told end already takes in how far behind the picture is). Each poll tells how much
 * ad is left; a new count within a segment or so of the running one is the playlist's own unevenness, not news, and
 * the running one goes on so the time counts down evenly; a real change (a break's next ad) is taken. A longer one is
 * taken sooner: the count mustn't end before the ad.
 */
public final class AdCountdown {
    /** A new count up to this much shorter, or up to LONGER_MS longer, than the running one leaves it running. */
    static final long EVEN_MS = 3_000;
    static final long LONGER_MS = 1_000;
    public static final String WHY = "Twitch put an ad into the stream here. Twitch Morphed cut it out, but Twitch "
            + "has no ad-free copy of the stream to show in its place right now, so the stream waits until the ad is over.";
    /** Why, while an ad no copy could replace plays under the cover. */
    public static final String PLAYS_WHY = "Twitch put an ad into the stream here and has no ad-free copy of the stream "
            + "to show in its place, so the ad plays under this cover with its sound off until it is over.";

    private static final long NONE = Long.MIN_VALUE;
    private long endsAt = NONE; // (clock ms) when the ad ends, or NONE: not told

    /** A poll's count: adLeftMs of ad left now (Long.MIN_VALUE: not given; a running count is kept then). */
    public synchronized void told(long adLeftMs, long now) {
        if (adLeftMs == Long.MIN_VALUE) return;
        long fresh = now + adLeftMs;
        if (endsAt != NONE) {
            long apart = fresh - endsAt;
            if (apart > -EVEN_MS && apart < LONGER_MS) return;
        }
        endsAt = fresh;
    }

    /** Forgets the count: the cover is off. */
    public synchronized void clear() {
        endsAt = NONE;
    }

    /** "Ad ends in 0:32"; past its count, that it waits for the stream; its end not told, that it waits for it. */
    public synchronized String text(long now) {
        if (endsAt == NONE) return "Waiting for the ad to end";
        long left = endsAt - now;
        if (left <= 0) return "Ad over, waiting for the stream";
        long seconds = Math.max(1, (left + 999) / 1000);
        return "Ad ends in " + seconds / 60 + ":" + (seconds % 60 < 10 ? "0" : "") + seconds % 60;
    }

    /** Ms until the text changes by itself (the next second), or -1: it doesn't. */
    public synchronized long nextTick(long now) {
        if (endsAt == NONE || endsAt <= now) return -1;
        long into = (endsAt - now) % 1000;
        return (into == 0 ? 1000 : into) + 5;
    }
}
