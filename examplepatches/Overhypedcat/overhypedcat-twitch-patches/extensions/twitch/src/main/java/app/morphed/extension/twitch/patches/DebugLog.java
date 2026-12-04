package app.morphed.extension.twitch.patches;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Toast;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import app.morphed.extension.twitch.adblock.RequestStats;

/**
 * Debug mode's log: written to a text file in Downloads and shown live in the log window while it is on.
 * Nothing is collected while it is off.
 */
public final class DebugLog {
    private static final String TAG = "TwitchMorphed";
    private static final String PREFERENCES = "twitch_morphed";
    private static final String KEY_ENABLED = "detailed_log";
    private static final long HEARTBEAT_SECONDS = 10;
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS", Locale.US);

    private static final ExecutorService IO = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "TwitchMorphed-log");
        thread.setDaemon(true);
        return thread;
    });
    private static final ScheduledExecutorService HEARTBEAT = Executors.newSingleThreadScheduledExecutor(runnable -> {
        Thread thread = new Thread(runnable, "TwitchMorphed-heartbeat");
        thread.setDaemon(true);
        return thread;
    });

    /** The open log file, or null while logging is off. */
    private static volatile Writer writer;
    private static volatile String fileName;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static ScheduledFuture<?> heartbeat;
    /** The file a flush is on its way for, or null; only touched on the IO thread. */
    private static Writer flushTarget;
    private static boolean checkedOnStart;
    /** Whether crashes are caught for the log; once per process, while any log has run. */
    private static boolean crashesHooked;

    private DebugLog() {
    }

    /** Gets each line as it's written (the live log window). */
    public interface LineListener {
        void line(String line);
    }

    private static final int KEEP_LINES = 400;
    private static final ArrayDeque<String> RECENT = new ArrayDeque<>();
    private static final CopyOnWriteArrayList<LineListener> LISTENERS = new CopyOnWriteArrayList<>();

    public static boolean isOn() {
        return writer != null;
    }

    /** The latest lines, oldest first. */
    public static java.util.List<String> recent() {
        synchronized (RECENT) {
            return new java.util.ArrayList<>(RECENT);
        }
    }

    public static void addListener(LineListener listener) {
        LISTENERS.add(listener);
    }

    public static void removeListener(LineListener listener) {
        LISTENERS.remove(listener);
    }

    /**
     * At the app's start: Debug mode ends with the app (swiped away, stopped by Android to free memory, the phone
     * restarted), so a switch left on is turned off rather than logging again on its own, and the user is told.
     * The app only in the background, still running, keeps logging.
     */
    public static void offAtStart() {
        offAtStart(AdBreakIndicator.currentApplication());
    }

    /** As offAtStart(), with the app's context; checked once, as soon as there is a context to check with. */
    public static synchronized void offAtStart(Context context) {
        if (checkedOnStart || context == null) return;
        checkedOnStart = true;
        // Only the app's own process: another of its processes starting doesn't mean the app was closed
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
                && !context.getPackageName().equals(android.app.Application.getProcessName())) return;
        if (endLeftOver(preferences(context))) tell(LEFT_OVER);
    }

    static final String LEFT_OVER = "Debug mode is off: the app was closed since it was switched on";

    /** Turns a switch left on by the app's last run off; whether there was one. */
    static boolean endLeftOver(SharedPreferences preferences) {
        if (!preferences.getBoolean(KEY_ENABLED, false)) return false;
        preferences.edit().putBoolean(KEY_ENABLED, false).apply();
        return true;
    }

    public static boolean isEnabled(Context context) {
        return preferences(context).getBoolean(KEY_ENABLED, false);
    }

    /** Returns the log file name when turned on, or the name of the finished file when turned off. */
    public static synchronized String setEnabled(Context context, boolean enabled) {
        checkedOnStart = true;
        preferences(context).edit().putBoolean(KEY_ENABLED, enabled).apply();
        String name = fileName;
        if (enabled) {
            if (writer == null) start(context);
            return fileName;
        }
        stop();
        return name;
    }

    public static void log(String message) {
        // The line goes to the file open now; tasks run in order, so it lands before that file's close.
        Writer target = writer;
        if (target == null) return;
        String time = timestamp();
        String line = time + " [" + Thread.currentThread().getName() + "] " + message + "\n";
        IO.execute(() -> write(target, line));
        String shown = time + " " + message;
        synchronized (RECENT) {
            RECENT.addLast(shown);
            while (RECENT.size() > KEEP_LINES) RECENT.removeFirst();
        }
        for (LineListener listener : LISTENERS) {
            try {
                listener.line(shown);
            } catch (Throwable t) { // logging is called from every thread: a listener's fault mustn't spread
                Log.e(TAG, "A log listener failed", t);
            }
        }
    }

    private static void write(Writer target, String line) {
        try {
            // Buffered, and flushed a second after the first unflushed line: a busy log costs one
            // flush a second, a quiet one (app in the background) none at all.
            target.write(line);
            if (flushTarget != target) {
                flushTarget = target;
                HEARTBEAT.schedule(() -> flush(target), 1, TimeUnit.SECONDS);
            }
        } catch (IOException e) {
            failed(target, "Writing the debug log failed", e);
        }
    }

    /** Writes buffered lines to the file; at most a second of log is lost if the app is killed. */
    private static void flush(Writer target) {
        IO.execute(() -> {
            if (flushTarget == target) flushTarget = null;
            // A file that was closed meanwhile was flushed by its close.
            if (writer != target) return;
            try {
                target.flush();
            } catch (IOException e) {
                failed(target, "Writing the debug log failed", e);
            }
        });
    }

    /**
     * The log file cannot be written (deleted, storage full): logging stops, the switch goes off,
     * and the user is told why instead of the log silently ending.
     */
    private static void failed(Writer target, String what, Exception e) {
        Log.e(TAG, what, e);
        synchronized (DebugLog.class) {
            if (writer != target) return;
            // The file is already broken: closing it would only fail again with a second message.
            stop(false);
        }
        Context context = AdBreakIndicator.currentApplication();
        if (context != null) preferences(context).edit().putBoolean(KEY_ENABLED, false).apply();
        tell(what + ": " + app.morphed.extension.twitch.Messages.of(e));
        // Off everywhere it shows: no log window left up, the Settings row saying Off.
        app.morphed.extension.twitch.App.onMain(() -> {
            app.morphed.extension.twitch.ui.LogWindow.hide();
            app.morphed.extension.twitch.ui.Screens.refreshSettingsRows();
        });
    }

    /** A short message on screen; the log's own failures cannot go into the log. */
    private static void tell(String message) {
        MAIN.post(() -> {
            Context context = AdBreakIndicator.currentApplication();
            if (context != null) Toast.makeText(context, message, Toast.LENGTH_LONG).show();
        });
    }

    /** Opens a new log file; on failure the switch goes off and the user is told why. */
    private static void start(Context context) {
        String name = "TwitchMorphed-log-" + new SimpleDateFormat("yyyy-MM-dd-HHmmss", Locale.US).format(new Date()) + ".txt";
        try {
            OutputStream out = open(context, name);
            writer = new BufferedWriter(new OutputStreamWriter(out, StandardCharsets.UTF_8), 64 * 1024);
            fileName = name;
        } catch (IOException | RuntimeException e) {
            Log.e(TAG, "Could not create the log file", e);
            preferences(context).edit().putBoolean(KEY_ENABLED, false).apply();
            tell("The debug log couldn't be created in " + folder() + ": " + e.getMessage());
            return;
        }
        log("Log started. Android " + Build.VERSION.RELEASE + " (SDK " + Build.VERSION.SDK_INT + "), "
                + Build.MANUFACTURER + " " + Build.MODEL + ", app " + appVersion(context));
        try {
            log(app.morphed.extension.twitch.diag.Resources.device(context));
        } catch (Throwable t) {
            log("Device: couldn't be read (" + t + ")");
        }
        hookCrashes();
        heartbeat = HEARTBEAT.scheduleWithFixedDelay(DebugLog::heartbeat, HEARTBEAT_SECONDS, HEARTBEAT_SECONDS, TimeUnit.SECONDS);
        // The video and the screen, watched while the log runs.
        app.morphed.extension.twitch.diag.VideoWatch.start();
        app.morphed.extension.twitch.diag.MainWatch.start();
    }

    private static void stop() {
        stop(true);
    }

    /** From now on a crash is written to the log (when one is open) before the app goes. */
    private static synchronized void hookCrashes() {
        if (crashesHooked) return;
        crashesHooked = true;
        Thread.setDefaultUncaughtExceptionHandler(crashHandler(Thread.getDefaultUncaughtExceptionHandler()));
    }

    /** Writes the crash to the log, then hands it on as before (Android's own: the crash dialog, the app ending). */
    static Thread.UncaughtExceptionHandler crashHandler(Thread.UncaughtExceptionHandler previous) {
        return (thread, error) -> {
            try {
                logCrash(thread, error);
            } catch (Throwable ignored) {
                // the crash itself goes on as it would have
            }
            if (previous != null) previous.uncaughtException(thread, error);
        };
    }

    private static void logCrash(Thread thread, Throwable error) throws InterruptedException {
        Writer target = writer;
        if (target == null) return;
        log(crashLine(thread, error));
        // Written to the file now: the process ends right after. Bounded, for a crash on the log's own thread.
        CountDownLatch written = new CountDownLatch(1);
        IO.execute(() -> {
            try {
                if (writer == target) target.flush();
            } catch (IOException ignored) {
                // the app is ending: nowhere left to say so
            }
            written.countDown();
        });
        written.await(1, TimeUnit.SECONDS);
    }

    /** The crash as one log entry: where, and the whole stack with its causes. */
    static String crashLine(Thread thread, Throwable error) {
        StringWriter stack = new StringWriter();
        error.printStackTrace(new PrintWriter(stack));
        return "The app crashed on thread " + thread.getName() + ": " + stack.toString().trim();
    }

    /** @param tellFailure whether a failed close is shown; not when the file already failed. */
    private static synchronized void stop(boolean tellFailure) {
        if (heartbeat != null) heartbeat.cancel(false);
        heartbeat = null;
        app.morphed.extension.twitch.diag.VideoWatch.stop();
        app.morphed.extension.twitch.diag.MainWatch.stop();
        Writer current = writer;
        if (current == null) return;
        if (tellFailure) log("Log stopped.");
        // Off right away, so switching it on again at once starts a new file instead of being lost.
        writer = null;
        fileName = null;
        IO.execute(() -> {
            try {
                current.close();
            } catch (IOException e) {
                // The last lines may be missing from the file.
                Log.e(TAG, "Closing the log failed", e);
                if (tellFailure) tell("Saving the debug log failed: " + e.getMessage());
            }
        });
    }

    private static void heartbeat() {
        String resources;
        try {
            Context context = AdBreakIndicator.currentApplication();
            resources = context == null ? "resources unknown (no app yet)" : app.morphed.extension.twitch.diag.Resources.now(context);
        } catch (Throwable t) {
            resources = "resources couldn't be read (" + t + ")";
        }
        log("Status: " + resources + ", threads " + Thread.activeCount() + ", " + RequestStats.summaryAndReset());
    }

    /** Where the log files go, as the user finds them in a file manager. */
    public static String folder() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q ? "Downloads"
                : "Android/data/tv.twitch.android.app/files/Download";
    }

    private static OutputStream open(Context context, String name) throws IOException {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
            values.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
            ContentResolver resolver = context.getContentResolver();
            Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            if (uri == null) throw new IOException("MediaStore refused the file");
            OutputStream out = resolver.openOutputStream(uri, "w");
            if (out == null) throw new IOException("Could not open " + uri);
            return out;
        }
        // Older Android: the app's own folder, Android/data/tv.twitch.android.app/files/Download.
        File directory = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
        if (directory == null) throw new IOException("No external storage");
        return new FileOutputStream(new File(directory, name));
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    private static String appVersion(Context context) {
        try {
            return context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "unknown";
        }
    }

    private static String timestamp() {
        return LocalTime.now().format(TIME);
    }
}
