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
import java.util.regex.Pattern;

/**
 * ViolaTV's own log: what Android's log gets from ViolaTV (each start, each feature that failed, what
 * self-repair stopped), also kept on the device for the last [KEEP] lines, so the viewer can read it in the
 * settings and send it with a report without a computer. A line holds no address's query (where tokens
 * travel), nothing shaped like a token or an email address, and no chat text: only feature names, error types, the
 * start of their messages and where in the code they came from.
 */
public final class Journal {
    static final String FILE = "violatv_journal";
    static final String LINES = "lines";
    static final int KEEP = 60;
    /** How much of an error's message is kept. */
    static final int MESSAGE = 200;
    private static final Pattern EMAIL = Pattern.compile("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+");
    /** Letters, digits, - and _, 20 or more of them with a digit among them: a token, a key, a hash, a UUID. */
    private static final Pattern TOKEN = Pattern.compile("(?<![\\w-])(?=[\\w-]*\\d)[\\w-]{20,}");
    /** Base64 with its + or / (where the run above would break), 20 or more with a digit: a + or a closing = tells it from a path. */
    private static final Pattern BASE64 = Pattern.compile("(?<![\\w+/=-])(?=[\\w+/]*\\d)(?=[\\w/]*\\+|[\\w+/]*=)[\\w+/]{20,}={0,2}");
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

    public static void error(String message, Throwable error) {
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

    /** [error]'s type and the start of its message, at most [MESSAGE] characters of it, cleaned: what self-repair keeps of an error. */
    static String brief(Throwable error) {
        String type = error.getClass().getName();
        if (error.getMessage() == null) return type;
        // Cleaned before it is cut, so a cut never leaves a piece of a token too short to be told as one.
        String message = clean(error.getMessage());
        return type + ": " + (message.length() <= MESSAGE ? message : message.substring(0, MESSAGE - 1) + "…");
    }

    /** [error]'s type, the start of its message and the first places in its trace: enough to find the code, nothing more. */
    static String summary(Throwable error) {
        StringBuilder text = new StringBuilder(brief(error));
        StackTraceElement[] trace = error.getStackTrace();
        for (int i = 0; i < Math.min(3, trace.length); i++) text.append(" at ").append(trace[i].getClassName()).append('.')
                .append(trace[i].getMethodName()).append(':').append(trace[i].getLineNumber());
        return text.toString();
    }

    /**
     * One line, without the query of any address in it, an email address, or a run of letters and digits as long as a
     * token, a key or an ID (with a digit in it, so the names of error types and code stay).
     */
    static String clean(String text) {
        String line = text.replace('\n', ' ').replaceAll("(https?://[^\\s?#]+)[?#]\\S*", "$1?…");
        line = EMAIL.matcher(line).replaceAll("…@…");
        line = BASE64.matcher(line).replaceAll("…");
        return TOKEN.matcher(line).replaceAll("…");
    }
}
