package io.github.sabopura.violatv.core;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * ViolaTV's own log: what Android's log gets from ViolaTV (each start, each feature that failed, what
 * self-repair stopped), also kept on the device for the last [KEEP] lines, so the viewer can read it in the
 * settings and send it with a report without a computer. A line holds no address's query (where tokens
 * travel) and no chat text: only feature names, error types and where in the code they came from.
 */
public final class Journal {
    static final String FILE = "violatv_journal";
    static final String LINES = "lines";
    static final int KEEP = 60;
    private static final ArrayDeque<String> KEPT = new ArrayDeque<>();
    private static final SimpleDateFormat TIME = new SimpleDateFormat("MM-dd HH:mm:ss", Locale.ROOT);
    private static SharedPreferences store;

    private Journal() {
    }

    /** At the app's start: picks up the lines kept by earlier starts. */
    static synchronized void attach(Context context) {
        store = context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
        KEPT.clear();
        for (String line : store.getString(LINES, "").split("\n")) if (!line.isEmpty()) KEPT.addLast(line);
    }

    static void info(String message) {
        Log.i(Guard.TAG, message);
        keep(message, false);
    }

    static void warn(String message) {
        Log.w(Guard.TAG, message);
        keep(message, false);
    }

    static void error(String message, Throwable error) {
        Log.e(Guard.TAG, message, error);
        keep(message + ": " + summary(error), false);
    }

    /** An uncaught error ends the app: where it happened, kept at once, before the process is gone. */
    static void crash(String thread, Throwable error) {
        keep("crash in " + thread + ": " + summary(error), true);
    }

    /** The kept lines, oldest first. */
    public static synchronized List<String> lines() {
        return new ArrayList<>(KEPT);
    }

    public static synchronized void clear() {
        KEPT.clear();
        if (store != null) store.edit().remove(LINES).apply();
    }

    /** Keeps [message]; [now] writes it before returning, for a process about to end. */
    private static synchronized void keep(String message, boolean now) {
        KEPT.addLast(TIME.format(new Date()) + " " + clean(message));
        while (KEPT.size() > KEEP) KEPT.removeFirst();
        if (store == null) return;
        SharedPreferences.Editor edit = store.edit().putString(LINES, String.join("\n", KEPT));
        if (now) edit.commit();
        else edit.apply();
    }

    /** [error]'s type, message and the first places in its trace: enough to find the code, nothing more. */
    static String summary(Throwable error) {
        StringBuilder text = new StringBuilder(error.getClass().getName());
        if (error.getMessage() != null) text.append(": ").append(error.getMessage());
        StackTraceElement[] trace = error.getStackTrace();
        for (int i = 0; i < Math.min(3, trace.length); i++) text.append(" at ").append(trace[i].getClassName()).append('.')
                .append(trace[i].getMethodName()).append(':').append(trace[i].getLineNumber());
        return text.toString();
    }

    /** One line, without the query of any address in it. */
    static String clean(String text) {
        return text.replace('\n', ' ').replaceAll("(https?://[^\\s?#]+)[?#]\\S*", "$1?…");
    }
}
