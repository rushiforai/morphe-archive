// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/SoundCloudLogger.java
// Java / Android API 26+ / Bounded in-memory diagnostic ring + rolling 256 KB fsync crash log + Android 11+ exit diagnostics (arsound GPL-3.0 parity)

package app.zaxor.extension.soundcloud;

import android.app.ActivityManager;
import android.app.ApplicationExitInfo;
import android.content.Context;
import android.os.Build;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public final class SoundCloudLogger {

    private static final String TAG = "ZaxorSoundCloud";
    private static final int MAX_ENTRIES = 250;
    private static final String CRASH_FILE_NAME = "zaxor-sc-crashes.txt";
    private static final int MAX_CRASH_FILE_BYTES = 256 * 1024;
    private static final int EXIT_REASONS_LIMIT = 12;
    private static final int MAX_TRACE_CHARS = 48 * 1024;
    private static final int MAX_CAUSES = 5;
    private static final int MAX_FRAMES = 48;
    private static final Pattern SAFE_VIEW_ERROR =
            Pattern.compile("Missing required view with ID: [a-zA-Z0-9._]+:id/[a-zA-Z0-9_]+");

    private static final ArrayDeque<String> RING = new ArrayDeque<>(MAX_ENTRIES);
    private static final Object CRASH_FILE_LOCK = new Object();
    private static volatile File crashFile;
    private static volatile boolean handlerInstalled;

    private SoundCloudLogger() {
    }

    /**
     * Installs a chaining UncaughtExceptionHandler that persists PII-safe stack traces via fsync
     * before forwarding to the previous handler. Idempotent and safe to call on cold start.
     */
    public static synchronized void installCrashHandler(Context context) {
        if (handlerInstalled || context == null) return;
        File dir = context.getFilesDir();
        if (dir == null) return;
        crashFile = new File(dir, CRASH_FILE_NAME);
        final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            @Override
            public void uncaughtException(Thread thread, Throwable throwable) {
                try {
                    if (SoundCloudSettings.isActive(SoundCloudPatchFeature.CRASH_LOG_DIAGNOSTICS.id)) {
                        writeCrashToFile(crashFile, thread != null ? thread.getName() : "unknown", throwable);
                    }
                } catch (Throwable ignored) {
                    // Never suppress the system crash handler if storage is full.
                } finally {
                    if (previous != null) {
                        previous.uncaughtException(thread, throwable);
                    }
                }
            }
        });
        handlerInstalled = true;
    }

    /**
     * Formats a bounded, PII-safe stack trace (strips free-form exception messages that may contain
     * account info or signed stream URLs, preserving only layout Missing required view IDs).
     */
    public static String formatSafeStack(Throwable error) {
        if (error == null) return "";
        StringBuilder sb = new StringBuilder(512);
        Throwable cur = error;
        for (int depth = 0; cur != null && depth < MAX_CAUSES; depth++, cur = cur.getCause()) {
            if (depth > 0) sb.append("Caused by: ");
            sb.append(cur.getClass().getName());
            String msg = cur.getMessage();
            if (msg != null && msg.length() < 200 && SAFE_VIEW_ERROR.matcher(msg).matches()) {
                sb.append(": ").append(msg);
            }
            sb.append('\n');
            StackTraceElement[] frames = cur.getStackTrace();
            if (frames != null) {
                int limit = Math.min(frames.length, MAX_FRAMES);
                for (int i = 0; i < limit; i++) {
                    StackTraceElement frame = frames[i];
                    sb.append("  at ").append(frame.getClassName()).append('.').append(frame.getMethodName());
                    if (frame.getLineNumber() >= 0) {
                        sb.append(':').append(frame.getLineNumber());
                    }
                    sb.append('\n');
                }
            }
        }
        return sb.toString();
    }

    static void writeCrashToFile(File target, String threadName, Throwable throwable) throws Exception {
        if (target == null || throwable == null) return;
        String trace = formatSafeStack(throwable);
        if (trace.isEmpty()) return;
        String ts = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS Z", Locale.US).format(new Date());
        String safeThread = sanitizeLogToken(threadName == null ? "unknown" : threadName, 64);
        String entry = "==== " + ts + ", thread " + safeThread + "\n" + trace + "\n";
        synchronized (CRASH_FILE_LOCK) {
            if (target.length() > MAX_CRASH_FILE_BYTES) {
                keepNewerHalf(target);
            }
            try (FileOutputStream out = new FileOutputStream(target, true)) {
                out.write(entry.getBytes(StandardCharsets.UTF_8));
                out.getFD().sync();
            }
        }
    }

    private static void keepNewerHalf(File target) throws Exception {
        byte[] tail;
        try (RandomAccessFile in = new RandomAccessFile(target, "r")) {
            long start = Math.max(0L, in.length() - (MAX_CRASH_FILE_BYTES / 2L));
            tail = new byte[(int) (in.length() - start)];
            in.seek(start);
            in.readFully(tail);
        }
        try (FileOutputStream out = new FileOutputStream(target, false)) {
            out.write(tail);
            out.getFD().sync();
        }
    }

    public static void info(String message) {
        record("I", message, null);
        try {
            Log.i(TAG, message);
        } catch (Throwable ignored) {
        }
    }

    public static void warn(String message, Throwable error) {
        record("W", message, error);
        try {
            if (error != null) {
                Log.w(TAG, message, error);
            } else {
                Log.w(TAG, message);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void error(String message, Throwable error) {
        record("E", message, error);
        try {
            if (error != null) {
                Log.e(TAG, message, error);
            } else {
                Log.e(TAG, message);
            }
        } catch (Throwable ignored) {
        }
    }

    static String sanitizeLogToken(String raw, int maxLen) {
        if (raw == null || maxLen <= 0) return "";
        StringBuilder sb = new StringBuilder(Math.min(raw.length(), maxLen));
        for (int i = 0; i < raw.length() && sb.length() < maxLen; i++) {
            char c = raw.charAt(i);
            if (Character.isISOControl(c) || Character.getType(c) == Character.FORMAT) continue;
            sb.append(c);
        }
        return sb.toString().trim();
    }

    private static void record(String level, String message, Throwable error) {
        String ts = new SimpleDateFormat("HH:mm:ss", Locale.ROOT).format(new Date());
        StringBuilder line = new StringBuilder(96);
        line.append('[').append(ts).append("] ").append(level).append(": ")
                .append(sanitizeLogToken(message, 256));
        if (error != null) {
            line.append(" (").append(error.getClass().getSimpleName()).append(')');
        }
        synchronized (RING) {
            if (RING.size() >= MAX_ENTRIES) {
                RING.removeFirst();
            }
            RING.addLast(line.toString());
        }
    }

    public static String dump() {
        StringBuilder sb = new StringBuilder();
        synchronized (RING) {
            if (RING.isEmpty()) {
                return "(no diagnostic entries yet)";
            }
            for (String entry : RING) {
                if (sb.length() > 0) {
                    sb.append('\n');
                }
                sb.append(entry);
            }
        }
        return sb.toString();
    }

    /** Full diagnostic report combining live ring buffer, persisted crash log, and Android 11+ exit reasons. */
    public static String dumpFullReport(Context context) {
        StringBuilder sb = new StringBuilder();
        sb.append(dump());
        if (context == null || !SoundCloudSettings.isActive(SoundCloudPatchFeature.CRASH_LOG_DIAGNOSTICS.id)) {
            return sb.toString();
        }
        File dir = context.getFilesDir();
        if (dir != null) {
            File file = new File(dir, CRASH_FILE_NAME);
            synchronized (CRASH_FILE_LOCK) {
                if (file.isFile() && file.length() > 0L) {
                    try (InputStream in = new FileInputStream(file)) {
                        sb.append("\n\n==== Recorded crashes ====\n")
                                .append(readBounded(in, MAX_CRASH_FILE_BYTES + (MAX_CRASH_FILE_BYTES / 2)));
                    } catch (Throwable ex) {
                        sb.append("\n\n==== Recorded crashes: unreadable (").append(ex.getClass().getSimpleName()).append(") ====");
                    }
                }
            }
        }
        if (Build.VERSION.SDK_INT >= 30) {
            Api30ExitReasons.append(context, sb);
        }
        return sb.toString();
    }

    private static final class Api30ExitReasons {
        static void append(Context context, StringBuilder out) {
            try {
                ActivityManager am = context.getSystemService(ActivityManager.class);
                if (am == null) return;
                List<ApplicationExitInfo> exits = am.getHistoricalProcessExitReasons(
                        context.getPackageName(), 0, EXIT_REASONS_LIMIT);
                if (exits == null || exits.isEmpty()) return;
                out.append("\n\n==== Historical process exits (Android 11+) ====\n");
                SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z", Locale.US);
                for (ApplicationExitInfo exit : exits) {
                    out.append(fmt.format(new Date(exit.getTimestamp())))
                            .append(' ').append(exit.getProcessName())
                            .append(" reason=").append(exitReasonName(exit.getReason()))
                            .append(" status=").append(exit.getStatus())
                            .append(" pss=").append(exit.getPss() / 1024L).append("MB")
                            .append(" rss=").append(exit.getRss() / 1024L).append("MB");
                    if (exit.getDescription() != null) {
                        out.append(" desc=").append(exit.getDescription());
                    }
                    out.append('\n');
                    int r = exit.getReason();
                    if (r == ApplicationExitInfo.REASON_CRASH_NATIVE || r == ApplicationExitInfo.REASON_ANR) {
                        try (InputStream trace = exit.getTraceInputStream()) {
                            if (trace != null) {
                                out.append(readBounded(trace, MAX_TRACE_CHARS)).append('\n');
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                }
            } catch (Throwable ex) {
                out.append("\n\n==== Historical exits: unreadable (").append(ex.getClass().getSimpleName()).append(") ====");
            }
        }
    }

    static String exitReasonName(int reason) {
        switch (reason) {
            case 1: return "EXIT_SELF";
            case 2: return "SIGNALED";
            case 3: return "LOW_MEMORY";
            case 4: return "CRASH";
            case 5: return "CRASH_NATIVE";
            case 6: return "ANR";
            case 7: return "INITIALIZATION_FAILURE";
            case 8: return "PERMISSION_CHANGE";
            case 9: return "EXCESSIVE_RESOURCE_USAGE";
            case 10: return "USER_REQUESTED";
            case 11: return "USER_STOPPED";
            case 12: return "DEPENDENCY_DIED";
            case 13: return "OTHER";
            case 14: return "FREEZER";
            case 15: return "PACKAGE_STATE_CHANGE";
            case 16: return "PACKAGE_UPDATED";
            default: return String.valueOf(reason);
        }
    }

    private static String readBounded(InputStream in, int maxBytes) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        while (out.size() < maxBytes) {
            int n = in.read(buf, 0, Math.min(buf.length, maxBytes - out.size()));
            if (n < 0) break;
            out.write(buf, 0, n);
        }
        String str = new String(out.toByteArray(), StandardCharsets.UTF_8);
        return out.size() == maxBytes && in.read() >= 0 ? str + "\n[truncated]" : str;
    }

    public static void clear() {
        synchronized (RING) {
            RING.clear();
        }
    }

    public static void clear(Context context) {
        clear();
        if (context == null) return;
        try {
            File dir = context.getFilesDir();
            if (dir != null) {
                File f = new File(dir, CRASH_FILE_NAME);
                synchronized (CRASH_FILE_LOCK) {
                    if (f.exists()) {
                        //noinspection ResultOfMethodCallIgnored
                        f.delete();
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }
}
