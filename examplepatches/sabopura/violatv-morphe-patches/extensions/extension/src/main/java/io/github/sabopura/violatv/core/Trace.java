package io.github.sabopura.violatv.core;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * The detailed log, for a problem that throws no error on one phone (a view not found, a hook that never runs):
 * while the viewer has it on, for [SPAN] at most, it keeps on this phone the facts of the device, the first time
 * each feature's switch is read (its hook ran), the notes features leave where a different phone or layout could
 * make them do nothing, each failure's whole trace and a crash's. A line holds no account, channel, chat text or
 * address query. The lines go to a file on one thread of ViolaTV's own; while it is off, a hook pays one read of
 * [active] more and nothing else (goal E3).
 */
public final class Trace {
    static final long SPAN = 30 * 60 * 1000L;
    /** How far the clock may be set back (a network's correction) before the log takes it as set back by hand. */
    static final long SLACK = 60 * 1000L;
    static final String UNTIL = "trace_until";
    static final String NAME = "violatv_trace.txt";
    /** Past this size the file keeps its newest half. */
    static final long MOST = 512 * 1024;
    static final int FRAMES = 20;
    static final int CAUSES = 5;
    /** How long a crash waits for the lines before it to be written. */
    static final long CRASH_WAIT_SECONDS = 2;
    /** Whether the log may be on: read on every switch read, so Settings pays one volatile read while it is off. */
    static volatile boolean active;
    private static volatile long until;
    private static volatile File file;
    private static SharedPreferences store;
    /** The features whose switch was read since the log was on, in this process. */
    private static final boolean[] REACHED = new boolean[Features.COUNT];
    private static final SimpleDateFormat TIME = new SimpleDateFormat("MM-dd HH:mm:ss.SSS", Locale.ROOT);
    private static final ExecutorService WRITER = Executors.newSingleThreadExecutor(work -> {
        Thread thread = new Thread(work, "ViolaTV log");
        thread.setDaemon(true);
        return thread;
    });

    private Trace() {
    }

    /**
     * Whether the log is on now; once its time is over, it turns itself off. Well more than [SPAN] left means the clock was
     * set back since it was turned on: it ends too, so it never records for longer than it said (QA 1.1.0, R1b-3: a
     * clock set back a day kept it on for a day and a half).
     */
    public static boolean on() {
        if (!active) return false;
        long left = until - System.currentTimeMillis();
        if (left > 0 && left <= SPAN + SLACK) return true;
        end();
        return false;
    }

    /** The log's whole minutes left, rounded up; 0 while it is off. */
    public static int minutesLeft() {
        return on() ? (int) ((until - System.currentTimeMillis() + 59_999) / 60_000) : 0;
    }

    /** Turns the log on for [SPAN], from the settings, and writes the device's facts first. */
    public static void start(Context context) {
        set(context, System.currentTimeMillis() + SPAN);
        write(line("detailed log on for 30 minutes; " + facts(context)));
    }

    /** Turns the log off, from the settings; its lines stay until they are cleared. */
    public static void stop(Context context) {
        if (on()) write(line("detailed log off"));
        set(context, 0);
    }

    /** At the app's start, next to Journal's: carries on a log turned on before, with this start's facts. */
    static void attach(Context context) {
        synchronized (Trace.class) {
            store = context.getSharedPreferences(Journal.FILE, Context.MODE_PRIVATE);
            until = store.getLong(UNTIL, 0);
            active = until > 0;
        }
        if (on()) write(line("started; " + facts(context)));
    }

    private static synchronized void set(Context context, long value) {
        store = context.getSharedPreferences(Journal.FILE, Context.MODE_PRIVATE);
        store.edit().putLong(UNTIL, value).apply();
        until = value;
        active = value > 0;
    }

    private static synchronized void end() {
        active = false;
        until = 0;
        if (store != null) store.edit().remove(UNTIL).apply();
    }

    /** Notes [message] of [feature] while the log is on: what it found or did, never what a viewer wrote or watches. */
    public static void note(int feature, String message) {
        if (on()) write(line(Features.KEYS[feature] + " " + Journal.clean(String.valueOf(message))));
    }

    /** From Settings, while the log may be on: the first read of [feature]'s switch in this process says its code ran. */
    static void reached(int feature, boolean enabled) {
        if (REACHED[feature] || !on()) return;
        REACHED[feature] = true;
        note(feature, enabled ? "reached (on)" : "reached (off)");
    }

    /** From Guard: [feature] failed; the whole trace of [error]. */
    static void failed(int feature, Throwable error) {
        if (on()) write(line(Features.KEYS[feature] + " failed: " + stack(error)));
    }

    /**
     * From the app's handler of uncaught errors: written before this returns, as the process is about to end, after
     * the lines on their way (so the crash comes last); straight away when the writer is stuck.
     */
    static void crash(Thread thread, Throwable error) {
        File target = file();
        if (!on() || target == null) return;
        String text = line("crash in " + thread.getName() + ": " + stack(error));
        Future<?> written = WRITER.submit(() -> append(target, text));
        try {
            written.get(CRASH_WAIT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException | ExecutionException | TimeoutException stuck) {
            written.cancel(false);
            append(target, text);
        }
    }

    /** [error]'s type, message, first [FRAMES] places and those of its causes, a line each. */
    static String stack(Throwable error) {
        StringBuilder text = new StringBuilder();
        Throwable at = error;
        for (int depth = 0; at != null && depth < CAUSES; depth++, at = at.getCause()) {
            if (depth > 0) text.append("\n  caused by: ");
            text.append(at.getClass().getName());
            if (at.getMessage() != null) text.append(": ").append(Journal.clean(at.getMessage()));
            StackTraceElement[] trace = at.getStackTrace();
            for (int i = 0; i < Math.min(FRAMES, trace.length); i++) text.append("\n    at ").append(trace[i]);
        }
        return text.toString();
    }

    /** The phone, its screen and the app, as a line of the log says them. */
    static String facts(Context context) {
        Configuration configuration = context.getResources().getConfiguration();
        return Report.device(context) + ", " + (configuration.orientation == Configuration.ORIENTATION_LANDSCAPE ? "landscape" : "portrait")
                + "; app " + context.getPackageName() + " " + version(context) + "; language " + Locale.getDefault().toLanguageTag();
    }

    private static String version(Context context) {
        try {
            return context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
        } catch (Exception unknown) {
            return "?";
        }
    }

    private static synchronized String line(String text) {
        return TIME.format(new Date()) + " " + text;
    }

    /** The log's lines, oldest first, once those on their way are written; none while there is no file. */
    public static List<String> lines() {
        File target = file();
        if (target == null) return new ArrayList<>();
        try {
            return WRITER.submit(() -> target.exists() ? Files.readAllLines(target.toPath(), StandardCharsets.UTF_8) : new ArrayList<String>()).get();
        } catch (InterruptedException | ExecutionException unreadable) {
            return new ArrayList<>();
        }
    }

    /** Deletes the log's lines; a log that is on carries on in a new file. */
    public static void clear() {
        File target = file();
        if (target != null) WRITER.execute(target::delete);
    }

    private static void write(String text) {
        File target = file();
        if (target != null) WRITER.execute(() -> append(target, text));
    }

    /** The log's file in the app's own folder, or null before the app's start hands over a context. */
    private static File file() {
        File known = file;
        if (known == null) {
            Context context = App.context();
            File folder = context == null ? null : context.getFilesDir();
            if (folder != null) file = known = new File(folder, NAME);
        }
        return known;
    }

    /** Adds [text] to [target]; past [MOST], only its newest half stays. A file that can't be written loses the line. */
    static void append(File target, String text) {
        try {
            try (FileOutputStream out = new FileOutputStream(target, true)) {
                out.write((text + "\n").getBytes(StandardCharsets.UTF_8));
            }
            if (target.length() > MOST) trim(target);
        } catch (IOException | RuntimeException unwritable) {
            Log.w(Guard.TAG, "the detailed log could not be written: " + unwritable);
        }
    }

    /** Keeps the newest half of [target], from the start of a line. */
    static void trim(File target) throws IOException {
        byte[] all = Files.readAllBytes(target.toPath());
        int from = (int) (all.length - MOST / 2);
        while (from < all.length && all[from - 1] != '\n') from++;
        try (FileOutputStream out = new FileOutputStream(target)) {
            out.write(all, from, all.length - from);
        }
    }
}
