package app.morphe.extension.chmate;

/** Mirrors the 191/226 native timer: deadlines follow completion time,
 * and do not wait for the list to reach its bottom. */
public final class LegacyAutoReloadTiming {
    private final long minimum;
    private final boolean bottomOnly;
    private long interval, deadline = -1, lastCompletion = -1;
    private int emptyUpdates;
    private boolean loading;
    private long previousCompletion, previousInterval;
    private int previousEmpty;

    public LegacyAutoReloadTiming(long minimumMillis) { this(minimumMillis, false); }
    public LegacyAutoReloadTiming(long minimumMillis, boolean bottomOnly) {
        this.bottomOnly = bottomOnly;
        minimum = Math.max(10_000L, Math.min(1_800_000L, minimumMillis));
        interval = minimum;
    }

    public void start(long now, long lastCompleted) {
        if (bottomOnly) return;
        long previous = lastCompleted > 0 && lastCompleted <= now ? lastCompleted : now;
        // Native timers reset the adaptive sample when enabled. Their next
        // deadline still uses the most recent completed load.
        lastCompletion = -1;
        deadline = previous + interval;
    }
    public boolean due(long now) { return !loading && deadline >= 0 && now >= deadline; }
    public void loading() { loading = true; deadline = -1; }
    public boolean isLoading() { return loading; }
    public void reading() { if (bottomOnly) deadline = -1; }
    public void bottom(long now) { if (bottomOnly && !loading && deadline < 0) deadline = now + interval; }

    public void completed(boolean hasNew, long now) {
        previousCompletion = lastCompletion;
        previousInterval = interval;
        previousEmpty = emptyUpdates;
        applyCompletion(hasNew, now);
    }

    // The native response list can be published after the result event.
    public void correctLastCompletion() {
        if (lastCompletion < 0) return;
        long now = lastCompletion;
        lastCompletion = previousCompletion;
        interval = previousInterval;
        emptyUpdates = previousEmpty;
        applyCompletion(true, now);
    }

    private void applyCompletion(boolean hasNew, long now) {
        loading = false;
        if (bottomOnly) {
            if (hasNew) { emptyUpdates = 0; interval = minimum; }
            else if (++emptyUpdates > 1) interval = Math.min(1_800_000L, interval * 130 / 100);
            deadline = -1;
            lastCompletion = now;
            return;
        }
        if (hasNew) {
            if (emptyUpdates == 0 && lastCompletion >= 0)
                interval = (lastCompletion - now) * 70 / 100;
            emptyUpdates = 0;
        } else if (++emptyUpdates > 1) {
            interval = interval * 130 / 100;
        }
        interval = Math.max(minimum, Math.min(1_800_000L, interval));
        lastCompletion = now;
        deadline = now + interval;
    }

    public long intervalMillis() { return interval; }

    /** Kotlin Duration stores either nanoseconds or milliseconds with a unit tag. */
    public static long durationMillis(long encoded) {
        long value = encoded >> 1;
        return (encoded & 1L) == 0 ? value / 1_000_000L : value;
    }
}
