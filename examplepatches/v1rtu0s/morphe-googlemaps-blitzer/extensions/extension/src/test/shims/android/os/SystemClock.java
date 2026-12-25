package android.os;

/**
 * Deterministic JVM fake clock backing android.os.SystemClock for Blitzer unit & integration tests.
 */
public final class SystemClock {
    private static final long INITIAL_NOW_MS = 1_000_000L;
    private static volatile long nowMs = INITIAL_NOW_MS;

    private SystemClock() {}

    public static long elapsedRealtime() {
        return nowMs;
    }

    public static long elapsedRealtimeNanos() {
        return nowMs * 1_000_000L;
    }

    public static long uptimeMillis() {
        return nowMs;
    }

    public static long currentThreadTimeMillis() {
        return nowMs;
    }

    public static void sleep(long ms) {
        nowMs += Math.max(0L, ms);
    }

    public static void setTestNowMs(long ms) {
        nowMs = ms;
    }

    public static void advanceTestMs(long deltaMs) {
        nowMs += Math.max(0L, deltaMs);
    }

    public static void resetTestClock() {
        nowMs = INITIAL_NOW_MS;
    }
}
