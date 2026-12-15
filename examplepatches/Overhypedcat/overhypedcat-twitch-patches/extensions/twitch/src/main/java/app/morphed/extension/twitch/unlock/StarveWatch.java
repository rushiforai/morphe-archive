package app.morphed.extension.twitch.unlock;

import java.util.ArrayDeque;

/**
 * Whether the unlocked stream keeps running out of video: the VPN server it comes through is too slow for its
 * quality (a slow free server froze a 1440p stream that played fine without the VPN). Only the time the player waits
 * for data while it should be playing counts: not its start (it hasn't played yet in this load), not a pause of the
 * viewer's (the player isn't buffering then), not an ad break (what was counted is dropped).
 */
final class StarveWatch {
    static final long WINDOW_MS = 30_000; // the stretch the waiting is added up over
    static final long STARVED_MS = 5_000; // this much waiting in it is too slow (a slow server ~6 s in 15 s, a good one
    // under 1 s at a time, minutes apart)
    static final long LONGEST_STEP_MS = 1_000; // a gap between two looks counts this much at most (a late timer, a sleep)

    private Object load; // the player and the stream it loaded: a new one starts afresh
    private boolean started; // the player played in this load (before that, waiting is its start)
    private long last = Long.MIN_VALUE;
    private final ArrayDeque<long[]> waits = new ArrayDeque<>(); // {at, ms}

    /** Nothing to watch (no unlocked stream on screen): the next look starts afresh. */
    void reset() {
        load = null;
        started = false;
        last = Long.MIN_VALUE;
        waits.clear();
    }

    /**
     * A look at the player now. Returns the waiting in the window once it reaches STARVED_MS (then counted afresh),
     * else 0.
     */
    long sample(Object load, boolean playing, boolean buffering, boolean inBreak, long now) {
        if (load == null || !load.equals(this.load)) {
            reset();
            this.load = load;
        }
        long step = last == Long.MIN_VALUE ? 0 : Math.max(0, Math.min(now - last, LONGEST_STEP_MS));
        last = now;
        if (load == null) return 0;
        if (inBreak) {
            waits.clear();
            return 0;
        }
        if (playing) started = true;
        if (started && buffering && step > 0) waits.add(new long[]{now, step});
        while (!waits.isEmpty() && waits.peekFirst()[0] <= now - WINDOW_MS) waits.pollFirst();
        long starved = 0;
        for (long[] wait : waits) starved += wait[1];
        if (starved < STARVED_MS) return 0;
        waits.clear();
        return starved;
    }
}
