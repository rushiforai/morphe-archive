package android.util;

public class Log {
    public static final int VERBOSE = 2;

    public static boolean isLoggable(String tag, int level) {
        return false;
    }

    public static int v(String tag, String s) {
        return 0;
    }

    public static int d(String tag, String s) {
        return 0;
    }

    public static int i(String tag, String s) {
        return 0;
    }

    public static int w(String tag, String s) {
        return 0;
    }

    public static int w(String tag, String s, Throwable t) {
        return 0;
    }

    public static int e(String tag, String s, Throwable t) {
        return 0;
    }
}
