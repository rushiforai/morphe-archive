package app.template.extension.adguard;

import android.util.Log;

/**
 * Writes AdGuard's filter update errors to the system log (tag "AdGuardFLM", read with
 * {@code adb logcat -s AdGuardFLM}).
 *
 * AdGuard's filter library reports its own errors to a logging callback the app never sets, and
 * the app drops the per-filter errors (filter id, message, URL, HTTP error) of every update result,
 * so a filter update that only shows "Error" leaves no trace. Both hooks only log: they never throw,
 * never change an argument or a return value, and write no register of the caller.
 */
@SuppressWarnings("unused")
public final class FilterUpdateLog {

    private static final String TAG = "AdGuardFLM";
    /** logcat cuts a line at about 4 KB; longer texts are split. */
    private static final int CHUNK = 3000;
    /** An update result lists every updated filter; stop after this many chunks. */
    private static final int MAX_CHUNKS = 20;

    private FilterUpdateLog() {
    }

    /** Called at the start of FlmLogger.error(message, throwable). */
    public static void error(String message, Throwable error) {
        try {
            Log.e(TAG, String.valueOf(message), error);
        } catch (Throwable ignored) {
            // Logging must never affect the app.
        }
    }

    /** Called at the start of FlmLogger.warn(message). */
    public static void warn(String message) {
        try {
            Log.w(TAG, String.valueOf(message));
        } catch (Throwable ignored) {
            // Logging must never affect the app.
        }
    }

    /** Called at the start of updateFilters: every installed filter is checked. */
    public static void updateStart() {
        try {
            Log.i(TAG, "filter update start: all filters");
        } catch (Throwable ignored) {
            // Logging must never affect the app.
        }
    }

    /** Called at the start of updateFiltersByIds / forceUpdateFiltersByIds with the requested ids. */
    public static void updateStart(java.util.List<?> ids) {
        try {
            Log.i(TAG, "filter update start: ids=" + ids);
        } catch (Throwable ignored) {
            // Logging must never affect the app.
        }
    }

    /**
     * Called with the UpdateResult that FlmAdapterImpl's update methods are about to return. Null
     * means the library call failed (its error went through {@link #error}). The result's toString
     * lists "filters_errors=" only when at least one filter failed, which raises the line to WARN.
     */
    public static void updateResult(Object result) {
        try {
            if (result == null) {
                Log.w(TAG, "filter update: no result (the library call failed)");
                return;
            }
            String text = "filter update: " + result;
            int priority = text.contains("filters_errors=") ? Log.WARN : Log.INFO;
            int chunks = 0;
            for (int start = 0; start < text.length() && chunks < MAX_CHUNKS; start += CHUNK, chunks++) {
                Log.println(priority, TAG, text.substring(start, Math.min(text.length(), start + CHUNK)));
            }
        } catch (Throwable ignored) {
            // Logging must never affect the app.
        }
    }
}
