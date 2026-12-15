package android.os;

/** Desktop probe only. */
public final class SystemClock {
    public static long elapsedRealtime() { return System.nanoTime() / 1000000; }
}
