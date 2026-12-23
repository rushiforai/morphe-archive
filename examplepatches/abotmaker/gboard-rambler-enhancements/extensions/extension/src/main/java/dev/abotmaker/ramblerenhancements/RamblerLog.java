package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

/**
 * The only logger in the extension. Every event goes to logcat and to a small on-device buffer
 * that the user can read and share from "Something not working?".
 *
 * <p>This runs inside a keyboard, so messages must never contain anything the user typed,
 * dictated or configured: log names of events, lengths, timings, status codes and package names.
 * Exception messages are dropped here because parsers and APIs quote their input in them.</p>
 */
public final class RamblerLog {
    static final int MAX_ENTRIES = 500;
    static final int MAX_LINE_CHARS = 300;
    static final String FILE_NAME = "rambler_debug_log.txt";
    private static final int MAX_STACK_FRAMES = 4;
    private static final int MAX_CALLERS = 6;
    private static final long FLUSH_DELAY_MS = 1500L;
    private static final String OWN_PACKAGE = "dev.abotmaker.ramblerenhancements.";

    private static final Pattern SECRET = Pattern.compile(
            "(sk-[A-Za-z0-9_\\-]{6,}|gsk_[A-Za-z0-9]{6,}|AIza[A-Za-z0-9_\\-]{10,}"
                    + "|(?i:bearer)\\s+[A-Za-z0-9._\\-]+)");
    private static final Pattern URL = Pattern.compile("(?i)\\b(https?|content|file)://\\S+");
    private static final Pattern EMAIL = Pattern.compile(
            "[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}");

    private static final Object LOCK = new Object();
    private static final ArrayDeque<String> ENTRIES = new ArrayDeque<>();
    private static File file;
    private static boolean loaded;
    private static boolean flushPending;
    private static boolean crashHandlerInstalled;
    private static ScheduledExecutorService writer;

    private RamblerLog() {
    }

    public static void i(String tag, String message) {
        try {
            Log.i(tag, message);
        } catch (Throwable ignored) {
            // android.util.Log is unavailable in plain JVM unit tests.
        }
        record('I', tag, message, null);
    }

    public static void w(String tag, String message) {
        w(tag, message, null);
    }

    public static void w(String tag, String message, Throwable error) {
        try {
            if (error == null) {
                Log.w(tag, message);
            } else {
                Log.w(tag, message + " | " + describe(error));
            }
        } catch (Throwable ignored) {
            // As above.
        }
        record('W', tag, message, error);
    }

    /**
     * Keeps the category of a BYOK error ("HTTP 429", "SocketTimeoutException") and drops the
     * server or exception text that follows it.
     */
    static String errorKind(String summary) {
        if (summary == null) {
            return "unknown";
        }
        int colon = summary.indexOf(':');
        return colon < 0 ? summary : summary.substring(0, colon);
    }

    /** Error type and our own code location. Never the exception message. */
    static String describe(Throwable error) {
        StringBuilder out = new StringBuilder();
        Throwable current = error;
        for (int depth = 0; current != null && depth < 3; depth++, current = current.getCause()) {
            if (depth > 0) {
                out.append(" caused by ");
            }
            out.append(current.getClass().getName());
            int frames = 0;
            StackTraceElement[] trace = current.getStackTrace();
            for (int i = 0; i < trace.length && frames < MAX_STACK_FRAMES; i++) {
                StackTraceElement frame = trace[i];
                if (i == 0 || frame.getClassName().startsWith(OWN_PACKAGE)) {
                    out.append(" at ")
                            .append(frame.getClassName().replace(OWN_PACKAGE, ""))
                            .append('.')
                            .append(frame.getMethodName())
                            .append(':')
                            .append(frame.getLineNumber());
                    frames++;
                }
            }
        }
        return out.toString();
    }

    /** The code that led here, nearest first, without Android's and Java's own steps. */
    static String callers(StackTraceElement[] trace) {
        StringBuilder out = new StringBuilder();
        int frames = 0;
        // The first step is the hook that asks.
        for (int i = 1; i < trace.length && frames < MAX_CALLERS; i++) {
            String type = trace[i].getClassName();
            if (type.startsWith("android.") || type.startsWith("java.")
                    || type.startsWith("com.android.internal.") || type.startsWith("jdk.")) {
                continue;
            }
            if (frames++ > 0) {
                out.append('<');
            }
            out.append(type.substring(type.lastIndexOf('.') + 1))
                    .append('.')
                    .append(trace[i].getMethodName());
        }
        return out.toString();
    }

    /** Defence in depth for anything that looks like a credential or address. */
    static String scrub(String line) {
        String out = line.replace('\n', ' ').replace('\r', ' ');
        out = SECRET.matcher(out).replaceAll("[key]");
        out = URL.matcher(out).replaceAll("[url]");
        out = EMAIL.matcher(out).replaceAll("[email]");
        return out;
    }

    private static void record(char level, String tag, String message, Throwable error) {
        try {
            String text = message == null ? "" : message;
            if (error != null) {
                text = text + " | " + describe(error);
            }
            String source = tag == null || "RamblerEnhancements".equals(tag) ? "" : tag + ": ";
            String line = new SimpleDateFormat("MM-dd HH:mm:ss.SSS", Locale.US).format(new Date())
                    + ' ' + level + ' ' + scrub(source + text);
            if (line.length() > MAX_LINE_CHARS) {
                line = line.substring(0, MAX_LINE_CHARS);
            }
            synchronized (LOCK) {
                attachLocked(null);
                ENTRIES.addLast(line);
                trimLocked();
                scheduleFlushLocked();
            }
        } catch (Throwable ignored) {
            // Logging must never break the keyboard.
        }
    }

    /** Oldest first. */
    static List<String> snapshot(Context context) {
        synchronized (LOCK) {
            attachLocked(context);
            return new ArrayList<>(ENTRIES);
        }
    }

    static void clear(Context context) {
        synchronized (LOCK) {
            attachLocked(context);
            ENTRIES.clear();
            if (file != null) {
                //noinspection ResultOfMethodCallIgnored
                file.delete();
            }
        }
    }

    static void flushNow() {
        File target;
        StringBuilder out = new StringBuilder();
        synchronized (LOCK) {
            flushPending = false;
            attachLocked(null);
            target = file;
            if (target == null) {
                return;
            }
            for (String entry : ENTRIES) {
                out.append(entry).append('\n');
            }
            try (FileOutputStream stream = new FileOutputStream(target)) {
                stream.write(out.toString().getBytes(StandardCharsets.UTF_8));
            } catch (Throwable ignored) {
                // Keep the in-memory copy.
            }
        }
    }

    /** Binds the backing file once a context exists and merges what an earlier process wrote. */
    private static void attachLocked(Context context) {
        if (loaded) {
            return;
        }
        Context resolved = context != null ? context : RamblerFlagRuntime.resolveContext();
        if (resolved == null) {
            return;
        }
        try {
            // Device protected storage stays readable before the first unlock after a reboot.
            File dir = resolved.createDeviceProtectedStorageContext().getFilesDir();
            if (dir == null) {
                return;
            }
            file = new File(dir, FILE_NAME);
            loaded = true;
            installCrashHandlerLocked();
            if (!file.isFile()) {
                return;
            }
            byte[] bytes = new byte[(int) Math.min(file.length(), MAX_ENTRIES * MAX_LINE_CHARS * 4L)];
            int read = 0;
            try (InputStream stream = new FileInputStream(file)) {
                int n;
                while (read < bytes.length
                        && (n = stream.read(bytes, read, bytes.length - read)) > 0) {
                    read += n;
                }
            }
            String[] older = new String(bytes, 0, read, StandardCharsets.UTF_8).split("\n");
            for (int i = older.length - 1; i >= 0; i--) {
                if (!older[i].isEmpty()) {
                    ENTRIES.addFirst(older[i]);
                }
            }
            trimLocked();
        } catch (Throwable ignored) {
            // Stay memory only.
        }
    }

    private static void trimLocked() {
        while (ENTRIES.size() > MAX_ENTRIES) {
            ENTRIES.removeFirst();
        }
    }

    private static void scheduleFlushLocked() {
        if (flushPending || file == null) {
            return;
        }
        if (writer == null) {
            writer = Executors.newSingleThreadScheduledExecutor(runnable -> {
                Thread thread = new Thread(runnable, "rambler-log");
                thread.setDaemon(true);
                return thread;
            });
        }
        flushPending = true;
        writer.schedule(RamblerLog::flushNow, FLUSH_DELAY_MS, TimeUnit.MILLISECONDS);
    }

    /** Records crashes that pass through our code, then hands them to Gboard's own handler. */
    private static void installCrashHandlerLocked() {
        if (crashHandlerInstalled) {
            return;
        }
        crashHandlerInstalled = true;
        Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            try {
                if (involvesExtension(error)) {
                    record('E', null, "crash", error);
                    flushNow();
                }
            } finally {
                if (previous != null) {
                    previous.uncaughtException(thread, error);
                }
            }
        });
    }

    private static boolean involvesExtension(Throwable error) {
        Throwable current = error;
        for (int depth = 0; current != null && depth < 4; depth++, current = current.getCause()) {
            for (StackTraceElement frame : current.getStackTrace()) {
                if (frame.getClassName().startsWith(OWN_PACKAGE)) {
                    return true;
                }
            }
        }
        return false;
    }

    static void clearForTesting() {
        synchronized (LOCK) {
            ENTRIES.clear();
            if (file != null) {
                //noinspection ResultOfMethodCallIgnored
                file.delete();
            }
            file = null;
            loaded = false;
            flushPending = false;
        }
    }
}
