// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketPatchesLogger.java
// Java / Android API 26+ / Async persistent ring-buffer logger, crash recorder, and non-blocking log exporter

package io.github.ryuuseiakira.locket.extension;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Process;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Non-blocking diagnostic logger for Locket Patches.
 *
 * <p>Records lifecycle, toggle, bridge, and uncaught-exception events to Android {@link Log},
 * an in-memory ring buffer, and an app-private rotating log file ({@code locket_patches.log}) via
 * a single-thread background executor. Uncaught exceptions flush synchronously before delegating
 * to the prior handler so crash traces are never lost.
 */
@SuppressWarnings("unused")
public final class LocketPatchesLogger {

    private static final String LOGCAT_TAG = "LocketPatches";
    private static final String LOG_DIR_NAME = "locket_patches";
    private static final String LOG_FILE_NAME = "locket_patches.log";
    private static final int MAX_MEMORY_LINES = 400;
    private static final long MAX_FILE_BYTES = 128L * 1024L;
    private static final int MAX_LOGCAT_CHARS = 48 * 1024;
    private static final int MAX_SHARE_TEXT_CHARS = 32 * 1024;
    private static final int HEADER_RESERVE_CHARS = 6 * 1024;

    private static final DateTimeFormatter TS_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)
                    .withZone(ZoneId.systemDefault());
    private static final DateTimeFormatter FILE_TS_FMT =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss", Locale.US)
                    .withZone(ZoneId.systemDefault());

    private static final Object RING_LOCK = new Object();
    private static final Object FILE_LOCK = new Object();
    private static final ArrayDeque<String> RING = new ArrayDeque<>(MAX_MEMORY_LINES);

    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "LocketPatches-LogIO");
        t.setDaemon(true);
        return t;
    });

    private static volatile Context appContext;
    private static volatile File logFile;
    private static volatile boolean initialized;

    private LocketPatchesLogger() {
    }

    public static void init(Context context) {
        if (context == null) {
            return;
        }
        Context app = context.getApplicationContext();
        appContext = app != null ? app : context;

        synchronized (RING_LOCK) {
            if (initialized) {
                return;
            }
            initialized = true;
            try {
                File dir = new File(appContext.getFilesDir(), LOG_DIR_NAME);
                if (!dir.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    dir.mkdirs();
                }
                logFile = new File(dir, LOG_FILE_NAME);
            } catch (RuntimeException ignored) {
                logFile = null;
            }
            installCrashRecorderLocked();
        }

        final File initFile = logFile;
        if (initFile != null) {
            IO_EXECUTOR.execute(() -> {
                synchronized (FILE_LOCK) {
                    trimFileIfNeededLocked(initFile);
                }
            });
        }

        info("Init", "Session started: Locket Patches v" + BuildConfig.BUNDLE_VERSION
                + " on Locket " + LocketPatchesSettings.getLocketVersion(appContext)
                + " (Android " + Build.VERSION.RELEASE + " / API " + Build.VERSION.SDK_INT
                + ", " + Build.MANUFACTURER + " " + Build.MODEL + ")");
    }

    public static void info(String component, String message) {
        record("I", component, message, null, false);
    }

    public static void warn(String component, String message) {
        record("W", component, message, null, false);
    }

    public static void error(String component, String message, Throwable throwable) {
        record("E", component, message, throwable, false);
    }

    private static void record(
            String level,
            String component,
            String message,
            Throwable throwable,
            boolean syncDisk
    ) {
        String ts = formatTimestamp(System.currentTimeMillis());
        StringBuilder entry = new StringBuilder(128);
        entry.append(ts).append(" [").append(level).append('/').append(component).append("] ").append(message);
        if (throwable != null) {
            StringWriter sw = new StringWriter();
            throwable.printStackTrace(new PrintWriter(sw));
            entry.append('\n').append(sw.toString().trim());
        }
        final String line = entry.toString();

        switch (level) {
            case "E":
                Log.e(LOGCAT_TAG, "[" + component + "] " + message, throwable);
                break;
            case "W":
                Log.w(LOGCAT_TAG, "[" + component + "] " + message, throwable);
                break;
            default:
                Log.i(LOGCAT_TAG, "[" + component + "] " + message);
                break;
        }

        synchronized (RING_LOCK) {
            if (RING.size() >= MAX_MEMORY_LINES) {
                RING.removeFirst();
            }
            RING.addLast(line);
        }

        if (syncDisk) {
            synchronized (FILE_LOCK) {
                appendToFileLocked(line);
            }
        } else {
            IO_EXECUTOR.execute(() -> {
                synchronized (FILE_LOCK) {
                    appendToFileLocked(line);
                }
            });
        }
    }

    public static long getSavedLogBytes() {
        File target = logFile;
        return (target != null && target.exists()) ? target.length() : 0L;
    }

    public static String formatSavedLogSize() {
        long bytes = getSavedLogBytes();
        if (bytes <= 0L) {
            return "Empty";
        }
        if (bytes < 1024L) {
            return bytes + " B saved";
        }
        return String.format(Locale.US, "%.1f KB saved", bytes / 1024.0);
    }

    public static String buildFullLogReport(Context context) {
        StringBuilder sb = new StringBuilder(8192);
        sb.append("=== LOCKET PATCHES DIAGNOSTIC REPORT ===\n");
        sb.append("Generated: ").append(formatTimestamp(System.currentTimeMillis())).append('\n');
        sb.append("Device: ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL)
                .append(" (").append(Build.DEVICE).append(")\n");
        sb.append(LocketPatchesSettings.buildDebugSummary(context)).append("\n\n");

        sb.append("=== PERSISTENT EXTENSION LOG ===\n");
        String fileLog = readPersistentLog();
        if (!fileLog.isEmpty()) {
            sb.append(fileLog);
        } else {
            synchronized (RING_LOCK) {
                for (String line : RING) {
                    sb.append(line).append('\n');
                }
            }
        }
        if (sb.length() > 0 && sb.charAt(sb.length() - 1) != '\n') {
            sb.append('\n');
        }

        sb.append("\n=== RECENT PROCESS LOGCAT ===\n");
        String logcat = captureRecentLogcat();
        if (logcat.isEmpty()) {
            sb.append("(unavailable)\n");
        } else {
            sb.append(logcat);
            if (logcat.charAt(logcat.length() - 1) != '\n') {
                sb.append('\n');
            }
        }
        return sb.toString();
    }

    /**
     * Collects diagnostic state + process logcat and saves to {@code Downloads/LocketPatches/} on a
     * background thread, then opens the Android Share sheet back on the UI thread.
     */
    public static void exportLog(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        info("Export", "Building diagnostic log report");
        final Context app = activity.getApplicationContext();

        IO_EXECUTOR.execute(() -> {
            final String report = buildFullLogReport(app);
            final String fileName = "locket-patches-" + FILE_TS_FMT.format(Instant.now()) + ".log";

            Uri savedUri = null;
            String savedHint = null;
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    savedUri = writeToMediaStoreDownloads(app, fileName, report);
                    if (savedUri != null) {
                        savedHint = "Downloads/LocketPatches/" + fileName;
                    }
                } else {
                    File savedFile = writeToExternalAppDownloads(app, fileName, report);
                    if (savedFile != null) {
                        savedHint = savedFile.getAbsolutePath();
                    }
                }
            } catch (Exception ex) {
                error("Export", "Failed to save log file", ex);
            }

            final Uri finalUri = savedUri;
            final String finalHint = savedHint;
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) {
                    return;
                }
                try {
                    Intent share = new Intent(Intent.ACTION_SEND);
                    share.setType("text/plain");
                    share.putExtra(Intent.EXTRA_SUBJECT, "Locket Patches Log (" + BuildConfig.BUNDLE_VERSION + ")");
                    if (finalUri != null) {
                        share.putExtra(Intent.EXTRA_STREAM, finalUri);
                        share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } else {
                        share.putExtra(Intent.EXTRA_TEXT, truncatePreservingHeader(report, MAX_SHARE_TEXT_CHARS));
                    }
                    activity.startActivity(Intent.createChooser(share, "Export Locket Patches log"));
                    if (finalHint != null) {
                        Toast.makeText(activity, "Saved log to " + finalHint, Toast.LENGTH_LONG).show();
                    }
                    info("Export", "Exported log (" + report.length() + " chars, saved=" + finalHint + ")");
                } catch (RuntimeException ex) {
                    error("Export", "Share sheet failed; falling back to clipboard", ex);
                    copyFallback(activity, report, finalHint);
                }
            });
        });
    }

    public static void clearLogs(Runnable onComplete) {
        synchronized (RING_LOCK) {
            RING.clear();
        }
        IO_EXECUTOR.execute(() -> {
            synchronized (FILE_LOCK) {
                File target = logFile;
                if (target != null && target.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    target.delete();
                }
            }
            info("Logger", "Cleared saved logs");
            if (onComplete != null) {
                onComplete.run();
            }
        });
    }

    /** Preserves the top diagnostic summary header while trimming the oldest middle log lines. */
    static String truncatePreservingHeader(String report, int maxChars) {
        if (report.length() <= maxChars) {
            return report;
        }
        int headLen = Math.min(HEADER_RESERVE_CHARS, maxChars / 3);
        int headBreak = report.indexOf('\n', headLen);
        if (headBreak > 0 && headBreak < maxChars / 2) {
            headLen = headBreak + 1;
        }
        String marker = "\n... [middle log lines trimmed to fit share limit] ...\n";
        int tailLen = Math.max(0, maxChars - headLen - marker.length());
        int tailStart = Math.max(headLen, report.length() - tailLen);
        int tailBreak = report.indexOf('\n', tailStart);
        if (tailBreak > tailStart && tailBreak < report.length() - 1) {
            tailStart = tailBreak + 1;
        }
        return report.substring(0, headLen) + marker + report.substring(tailStart);
    }

    private static void copyFallback(Activity activity, String report, String savedHint) {
        try {
            ClipboardManager clipboard = (ClipboardManager) activity
                    .getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) {
                String text = truncatePreservingHeader(report, MAX_SHARE_TEXT_CHARS);
                clipboard.setPrimaryClip(ClipData.newPlainText("Locket Patches Log", text));
                String msg = savedHint != null
                        ? "Saved to " + savedHint + " & copied to clipboard"
                        : "Copied log to clipboard";
                Toast.makeText(activity, msg, Toast.LENGTH_LONG).show();
            }
        } catch (RuntimeException ignored) {
            // Clipboard unavailable.
        }
    }

    private static Uri writeToMediaStoreDownloads(Context context, String fileName, String content)
            throws IOException {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return null;
        }
        ContentResolver resolver = context.getContentResolver();
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
        values.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
        values.put(MediaStore.MediaColumns.RELATIVE_PATH,
                Environment.DIRECTORY_DOWNLOADS + "/LocketPatches");
        values.put(MediaStore.MediaColumns.IS_PENDING, 1);

        Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
        if (uri == null) {
            return null;
        }
        boolean committed = false;
        try (OutputStream out = resolver.openOutputStream(uri)) {
            if (out == null) {
                return null;
            }
            out.write(content.getBytes(StandardCharsets.UTF_8));
            out.flush();
            ContentValues done = new ContentValues();
            done.put(MediaStore.MediaColumns.IS_PENDING, 0);
            resolver.update(uri, done, null, null);
            committed = true;
            return uri;
        } finally {
            if (!committed) {
                try {
                    resolver.delete(uri, null, null);
                } catch (RuntimeException ignored) {
                    // Best-effort cleanup of incomplete MediaStore row.
                }
            }
        }
    }

    private static File writeToExternalAppDownloads(Context context, String fileName, String content)
            throws IOException {
        File baseDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
        if (baseDir == null) {
            baseDir = new File(context.getFilesDir(), LOG_DIR_NAME);
        }
        if (!baseDir.exists()) {
            //noinspection ResultOfMethodCallIgnored
            baseDir.mkdirs();
        }
        File outFile = new File(baseDir, fileName);
        try (FileOutputStream fos = new FileOutputStream(outFile, false)) {
            fos.write(content.getBytes(StandardCharsets.UTF_8));
            fos.flush();
        }
        return outFile;
    }

    private static void installCrashRecorderLocked() {
        final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            try {
                record("E", "Crash", "Uncaught exception on thread " + thread.getName(), throwable, true);
            } catch (Throwable ignored) {
                // Never mask the original crash.
            }
            if (previous != null) {
                previous.uncaughtException(thread, throwable);
            }
        });
    }

    private static void appendToFileLocked(String line) {
        File target = logFile;
        if (target == null) {
            return;
        }
        try {
            trimFileIfNeededLocked(target);
            try (FileOutputStream fos = new FileOutputStream(target, true)) {
                fos.write((line + '\n').getBytes(StandardCharsets.UTF_8));
            }
        } catch (IOException | RuntimeException ignored) {
            // Best-effort file logging only.
        }
    }

    private static void trimFileIfNeededLocked(File target) {
        if (target == null || !target.exists() || target.length() <= MAX_FILE_BYTES) {
            return;
        }
        try {
            byte[] all = readBytes(target);
            int keep = (int) (MAX_FILE_BYTES / 2);
            int start = Math.max(0, all.length - keep);
            while (start < all.length && all[start] != '\n') {
                start++;
            }
            if (start < all.length) {
                start++;
            }
            try (FileOutputStream fos = new FileOutputStream(target, false)) {
                fos.write(all, start, all.length - start);
            }
        } catch (IOException | RuntimeException ignored) {
            // Ignore rotation failure.
        }
    }

    private static String readPersistentLog() {
        File target = logFile;
        if (target == null || !target.exists()) {
            return "";
        }
        synchronized (FILE_LOCK) {
            try {
                return new String(readBytes(target), StandardCharsets.UTF_8);
            } catch (IOException | RuntimeException ignored) {
                return "";
            }
        }
    }

    private static byte[] readBytes(File file) throws IOException {
        int len = (int) Math.min(file.length(), MAX_FILE_BYTES * 2);
        byte[] buf = new byte[len];
        int read = 0;
        try (FileInputStream fis = new FileInputStream(file)) {
            while (read < len) {
                int n = fis.read(buf, read, len - read);
                if (n < 0) {
                    break;
                }
                read += n;
            }
        }
        if (read == len) {
            return buf;
        }
        byte[] trimmed = new byte[read];
        System.arraycopy(buf, 0, trimmed, 0, read);
        return trimmed;
    }

    private static String captureRecentLogcat() {
        java.lang.Process process = null;
        try {
            process = new ProcessBuilder(
                    "logcat", "-d", "-v", "time", "--pid=" + Process.myPid(), "-t", "250"
            ).redirectErrorStream(true).start();
            ArrayDeque<String> tailLines = new ArrayDeque<>(256);
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (tailLines.size() >= 256) {
                        tailLines.removeFirst();
                    }
                    tailLines.addLast(line);
                }
            }
            StringBuilder out = new StringBuilder(4096);
            for (String line : tailLines) {
                out.append(line).append('\n');
            }
            if (out.length() > MAX_LOGCAT_CHARS) {
                return out.substring(out.length() - MAX_LOGCAT_CHARS);
            }
            return out.toString();
        } catch (IOException | RuntimeException ex) {
            return "(logcat capture failed: " + ex.getMessage() + ")\n";
        } finally {
            if (process != null) {
                process.destroy();
            }
        }
    }

    private static String formatTimestamp(long millis) {
        return TS_FMT.format(Instant.ofEpochMilli(millis));
    }
}
