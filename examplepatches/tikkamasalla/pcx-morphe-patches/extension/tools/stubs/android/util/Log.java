package android.util;

/** Desktop probe only: silent stand-in for the framework's Log. */
public final class Log {
    public static int d(String t, String m) { return 0; }
    public static int w(String t, String m) { return 0; }
    public static int w(String t, String m, Throwable e) { return 0; }
}
