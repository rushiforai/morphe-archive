package app.tweakbox.extension.reddit;

import android.util.Log;

/**
 * Counts rows a loop had to skip so one summary line can be logged after the loop. A corrupt cache
 * can hold thousands of bad rows, and a line per row would flood logcat and slow the scan.
 * Only the number of rows and the kind of the first error are kept: error messages can quote the
 * row, and rows hold message text, names and ids.
 */
final class ChatFailures {
    private int count;
    private String firstKind;

    /** Remembers one skipped row. Cheap enough to call inside a scan of every message. */
    void add(Exception error) {
        if (count++ == 0) firstKind = error == null ? "unknown" : error.getClass().getSimpleName();
    }

    int count() { return count; }

    /** Adds rows another counter already skipped. */
    void add(int rows, String kind) {
        if (rows <= 0) return;
        if (count == 0) firstKind = kind;
        count += rows;
    }

    String kind() { return firstKind; }

    /** The line to log, or null when nothing was skipped. */
    String summary(String what) {
        if (count == 0) return null;
        return what + " (" + count + (count == 1 ? " row, " : " rows, ") + firstKind + ")";
    }

    /** Logs one line for the whole loop. Does nothing when every row was readable. */
    void report(String what) {
        String line = summary(what);
        if (line == null) return;
        try {
            Log.w(ChatSearch.LOG_TAG, line);
        } catch (RuntimeException unavailable) {
            // Plain JUnit has no android.util.Log. A failed log line must never fail the load it describes.
        }
    }

    /** For a single failure outside any loop. */
    static void once(String what, Exception error) {
        ChatFailures one = new ChatFailures();
        one.add(error);
        one.report(what);
    }
}
