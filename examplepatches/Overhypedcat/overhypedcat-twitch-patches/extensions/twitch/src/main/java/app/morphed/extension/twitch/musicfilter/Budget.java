package app.morphed.extension.twitch.musicfilter;

/**
 * How many Shazam requests may go out now: SIZE at once, one more every EVERY_S seconds. Shazam's own limit,
 * measured: 2 at once, then about 3.5 a minute; a refusal costs a minute and more, so all requests share one budget
 * just under it.
 */
public final class Budget {
    public static final int SIZE = 2;
    public static final double EVERY_S = 20;

    private final Clock clock;
    private final double size, every;
    private double base; // the requests there when it last changed (at)
    private double at;

    public Budget(Clock clock) {
        this(clock, SIZE, EVERY_S);
    }

    Budget(Clock clock, double size, double every) {
        this.clock = clock;
        this.size = size;
        this.every = every;
        base = size;
        at = clock.seconds();
    }

    /**
     * The requests there now: what there was when it last changed, refilled since. (Worked out from that each time,
     * never added up a little at each look: those additions' rounding put the clips off.)
     */
    synchronized double left() {
        return Math.min(size, base + Math.max(0.0, clock.seconds() - at) / every);
    }

    /** Seconds until a request may go out (0: now). */
    public synchronized double waitSeconds() {
        return waitSeconds(1);
    }

    /** Seconds until need requests are there (one to send, need - 1 left after it; at most SIZE); 0: now. */
    public synchronized double waitSeconds(int need) {
        double left = left();
        need = (int) Math.min(need, size);
        return left >= need - 1e-6 ? 0.0 : (need - left) * every; // (a hair short is rounding)
    }

    public synchronized void take() {
        base = left() - 1;
        at = clock.seconds();
    }
}
