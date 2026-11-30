package android.util;

/**
 * JVM test double of android.util.Log (the SDK's android.jar only has stubs that throw).
 * Lines are kept in {@link #lines} so tests can check what was logged; set HTC_TEST_LOG=1 to print them.
 */
public final class Log {
    public static final java.util.List<String> lines =
            java.util.Collections.synchronizedList(new java.util.ArrayList<>());
    private static final boolean PRINT = System.getenv("HTC_TEST_LOG") != null;

    private Log() {
    }

    private static int add(String level, String tag, String msg, Throwable t) {
        String line = level + "/" + tag + ": " + msg + (t == null ? "" : " " + t);
        lines.add(line);
        if (PRINT) System.out.println("  log " + line);
        return 0;
    }

    public static int v(String tag, String msg) { return add("V", tag, msg, null); }
    public static int d(String tag, String msg) { return add("D", tag, msg, null); }
    public static int i(String tag, String msg) { return add("I", tag, msg, null); }
    public static int w(String tag, String msg) { return add("W", tag, msg, null); }
    public static int e(String tag, String msg) { return add("E", tag, msg, null); }
    public static int v(String tag, String msg, Throwable t) { return add("V", tag, msg, t); }
    public static int d(String tag, String msg, Throwable t) { return add("D", tag, msg, t); }
    public static int i(String tag, String msg, Throwable t) { return add("I", tag, msg, t); }
    public static int w(String tag, String msg, Throwable t) { return add("W", tag, msg, t); }
    public static int e(String tag, String msg, Throwable t) { return add("E", tag, msg, t); }
    public static int w(String tag, Throwable t) { return add("W", tag, "", t); }
}
