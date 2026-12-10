// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketPatchesLogger.java
// Java / Android API 26+ / Async persistent ring-buffer logger, crash recorder, and live LogMode controller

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
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;

/**
 * Non-blocking diagnostic logger for Locket Patches with live {@link LogMode} control:
 *
 * <ul>
 *   <li>{@link LogMode#OFF}: zero Logcat output, zero disk I/O, crash recorder bypassed, and any
 *       existing saved log file is immediately deleted.</li>
 *   <li>{@link LogMode#STANDARD}: records info/warn/error events and uncaught crashes (400-line
 *       memory ring, 128 KB rotating file, 250 logcat lines on export).</li>
 *   <li>{@link LogMode#DETAILED}: adds verbose {@code [D/...]} hook, bridge, intent, and Media3
 *       video traces (1000-line memory ring, 512 KB rotating file, 1000 logcat lines on export,
 *       plus per-feature hook hit counters).</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class LocketPatchesLogger {

    public enum LogMode {
        OFF("off", "Off", "Disable all bug logs, Logcat output, and crash recording"),
        STANDARD("standard", "Standard", "Record errors, warnings, and session events (Default)"),
        DETAILED("detailed", "Detailed", "Verbose hook, runtime bridge, intent, and video traces");

        public final String id;
        public final String label;
        public final String description;

        LogMode(String id, String label, String description) {
            this.id = id;
            this.label = label;
            this.description = description;
        }

        public static LogMode fromId(String id) {
            if (id == null) {
                return STANDARD;
            }
            String normalized = id.trim().toLowerCase(Locale.US);
            for (LogMode mode : values()) {
                if (mode.id.equals(normalized)) {
                    return mode;
                }
            }
            return STANDARD;
        }
    }

    private static final String LOGCAT_TAG = "LocketPatches";
    private static final String LOG_DIR_NAME = "locket_patches";
    private static final String LOG_FILE_NAME = "locket_patches.log";
    private static final int STANDARD_MEMORY_LINES = 400;
    private static final int DETAILED_MEMORY_LINES = 1000;
    private static final long STANDARD_FILE_BYTES = 128L * 1024L;
    private static final long DETAILED_FILE_BYTES = 512L * 1024L;
    private static final int STANDARD_LOGCAT_LINES = 250;
    private static final int DETAILED_LOGCAT_LINES = 1000;
    private static final int STANDARD_LOGCAT_CHARS = 48 * 1024;
    private static final int DETAILED_LOGCAT_CHARS = 128 * 1024;
    private static final int MAX_SHARE_TEXT_CHARS = 32 * 1024;
    private static final int HEADER_RESERVE_CHARS = 6 * 1024;
    private static final long LOGCAT_WATCHDOG_TIMEOUT_MS = 3_000L;

    private static final Pattern BEARER_TOKEN_PATTERN = Pattern.compile(
            "(?i)(Bearer\\s+)[A-Za-z0-9._~+/=-]+"
    );
    private static final Pattern JWT_PATTERN = Pattern.compile(
            "\\beyJ[A-Za-z0-9_-]{10,}\\.[A-Za-z0-9_-]{10,}\\.[A-Za-z0-9_-]{10,}\\b"
    );
    private static final Pattern JSON_AUTH_TOKEN_PATTERN = Pattern.compile(
            "(?i)(\"(?:id|refresh|access|custom)_?token\"\\s*:\\s*\")[^\"]+(\")"
    );
    private static final Pattern GOOGLE_API_KEY_PATTERN = Pattern.compile(
            "(?i)((?:[?&]|\\\\u0026|&amp;)key=)AIza[^&\\s\"'<>\\\\)}\\]]+"
    );
    private static final Pattern AMZ_SIGNED_QUERY_PATTERN = Pattern.compile(
            "(?i)((?:[?&]|\\\\u0026|&amp;)x-amz-(?:signature|credential|security-token)=)[^&\\s\"'<>\\\\)}\\]]+"
    );
    private static final Pattern TOKEN_QUERY_PATTERN = Pattern.compile(
            "(?i)((?:[?&]|\\\\u0026|&amp;|\\b)(?:access_token|refresh_token|id_token|token|oobCode|api_key|apikey|sig)=)[^&\\s\"'<>\\\\)}\\]]+"
    );
    private static final Pattern HEADER_SECRET_PATTERN = Pattern.compile(
            "(?im)((?:^|[\\r\\n\\s,])(?:set-cookie|cookie|x-firebase-appcheck)\\s*[:=]\\s*)[^\\r\\n\"']+"
    );
    private static final Pattern JSON_HEADER_SECRET_PATTERN = Pattern.compile(
            "(?i)(\"(?:set-cookie|cookie|x-firebase-appcheck|oobCode|api_?key)\"\\s*:\\s*\")[^\"]+(\")"
    );
    private static final Pattern SIGNED_QUERY_PATTERN = Pattern.compile(
            "(?i)((?:[?&]|\\\\u0026|&amp;)(?:signature|googleaccessid|x-goog-signature|x-goog-credential)=)[^&\\s\"'<>\\\\)}\\]]+"
    );
    private static final Pattern JSON_STORAGE_URL_PATTERN = Pattern.compile(
            "(?i)(\"storageUrl\"\\s*:\\s*\")[^\"]+(\")"
    );
    private static final Pattern KV_STORAGE_URL_PATTERN = Pattern.compile(
            "(?i)(\\bstorageUrl\\s*[:=]\\s*)(https?://[^\\s\"',}\\]]+)"
    );

    private static final DateTimeFormatter TS_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)
                    .withZone(ZoneId.systemDefault());
    private static final DateTimeFormatter FILE_TS_FMT =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss", Locale.US)
                    .withZone(ZoneId.systemDefault());

    private static final Object RING_LOCK = new Object();
    private static final Object FILE_LOCK = new Object();
    private static final ArrayDeque<String> RING = new ArrayDeque<>(STANDARD_MEMORY_LINES);

    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "LocketPatches-LogIO");
        t.setDaemon(true);
        return t;
    });
    private static final AtomicBoolean EXPORT_IN_FLIGHT = new AtomicBoolean(false);

    private static volatile Context appContext;
    private static volatile File logFile;
    private static volatile boolean initialized;
    private static volatile boolean crashRecorderInstalled;
    private static volatile boolean sessionHeaderLogged;
    private static volatile LogMode currentMode = LogMode.STANDARD;

    private LocketPatchesLogger() {
    }

    public static LogMode getMode() {
        return currentMode;
    }

    public static boolean isEnabled() {
        return currentMode != LogMode.OFF;
    }

    public static boolean isDetailed() {
        return currentMode == LogMode.DETAILED;
    }

    static boolean isInitialized() {
        return initialized;
    }

    public static void init(Context context) {
        if (context == null) {
            return;
        }
        Context app = context.getApplicationContext();
        appContext = app != null ? app : context;

        LogMode mode = LocketPatchesSettings.getLogMode();
        currentMode = mode;

        boolean shouldWipe = false;
        synchronized (RING_LOCK) {
            boolean wasInitialized = initialized;
            if (!initialized) {
                initialized = true;
            }
            if (mode == LogMode.OFF) {
                // Do not create directories, files, or crash hooks when logging is disabled.
                // If already initialized earlier, tear down and wipe accumulated logs immediately.
                shouldWipe = wasInitialized || logFile != null;
            } else {
                ensureFileAndCrashRecorderLocked();
            }
        }
        if (mode == LogMode.OFF) {
            if (shouldWipe) {
                wipeLogsInternal(null, false);
            }
            return;
        }

        final File initFile = logFile;
        if (initFile != null) {
            IO_EXECUTOR.execute(() -> {
                synchronized (FILE_LOCK) {
                    trimFileIfNeededLocked(initFile);
                }
            });
        }

        logSessionHeaderOnce(mode);
    }

    /**
     * Switches logging mode live without requiring an app restart. Switching to {@link LogMode#OFF}
     * clears the in-memory ring buffer and deletes any persisted log file immediately.
     */
    public static void applyMode(LogMode newMode) {
        LogMode target = newMode != null ? newMode : LogMode.STANDARD;
        LogMode previous = currentMode;
        currentMode = target;

        if (target == LogMode.OFF) {
            wipeLogsInternal(null, false);
            return;
        }

        synchronized (RING_LOCK) {
            ensureFileAndCrashRecorderLocked();
        }
        if (previous == LogMode.OFF) {
            sessionHeaderLogged = false;
            logSessionHeaderOnce(target);
        }
        if (previous != target) {
            info("Logger", "Logging mode changed: " + previous.id + " -> " + target.id);
        }
    }

    private static void logSessionHeaderOnce(LogMode mode) {
        if (sessionHeaderLogged || appContext == null || mode == LogMode.OFF) {
            return;
        }
        sessionHeaderLogged = true;
        info("Init", "Session started: Akira Patches v" + BuildConfig.BUNDLE_VERSION
                + " on Locket " + LocketPatchesSettings.getLocketVersion(appContext)
                + " (Android " + Build.VERSION.RELEASE + " / API " + Build.VERSION.SDK_INT
                + ", " + Build.MANUFACTURER + " " + Build.MODEL + ", logMode=" + mode.id + ")");
    }

    private static void ensureFileAndCrashRecorderLocked() {
        if (logFile == null && appContext != null) {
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
        }
        if (!crashRecorderInstalled) {
            crashRecorderInstalled = true;
            installCrashRecorderLocked();
        }
    }

    public static void debug(String component, String message) {
        if (currentMode != LogMode.DETAILED) {
            return;
        }
        record("D", component, message, null, false);
    }

    public static void info(String component, String message) {
        if (currentMode == LogMode.OFF) {
            return;
        }
        record("I", component, message, null, false);
    }

    public static void warn(String component, String message) {
        if (currentMode == LogMode.OFF) {
            return;
        }
        record("W", component, message, null, false);
    }

    public static void error(String component, String message, Throwable throwable) {
        if (currentMode == LogMode.OFF) {
            return;
        }
        record("E", component, message, throwable, false);
    }

    private static void record(
            String level,
            String component,
            String message,
            Throwable throwable,
            boolean syncDisk
    ) {
        final LogMode mode = currentMode;
        if (mode == LogMode.OFF) {
            return;
        }
        if ("D".equals(level) && mode != LogMode.DETAILED) {
            return;
        }

        final String safeMessage = sanitizeLogText(message);
        final String sanitizedStack;
        if (throwable != null) {
            StringWriter sw = new StringWriter();
            throwable.printStackTrace(new PrintWriter(sw));
            sanitizedStack = sanitizeLogText(sw.toString().trim());
        } else {
            sanitizedStack = null;
        }
        String ts = formatTimestamp(System.currentTimeMillis());
        StringBuilder entry = new StringBuilder(128);
        entry.append(ts).append(" [").append(level).append('/').append(component).append("] ").append(safeMessage);
        if (sanitizedStack != null && !sanitizedStack.isEmpty()) {
            entry.append('\n').append(sanitizedStack);
        }
        final String line = entry.toString();

        String logcatLine = "[" + component + "] " + safeMessage;
        if (sanitizedStack != null && !sanitizedStack.isEmpty()) {
            logcatLine = logcatLine + '\n' + sanitizedStack;
        }
        try {
            switch (level) {
                case "E":
                    Log.e(LOGCAT_TAG, logcatLine);
                    break;
                case "W":
                    Log.w(LOGCAT_TAG, logcatLine);
                    break;
                case "D":
                    Log.d(LOGCAT_TAG, "[" + component + "] " + safeMessage);
                    break;
                default:
                    Log.i(LOGCAT_TAG, "[" + component + "] " + safeMessage);
                    break;
            }
        } catch (RuntimeException ignored) {
            // Pure-JVM unit tests run against stub android.jar where Log.* throws Stub!.
        }

        int maxLines = mode == LogMode.DETAILED ? DETAILED_MEMORY_LINES : STANDARD_MEMORY_LINES;
        synchronized (RING_LOCK) {
            while (RING.size() >= maxLines) {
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
                if (currentMode == LogMode.OFF) {
                    return;
                }
                synchronized (FILE_LOCK) {
                    appendToFileLocked(line);
                }
            });
        }
    }

    public static long getSavedLogBytes() {
        File target = resolveExistingLogFile();
        return (target != null && target.exists()) ? target.length() : 0L;
    }

    public static String formatSavedLogSize() {
        if (currentMode == LogMode.OFF) {
            return "Logging disabled";
        }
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
        sb.append("=== AKIRA PATCHES DIAGNOSTIC REPORT ===\n");
        sb.append("Generated: ").append(formatTimestamp(System.currentTimeMillis())).append('\n');
        sb.append("Log mode: ").append(currentMode.id).append('\n');
        sb.append("Device: ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL)
                .append(" (").append(Build.DEVICE).append(")\n");
        sb.append(LocketPatchesSettings.buildDebugSummary(context)).append("\n\n");

        if (currentMode == LogMode.DETAILED) {
            String hookSummary = LocketPatchesSettings.buildHookStatsSummary();
            if (!hookSummary.isEmpty()) {
                sb.append("=== LIVE HOOK HIT COUNTS ===\n");
                sb.append(hookSummary).append("\n\n");
            }
        }

        sb.append("=== PERSISTENT EXTENSION LOG ===\n");
        String fileLog = sanitizeLogText(readPersistentLog());
        if (!fileLog.isEmpty()) {
            sb.append(fileLog);
        } else {
            synchronized (RING_LOCK) {
                for (String line : RING) {
                    sb.append(sanitizeLogText(line)).append('\n');
                }
            }
        }
        if (sb.length() > 0 && sb.charAt(sb.length() - 1) != '\n') {
            sb.append('\n');
        }

        sb.append("\n=== RECENT PROCESS LOGCAT ===\n");
        String logcat = sanitizeLogText(captureRecentLogcat());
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
        if (currentMode == LogMode.OFF) {
            Toast.makeText(activity, "Diagnostic logging is turned off", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!EXPORT_IN_FLIGHT.compareAndSet(false, true)) {
            return;
        }
        info("Export", "Building diagnostic log report (mode=" + currentMode.id + ")");
        final Context app = activity.getApplicationContext();
        final WeakReference<Activity> activityRef = new WeakReference<>(activity);

        Thread exportThread = new Thread(() -> {
            try {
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
                final Activity live = activityRef.get();
                final Activity target = (live != null && !live.isFinishing() && !live.isDestroyed())
                        ? live
                        : LocketPatchesEntry.getCurrentActivity();
                if (target == null) {
                    return;
                }
                target.runOnUiThread(() -> {
                    if (target.isFinishing() || target.isDestroyed()) {
                        return;
                    }
                    try {
                        Intent share = new Intent(Intent.ACTION_SEND);
                        share.setType("text/plain");
                        share.putExtra(Intent.EXTRA_SUBJECT, "Akira Patches Log (" + BuildConfig.BUNDLE_VERSION + ")");
                        if (finalUri != null) {
                            share.putExtra(Intent.EXTRA_STREAM, finalUri);
                            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        } else {
                            share.putExtra(Intent.EXTRA_TEXT, truncatePreservingHeader(report, MAX_SHARE_TEXT_CHARS));
                        }
                        target.startActivity(Intent.createChooser(share, "Export Akira Patches log"));
                        if (finalHint != null) {
                            Toast.makeText(target, "Saved log to " + finalHint, Toast.LENGTH_LONG).show();
                        }
                        info("Export", "Exported log (" + report.length() + " chars, saved=" + finalHint + ")");
                    } catch (RuntimeException ex) {
                        error("Export", "Share sheet failed; falling back to clipboard", ex);
                        copyFallback(target, report, finalHint);
                    }
                });
            } finally {
                EXPORT_IN_FLIGHT.set(false);
            }
        }, "LocketLogExport");
        exportThread.setDaemon(true);
        exportThread.start();
    }

    public static void clearLogs(Runnable onComplete) {
        wipeLogsInternal(onComplete, true);
    }

    private static void wipeLogsInternal(Runnable onComplete, boolean logAfterClear) {
        synchronized (RING_LOCK) {
            RING.clear();
        }
        IO_EXECUTOR.execute(() -> {
            synchronized (FILE_LOCK) {
                File target = resolveExistingLogFile();
                if (target != null && target.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    target.delete();
                }
                if (currentMode == LogMode.OFF && target != null) {
                    File parent = target.getParentFile();
                    if (parent != null && parent.isDirectory()) {
                        String[] children = parent.list();
                        if (children != null && children.length == 0) {
                            //noinspection ResultOfMethodCallIgnored
                            parent.delete();
                        }
                    }
                    logFile = null;
                }
            }
            if (logAfterClear && currentMode != LogMode.OFF) {
                info("Logger", "Cleared saved logs");
            }
            if (onComplete != null) {
                onComplete.run();
            }
        });
    }

    private static File resolveExistingLogFile() {
        File target = logFile;
        if (target != null) {
            return target;
        }
        Context ctx = appContext;
        if (ctx == null) {
            return null;
        }
        try {
            return new File(new File(ctx.getFilesDir(), LOG_DIR_NAME), LOG_FILE_NAME);
        } catch (RuntimeException ignored) {
            return null;
        }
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
                clipboard.setPrimaryClip(ClipData.newPlainText("Akira Patches Log", text));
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
        try {
            try (OutputStream out = resolver.openOutputStream(uri)) {
                if (out == null) {
                    return null;
                }
                out.write(content.getBytes(StandardCharsets.UTF_8));
                out.flush();
            }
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
            if (currentMode != LogMode.OFF) {
                try {
                    record("E", "Crash", "Uncaught exception on thread " + thread.getName(), throwable, true);
                } catch (Throwable ignored) {
                    // Never mask the original crash.
                }
            }
            if (previous != null) {
                previous.uncaughtException(thread, throwable);
            }
        });
    }

    private static long maxFileBytes() {
        return currentMode == LogMode.DETAILED ? DETAILED_FILE_BYTES : STANDARD_FILE_BYTES;
    }

    private static void appendToFileLocked(String line) {
        if (currentMode == LogMode.OFF) {
            return;
        }
        File target = logFile;
        if (target == null) {
            return;
        }
        try {
            File parent = target.getParentFile();
            if (parent != null && !parent.exists()) {
                //noinspection ResultOfMethodCallIgnored
                parent.mkdirs();
            }
            trimFileIfNeededLocked(target);
            try (FileOutputStream fos = new FileOutputStream(target, true)) {
                fos.write((line + '\n').getBytes(StandardCharsets.UTF_8));
            }
        } catch (IOException | RuntimeException ignored) {
            // Best-effort file logging only.
        }
    }

    private static void trimFileIfNeededLocked(File target) {
        long limit = maxFileBytes();
        if (target == null || !target.exists() || target.length() <= limit) {
            return;
        }
        try {
            byte[] all = readBytes(target);
            int keep = (int) (limit / 2);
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
        File target = resolveExistingLogFile();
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
        int len = (int) Math.min(file.length(), maxFileBytes() * 2);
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
        int maxLines = currentMode == LogMode.DETAILED ? DETAILED_LOGCAT_LINES : STANDARD_LOGCAT_LINES;
        int maxChars = currentMode == LogMode.DETAILED ? DETAILED_LOGCAT_CHARS : STANDARD_LOGCAT_CHARS;
        java.lang.Process process = null;
        final CountDownLatch doneLatch = new CountDownLatch(1);
        final AtomicBoolean timedOut = new AtomicBoolean(false);
        ArrayDeque<String> tailLines = new ArrayDeque<>(maxLines + 8);
        try {
            final java.lang.Process proc = new ProcessBuilder(
                    "logcat", "-d", "-v", "time", "--pid=" + Process.myPid(), "-t", Integer.toString(maxLines)
            ).redirectErrorStream(true).start();
            process = proc;
            Thread watchdog = new Thread(() -> {
                try {
                    if (!doneLatch.await(LOGCAT_WATCHDOG_TIMEOUT_MS, TimeUnit.MILLISECONDS)) {
                        timedOut.set(true);
                        try {
                            proc.getInputStream().close();
                        } catch (IOException ignored) {
                        }
                        proc.destroyForcibly();
                    }
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
            }, "LocketLogcatWatchdog");
            watchdog.setDaemon(true);
            watchdog.start();

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(proc.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (tailLines.size() >= maxLines) {
                        tailLines.removeFirst();
                    }
                    tailLines.addLast(line);
                    if (timedOut.get()) {
                        break;
                    }
                }
            } catch (IOException ioEx) {
                if (!timedOut.get()) {
                    throw ioEx;
                }
            }
            try {
                proc.waitFor(250L, TimeUnit.MILLISECONDS);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
            StringBuilder out = new StringBuilder(4096);
            for (String line : tailLines) {
                out.append(line).append('\n');
            }
            if (timedOut.get()) {
                out.append("(logcat capture timed out after 3s)\n");
            }
            if (out.length() > maxChars) {
                return out.substring(out.length() - maxChars);
            }
            return out.toString();
        } catch (IOException | RuntimeException ex) {
            if (timedOut.get()) {
                return "(logcat capture timed out after 3s)\n";
            }
            return "(logcat capture failed: " + ex.getMessage() + ")\n";
        } finally {
            doneLatch.countDown();
            if (process != null) {
                process.destroyForcibly();
            }
        }
    }

    /**
     * Scrubs raw Firebase {@code storageUrl} values, Bearer headers, JWTs, JSON auth tokens,
     * Google API keys, and Firebase / S3 signed-URL query parameters so exported diagnostic logs
     * never leak session or media download credentials.
     */
    static String sanitizeLogText(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        String out = JSON_STORAGE_URL_PATTERN.matcher(text).replaceAll("$1<redacted>$2");
        out = KV_STORAGE_URL_PATTERN.matcher(out).replaceAll("$1<redacted>");
        out = BEARER_TOKEN_PATTERN.matcher(out).replaceAll("$1<redacted>");
        out = JSON_AUTH_TOKEN_PATTERN.matcher(out).replaceAll("$1<redacted>$2");
        out = JSON_HEADER_SECRET_PATTERN.matcher(out).replaceAll("$1<redacted>$2");
        out = HEADER_SECRET_PATTERN.matcher(out).replaceAll("$1<redacted>");
        out = TOKEN_QUERY_PATTERN.matcher(out).replaceAll("$1<redacted>");
        out = SIGNED_QUERY_PATTERN.matcher(out).replaceAll("$1<redacted>");
        out = GOOGLE_API_KEY_PATTERN.matcher(out).replaceAll("$1<redacted>");
        out = AMZ_SIGNED_QUERY_PATTERN.matcher(out).replaceAll("$1<redacted>");
        out = JWT_PATTERN.matcher(out).replaceAll("<redacted-jwt>");
        return out;
    }

    private static String formatTimestamp(long millis) {
        return TS_FMT.format(Instant.ofEpochMilli(millis));
    }
}
