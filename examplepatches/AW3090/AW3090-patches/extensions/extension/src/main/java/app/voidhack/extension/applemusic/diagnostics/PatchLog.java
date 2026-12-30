package app.voidhack.extension.applemusic.diagnostics;

import android.util.Log;

public final class PatchLog {
    private PatchLog() {}

    public static int v(String tag, String message) { return v(tag, message, null); }
    public static int d(String tag, String message) { return d(tag, message, null); }
    public static int i(String tag, String message) { return i(tag, message, null); }
    public static int w(String tag, String message) { return w(tag, message, null); }
    public static int w(String tag, Throwable error) { return w(tag, "", error); }
    public static int e(String tag, String message) { return e(tag, message, null); }

    public static int v(String tag, String message, Throwable error) { return log(Log.VERBOSE, 'V', tag, message, error); }
    public static int d(String tag, String message, Throwable error) { return log(Log.DEBUG, 'D', tag, message, error); }
    public static int i(String tag, String message, Throwable error) { return log(Log.INFO, 'I', tag, message, error); }
    public static int w(String tag, String message, Throwable error) { return log(Log.WARN, 'W', tag, message, error); }
    public static int e(String tag, String message, Throwable error) { return log(Log.ERROR, 'E', tag, message, error); }

    private static int log(int priority, char level, String tag, String message, Throwable error) {
        try {
            String safe = LogSanitizer.sanitizeText(message);
            if (error != null) safe += "\n" + LogSanitizer.formatThrowable(error);
            int result = Log.println(priority, tag, safe);
            DiagnosticsStore store = PatchDiagnostics.store;
            boolean debug = PatchDiagnostics.debugEnabled();
            if (store != null && (debug || priority >= Log.WARN)) store.log(level, tag, safe, debug);
            return result;
        } catch (Throwable ignored) {
            return 0;
        }
    }
}
