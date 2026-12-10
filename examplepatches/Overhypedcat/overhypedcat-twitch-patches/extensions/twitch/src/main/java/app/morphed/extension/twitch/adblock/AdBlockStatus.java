package app.morphed.extension.twitch.adblock;

import java.util.concurrent.CopyOnWriteArrayList;

/**
 * What the ad blocker is doing for the stream being watched, and the latest problem it hit with it, for the line
 * under its switch in the player's Options (as song removal's). A new stream starts it afresh: an old stream's
 * problem isn't this one's.
 */
public final class AdBlockStatus {
    /** One state; activity or problem may be null (nothing to say). */
    public static final class Status {
        /** What it's doing now, in a few words. */
        public final String activity;
        /** The latest problem's few words (its heading and code), or null. */
        public final String problem;
        /** The problem's whole reason, to report, or null. */
        public final String problemDetail;

        Status(String activity, String problem, String problemDetail) {
            this.activity = activity;
            this.problem = problem;
            this.problemDetail = problemDetail;
        }

        /** The line's words: the problem when there is one (it matters more), else what it's doing. */
        public String line() {
            return problem != null ? problem : activity;
        }
    }

    public interface Listener {
        /** Called on the thread that changed it: a listener showing it moves to the main thread itself. */
        void changed(Status status);
    }

    static final String WATCHING = "No ads so far";
    static final String CUTTING = "Waiting for ad-free feed (the ad is cut out)";
    static final String CLIENT_AD = "Stopped an ad the app plays itself";
    static final String BREAK_OVER = "Ad break over";
    static final String PLAYING_AGAIN = "The ad is past, the stream plays again";
    static final String AD_PLAYS = "No ad-free stream, the ad plays covered with its sound off";

    private static final CopyOnWriteArrayList<Listener> LISTENERS = new CopyOnWriteArrayList<>();
    private static volatile Status status = new Status(null, null, null);

    /** Where the count of ad breaks blocked is kept across launches. */
    public interface Store {
        long load();

        void save(long count);
    }

    private static volatile Store store;
    private static long blocked = -1; // ad breaks blocked since install (-1: not read yet)
    private static long unsaved; // counted before the saved count could be read: added to it once read
    private static long clientCountedAt = Long.MIN_VALUE / 2;
    private static boolean breakOn; // a stitched break being blocked now (counted when it ends)
    private static boolean breakCounted; // it was counted already: as the app's own ad, just before it
    /** Ads the app plays itself, refused within this of the last one counted: the same break (its retries). */
    static final long CLIENT_SAME_BREAK_MS = 60_000;
    /** The time in ms (a test sets its own). */
    static java.util.function.LongSupplier clock = () -> System.nanoTime() / 1_000_000;

    /** The store the count is kept in (set once the app can be read). */
    public static void keepCountIn(Store where) {
        store = where;
    }

    /** Ad breaks blocked since install (stitched breaks and ads the app plays itself), or 0 unknown. */
    public static synchronized long breaksBlocked() {
        if (blocked < 0) {
            Store where = store;
            if (where == null) return unsaved;
            try {
                blocked = Math.max(0, where.load()) + unsaved; // (load throws while it can't be read)
                unsaved = 0;
            } catch (Throwable t) {
                return unsaved;
            }
        }
        return blocked;
    }

    /** The count's words for the Options: "142 ad breaks blocked", null before the first. */
    public static String breaksLine() {
        long count = breaksBlocked();
        return count <= 0 ? null : count + (count == 1 ? " ad break" : " ad breaks") + " blocked since install";
    }

    private static synchronized void countBreak() {
        breaksBlocked();
        if (blocked < 0) { // (the saved count not readable yet: never written over with this one)
            unsaved++;
            return;
        }
        long count = ++blocked;
        Store where = store;
        if (where == null) return;
        try {
            where.save(count);
        } catch (Throwable ignored) {
            // (kept in memory: saved with the next one)
        }
    }

    private AdBlockStatus() {
    }

    public static Status status() {
        return status;
    }

    public static void addListener(Listener listener) {
        LISTENERS.add(listener);
    }

    public static void removeListener(Listener listener) {
        LISTENERS.remove(listener);
    }

    /** A stream to watch was opened: nothing blocked in it yet, no problem of its own yet. */
    public static void watching() {
        synchronized (AdBlockStatus.class) {
            breakOn = false; // (a break left unfinished on the stream before: not this one's)
            breakCounted = false;
        }
        publish(new Status(WATCHING, null, null));
    }

    /** An ad in the stream is being blocked: replaced by an ad-free stream at this quality, or cut out (null). */
    public static void blocking(String quality) {
        synchronized (AdBlockStatus.class) {
            if (!breakOn) { // (the same break as an app's own ad just counted: one break, counted once)
                breakOn = true;
                breakCounted = clock.getAsLong() - clientCountedAt < CLIENT_SAME_BREAK_MS;
            }
        }
        String activity = quality == null ? CUTTING : "Blocking an ad, " + quality + " meanwhile";
        Status now = status;
        if (activity.equals(now.activity)) return; // (every poll of the break says it again)
        publish(new Status(activity, now.problem, now.problemDetail));
    }

    /** No ad-free copy: the ad plays, covered (this break isn't counted as blocked). */
    public static void adPlays() {
        synchronized (AdBlockStatus.class) {
            breakOn = true;
            breakCounted = true; // (counted only as blocked: it played)
        }
        Status now = status;
        if (AD_PLAYS.equals(now.activity)) return;
        publish(new Status(AD_PLAYS, now.problem, now.problemDetail));
    }

    /** Inside a break, the stream moves again past the ad cut out (the break ends with its segments gone). */
    public static void playingAgain() {
        Status now = status;
        if (PLAYING_AGAIN.equals(now.activity)) return;
        publish(new Status(PLAYING_AGAIN, now.problem, now.problemDetail));
    }

    public static void breakOver() {
        synchronized (AdBlockStatus.class) {
            breakOn = false;
            if (!breakCounted) countBreak();
            breakCounted = false;
        }
        Status now = status;
        publish(new Status(BREAK_OVER, now.problem, now.problemDetail));
    }

    /** Whether a stitched break is being blocked now (it is counted when it ends). */
    private static synchronized boolean inBreak() {
        return breakOn;
    }

    /** An ad the app plays itself was stopped. */
    public static void clientAdBlocked() {
        synchronized (AdBlockStatus.class) {
            long now = clock.getAsLong();
            // (one break's ad asks come again and again: counted once; inside a stitched break, that one counts)
            if (now - clientCountedAt >= CLIENT_SAME_BREAK_MS && !inBreak()) {
                clientCountedAt = now;
                countBreak();
            }
        }
        Status now = status;
        publish(new Status(CLIENT_AD, now.problem, now.problemDetail));
    }

    /** A problem: shown until the next stream (or a newer problem). */
    public static void problem(Problem problem, String detail) {
        String words = problem.heading + " (" + problem.code + ")";
        String whole = problem.description + (detail == null || detail.isEmpty() ? "" : ": " + detail);
        publish(new Status(status.activity, words, whole));
    }

    /** Forgets everything; for tests. */
    static void reset() {
        status = new Status(null, null, null);
        store = null;
        blocked = -1;
        unsaved = 0;
        clientCountedAt = Long.MIN_VALUE / 2;
        breakOn = false;
        breakCounted = false;
    }

    private static void publish(Status next) {
        status = next;
        for (Listener listener : LISTENERS) {
            try {
                listener.changed(next);
            } catch (Throwable ignored) {
                // (a listener's fault must not reach the playlist being handled; it shows its own failure)
            }
        }
    }
}
