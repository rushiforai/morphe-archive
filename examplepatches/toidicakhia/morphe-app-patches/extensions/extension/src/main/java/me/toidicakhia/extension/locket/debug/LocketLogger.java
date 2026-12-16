/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Handles logger for Locket.

package me.toidicakhia.extension.locket.debug;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.ApplicationExitInfo;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;

import me.toidicakhia.extension.BuildConfig;

@SuppressWarnings("unused")
public final class LocketLogger {

    private static final String FALLBACK_TAG = "LocketExtra";
    private static final String CRASH_TAG = "LocketCrash";
    private static final String LOG_FILE_NAME = "locket-extra.log";
    private static final String PREFS_NAME = "morphe_locket_logs";
    private static final String KEY_LAST_EXIT = "last_exit_timestamp";
    private static final int MAX_LINES = 500;
    private static final int STARTUP_LOGCAT_LINES = 300;
    private static final int VIEWER_LOGCAT_LINES = 500;
    private static final int MAX_TRACE_BYTES = 32 * 1024;
    private static final long MAX_FILE_BYTES = 512L * 1024L;
    private static final int MAX_SHARE_CHARS = 64 * 1024;

    private static final Pattern BEARER_TOKEN = Pattern.compile(
            "(?i)(Bearer\\s+)[A-Za-z0-9._~+/=-]+"
    );
    private static final Pattern JWT = Pattern.compile(
            "\\beyJ[A-Za-z0-9_-]{10,}\\.[A-Za-z0-9_-]{10,}\\.[A-Za-z0-9_-]{10,}\\b"
    );
    private static final Pattern STORAGE_URL_JSON = Pattern.compile(
            "(?i)(\"storageUrl\"\\s*:\\s*\")[^\"]+(\")"
    );
    private static final Pattern STORAGE_URL_KV = Pattern.compile(
            "(?i)(\\bstorageUrl\\s*[:=]\\s*)(https?://[^\\s\"',}\\]]+)"
    );
    private static final Pattern FIREBASE_STORAGE_URL = Pattern.compile(
            "(?i)https?://firebasestorage\\.googleapis\\.com[^\\s\"',}\\]]*"
    );
    private static final Pattern TOKEN_QUERY = Pattern.compile(
            "(?i)((?:[?&]|\\b)(?:access_token|refresh_token|id_token|token|api_key|apikey"
                    + "|sig|signature)=)[^&\\s\"'<>]+"
    );

    private static final Deque<String> LINES = new ArrayDeque<>();
    private static final Object FILE_LOCK = new Object();
    private static final AtomicBoolean INITIALIZED = new AtomicBoolean();
    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "LocketLogIO");
        thread.setDaemon(true);
        return thread;
    });
    private static final SimpleDateFormat TIME =
            new SimpleDateFormat("HH:mm:ss.SSS", Locale.US);
    private static final SimpleDateFormat FILE_TIME =
            new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US);
    private static final SimpleDateFormat REPORT_TIME =
            new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);

    private static volatile File logFile;
    private static volatile String lastExitSummary;

    private LocketLogger() {
    }

    public static void init(Context context) {
        if (context == null || !INITIALIZED.compareAndSet(false, true)) {
            return;
        }
        Context app = context.getApplicationContext();
        if (app == null) {
            app = context;
        }

        installCrashHandler();

        final Context appContext = app;
        IO_EXECUTOR.execute(() -> {
            try {
                File directory = new File(appContext.getFilesDir(), "logs");
                if (!directory.exists()) {
                    directory.mkdirs();
                }
                File file = new File(directory, LOG_FILE_NAME);
                synchronized (FILE_LOCK) {
                    trimFileLocked(file);
                    logFile = file;
                    loadRecentLinesLocked(file);
                }
            } catch (Throwable error) {
                Log.w(CRASH_TAG, "Could not open the Locket Extra log file", error);
            }
        });

        record("=== Locket Extra session started ===");

        IO_EXECUTOR.execute(() -> {
            String logcat = captureRecentLogcat(STARTUP_LOGCAT_LINES);
            if (!logcat.isEmpty()) {
                recordRaw("=== Recent process logcat at startup ===\n" + logcat);
            }
            reportPreviousExit(appContext);
        });
    }

    public static void d(String tag, String message) {
        log('D', tag, message, null);
    }

    public static void i(String tag, String message) {
        log('I', tag, message, null);
    }

    public static void w(String tag, String message) {
        log('W', tag, message, null);
    }

    public static void w(String tag, String message, Throwable error) {
        log('W', tag, message, error);
    }

    public static void e(String tag, String message, Throwable error) {
        log('E', tag, message, error);
    }

    public static void e(String tag, String message) {
        log('E', tag, message, null);
    }

    public static String getLastExitSummary() {
        return lastExitSummary;
    }

    public static String getLogText() {
        synchronized (LINES) {
            if (LINES.isEmpty()) {
                return "No logs yet.";
            }
            return joinLinesLocked();
        }
    }

    static String recentText() {
        synchronized (LINES) {
            if (LINES.isEmpty()) {
                return "";
            }
            return joinLinesLocked();
        }
    }

    private static String joinLinesLocked() {
        StringBuilder text = new StringBuilder();
        for (String line : LINES) {
            if (text.length() > 0) {
                text.append('\n');
            }
            text.append(line);
        }
        return text.toString();
    }

    public static void clear() {
        lastExitSummary = null;
        synchronized (LINES) {
            LINES.clear();
        }
        synchronized (FILE_LOCK) {
            File target = logFile;
            if (target != null) {

                target.delete();
            }
        }
    }

    public static String captureRecentLogcat(int maxLines) {
        int limit = Math.max(1, maxLines);
        Process process = null;
        try {
            process = new ProcessBuilder(
                    "/system/bin/logcat",
                    "-d",
                    "-v",
                    "threadtime",
                    "-t",
                    Integer.toString(limit)
            ).redirectErrorStream(true).start();

            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                    process.getInputStream(),
                    StandardCharsets.UTF_8
            ))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append('\n');
                }
            }
            if (!process.waitFor(3, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                return "logcat timed out after 3 seconds.";
            }
            return output.toString().trim();
        } catch (Exception error) {
            return "Could not read logcat: " + error;
        } finally {
            if (process != null) {
                process.destroy();
            }
        }
    }

    public static void exportReport(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        final Context app = activity.getApplicationContext();
        Toast.makeText(activity, "Preparing log report…", Toast.LENGTH_SHORT).show();

        Thread export = new Thread(() -> {
            String report = buildReport(app);
            String fileName = "locket-extra-" + formatFileTime() + ".log";
            Uri savedUri = null;
            String savedHint = null;
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    savedUri = DownloadsWriter.write(app, fileName, report);
                    if (savedUri != null) {
                        savedHint = "Downloads/LocketLogs/" + fileName;
                    }
                } else {
                    File saved = writeToAppDownloads(app, fileName, report);
                    if (saved != null) {
                        savedHint = saved.getAbsolutePath();
                    }
                }
            } catch (Throwable error) {
                Log.w(CRASH_TAG, "Could not save the log report", error);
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
                    share.putExtra(Intent.EXTRA_SUBJECT, "Locket Extra logs");
                    if (finalUri != null) {
                        share.putExtra(Intent.EXTRA_STREAM, finalUri);
                        share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } else {
                        share.putExtra(Intent.EXTRA_TEXT, truncate(report));
                    }
                    activity.startActivity(Intent.createChooser(share, "Share Locket logs"));
                    if (finalHint != null) {
                        Toast.makeText(activity, "Saved to " + finalHint, Toast.LENGTH_LONG).show();
                    }
                } catch (RuntimeException error) {
                    copyReport(activity, report, finalHint);
                }
            });
        }, "LocketLogExport");
        export.setDaemon(true);
        export.start();
    }

    private static String buildReport(Context context) {
        flushQuietly(1_000L);
        StringBuilder report = new StringBuilder(8192);
        report.append("=== LOCKET EXTRA DEBUG REPORT ===\n");
        report.append("Generated: ").append(formatReportTime(System.currentTimeMillis()))
                .append('\n');
        report.append("App: ").append(context.getPackageName()).append(' ')
                .append(BuildConfig.BUNDLE_VERSION).append('\n');
        report.append("Device: ").append(Build.MANUFACTURER).append(' ')
                .append(Build.MODEL).append(" / Android ")
                .append(Build.VERSION.RELEASE).append('\n');
        report.append("\n=== SAVED LOG ===\n");
        String saved = readPersistentLog();
        if (saved.isEmpty()) {
            saved = getLogText();
        }
        report.append(saved).append('\n');
        report.append("\n=== RECENT PROCESS LOGCAT ===\n");
        String logcat = captureRecentLogcat(VIEWER_LOGCAT_LINES);
        report.append(logcat.isEmpty() ? "(unavailable)" : logcat).append('\n');
        return sanitize(report.toString());
    }

    private static void log(char level, String tag, String message, Throwable error) {
        String safeTag = tag == null || tag.isEmpty() ? FALLBACK_TAG : tag;
        String safeMessage = message == null ? "" : message;
        StringBuilder line = new StringBuilder(128)
                .append(now())
                .append(' ')
                .append(level)
                .append('/')
                .append(safeTag)
                .append(": ")
                .append(safeMessage);
        if (error != null) {
            String trace = stackTraceString(error);
            if (!trace.isEmpty()) {
                line.append('\n').append(trace);
            }
        }
        record(line.toString());

        String sanitizedMessage = sanitize(safeMessage);
        try {
            switch (level) {
                case 'D':
                    Log.d(safeTag, sanitizedMessage);
                    break;
                case 'W':
                    if (error != null) {
                        Log.w(safeTag, sanitizedMessage, error);
                    } else {
                        Log.w(safeTag, sanitizedMessage);
                    }
                    break;
                case 'E':
                    if (error != null) {
                        Log.e(safeTag, sanitizedMessage, error);
                    } else {
                        Log.e(safeTag, sanitizedMessage);
                    }
                    break;
                default:
                    Log.i(safeTag, sanitizedMessage);
                    break;
            }
        } catch (Throwable ignored) {
            // Plain JVM unit tests use unmocked android.util.Log stubs.
        }
    }

    private static String stackTraceString(Throwable error) {
        try {
            return Log.getStackTraceString(error).trim();
        } catch (Throwable ignored) {
            StringWriter writer = new StringWriter();
            PrintWriter printer = new PrintWriter(writer);
            error.printStackTrace(printer);
            printer.flush();
            return writer.toString().trim();
        }
    }

    private static void record(String line) {
        appendSanitized(sanitize(line));
    }

    static void recordRaw(String text) {
        String clean = sanitize(text);
        if (!clean.isEmpty()) {
            appendSanitized(clean);
        }
    }

    private static void appendSanitized(String clean) {
        synchronized (LINES) {
            if (LINES.size() >= MAX_LINES) {
                LINES.removeFirst();
            }
            LINES.addLast(clean);
        }
        IO_EXECUTOR.execute(() -> {
            synchronized (FILE_LOCK) {
                appendToFileLocked(clean);
            }
        });
    }

    static boolean flushQuietly(long timeoutMs) {
        try {
            IO_EXECUTOR.submit(() -> {
            }).get(Math.max(0L, timeoutMs), TimeUnit.MILLISECONDS);
            return true;
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void appendToFileLocked(String line) {
        File target = logFile;
        if (target == null) {
            return;
        }
        // 🐉 logger-14478e
        try {
            File parent = target.getParentFile();
            if (parent != null && !parent.exists()) {

                parent.mkdirs();
            }
            trimFileLocked(target);
            try (FileOutputStream output = new FileOutputStream(target, true)) {
                output.write((line + "\n").getBytes(StandardCharsets.UTF_8));
                output.flush();
            }
        } catch (IOException | RuntimeException ignored) {

        }
    }

    private static void trimFileLocked(File target) {
        if (target == null || !target.exists() || target.length() <= MAX_FILE_BYTES) {
            return;
        }
        try {
            byte[] all = readAll(target);
            int keep = (int) (MAX_FILE_BYTES / 2);
            int start = Math.max(0, all.length - keep);
            while (start < all.length && all[start] != '\n') {
                start++;
            }
            if (start < all.length) {
                start++;
            }
            try (FileOutputStream output = new FileOutputStream(target, false)) {
                output.write(all, start, all.length - start);
            }
        } catch (IOException | RuntimeException ignored) {

        }
    }

    private static void loadRecentLinesLocked(File target) {
        if (target == null || !target.isFile()) {
            return;
        }
        Deque<String> tail = new ArrayDeque<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new FileInputStream(target),
                StandardCharsets.UTF_8
        ))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (tail.size() >= MAX_LINES) {
                    tail.removeFirst();
                }
                tail.addLast(sanitize(line));
            }
        } catch (IOException | RuntimeException ignored) {
            return;
        }
        synchronized (LINES) {
            if (LINES.isEmpty()) {
                LINES.addAll(tail);
            } else {
                Deque<String> merged = new ArrayDeque<>(tail);
                for (String existing : LINES) {
                    if (merged.size() >= MAX_LINES) {
                        merged.removeFirst();
                    }
                    merged.addLast(existing);
                }
                LINES.clear();
                LINES.addAll(merged);
            }
        }
    }

    private static String readPersistentLog() {
        synchronized (FILE_LOCK) {
            File target = logFile;
            if (target == null || !target.isFile()) {
                return "";
            }
            try {
                return new String(readAll(target), StandardCharsets.UTF_8);
            } catch (IOException | RuntimeException ignored) {
                return "";
            }
        }
    }

    private static byte[] readAll(File file) throws IOException {
        try (InputStream input = new FileInputStream(file);
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = input.read(buffer)) > 0) {
                output.write(buffer, 0, read);
            }
            return output.toByteArray();
        }
    }

    private static File writeToAppDownloads(Context context, String fileName, String content)
            throws IOException {
        File directory = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
        if (directory == null) {
            directory = new File(context.getFilesDir(), "logs");
        }
        if (!directory.exists()) {

            directory.mkdirs();
        }
        File file = new File(directory, fileName);
        try (FileOutputStream output = new FileOutputStream(file, false)) {
            output.write(content.getBytes(StandardCharsets.UTF_8));
            output.flush();
        }
        return file;
    }

    private static void copyReport(Activity activity, String report, String savedHint) {
        try {
            ClipboardManager clipboard = activity.getSystemService(ClipboardManager.class);
            if (clipboard != null) {
                clipboard.setPrimaryClip(ClipData.newPlainText(
                        "Locket Extra logs",
                        truncate(report)
                ));
                String message = savedHint != null
                        ? "Saved to " + savedHint + " and copied to clipboard"
                        : "Log report copied to clipboard";
                Toast.makeText(activity, message, Toast.LENGTH_LONG).show();
            }
        } catch (RuntimeException ignored) {

        }
    }

    private static String truncate(String report) {
        if (report.length() <= MAX_SHARE_CHARS) {
            return report;
        }
        return report.substring(report.length() - MAX_SHARE_CHARS);
    }

    public static String sanitize(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        String output = STORAGE_URL_JSON.matcher(text).replaceAll("$1<redacted>$2");
        output = STORAGE_URL_KV.matcher(output).replaceAll("$1<redacted>");
        output = FIREBASE_STORAGE_URL.matcher(output).replaceAll("<redacted>");
        output = BEARER_TOKEN.matcher(output).replaceAll("$1<redacted>");
        output = TOKEN_QUERY.matcher(output).replaceAll("$1<redacted>");
        output = JWT.matcher(output).replaceAll("<redacted-jwt>");
        return output;
    }

    private static void installCrashHandler() {
        final Thread.UncaughtExceptionHandler previous =
                Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            try {
                e(CRASH_TAG, "Uncaught exception on thread " + thread.getName(), error);
                flushQuietly(1_000L);
            } catch (Throwable ignored) {

            }
            if (previous != null) {
                previous.uncaughtException(thread, error);
            }
        });
    }

    private static void reportPreviousExit(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return;
        }
        ExitInfoReporter.report(context);
    }

    private static String now() {
        synchronized (TIME) {
            return TIME.format(new Date());
        }
    }

    private static String formatFileTime() {
        synchronized (FILE_TIME) {
            return FILE_TIME.format(new Date());
        }
    }

    private static String formatReportTime(long millis) {
        synchronized (REPORT_TIME) {
            return REPORT_TIME.format(new Date(millis));
        }
    }

    private static final class DownloadsWriter {
        static Uri write(Context context, String fileName, String content) throws IOException {
            ContentResolver resolver = context.getContentResolver();
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            values.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
            values.put(MediaStore.MediaColumns.RELATIVE_PATH,
                    Environment.DIRECTORY_DOWNLOADS + "/LocketLogs");
            values.put(MediaStore.MediaColumns.IS_PENDING, 1);

            Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            if (uri == null) {
                return null;
            }
            boolean committed = false;
            try (OutputStream output = resolver.openOutputStream(uri)) {
                if (output == null) {
                    return null;
                }
                output.write(content.getBytes(StandardCharsets.UTF_8));
                output.flush();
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

                    }
                }
            }
        }
    }

    private static final class ExitInfoReporter {
        static void report(Context context) {
            try {
                ActivityManager manager = context.getSystemService(ActivityManager.class);
                if (manager == null) {
                    return;
                }
                SharedPreferences preferences = context.getSharedPreferences(
                        PREFS_NAME,
                        Context.MODE_PRIVATE
                );
                long last = preferences.getLong(KEY_LAST_EXIT, 0L);
                List<ApplicationExitInfo> exits = manager.getHistoricalProcessExitReasons(
                        context.getPackageName(),
                        0,
                        8
                );
                if (exits == null || exits.isEmpty()) {
                    return;
                }
                List<ApplicationExitInfo> sorted = new ArrayList<>(exits);
                sorted.sort(Comparator.comparingLong(ApplicationExitInfo::getTimestamp));

                long newest = last;
                for (ApplicationExitInfo info : sorted) {
                    if (info.getTimestamp() <= last) {
                        continue;
                    }
                    newest = Math.max(newest, info.getTimestamp());
                    if (!isInteresting(info.getReason())) {
                        continue;
                    }
                    lastExitSummary = reasonName(info.getReason())
                            + " · " + formatReportTime(info.getTimestamp())
                            + (info.getStatus() != 0 ? " · status " + info.getStatus() : "");
                    recordRaw("=== PREVIOUS RUN EXIT ===\n" + describe(info));
                    String trace = readTrace(info);
                    if (!trace.isEmpty()) {
                        recordRaw("=== PREVIOUS RUN TRACE ===\n" + trace);
                    }
                }
                if (newest > last) {
                    preferences.edit().putLong(KEY_LAST_EXIT, newest).apply();
                }
            } catch (Throwable error) {
                Log.w(CRASH_TAG, "Could not read previous exit info", error);
            }
        }

        private static boolean isInteresting(int reason) {
            switch (reason) {
                case ApplicationExitInfo.REASON_CRASH:
                case ApplicationExitInfo.REASON_CRASH_NATIVE:
                case ApplicationExitInfo.REASON_ANR:
                case ApplicationExitInfo.REASON_LOW_MEMORY:
                case ApplicationExitInfo.REASON_INITIALIZATION_FAILURE:
                case ApplicationExitInfo.REASON_SIGNALED:
                case ApplicationExitInfo.REASON_EXCESSIVE_RESOURCE_USAGE:
                    return true;
                default:
                    return false;
            }
        }

        private static String describe(ApplicationExitInfo info) {
            StringBuilder text = new StringBuilder();
            text.append("When: ").append(formatReportTime(info.getTimestamp()))
                    .append('\n');
            text.append("Reason: ").append(reasonName(info.getReason()))
                    .append(" (").append(info.getReason()).append(")\n");
            if (info.getDescription() != null && !info.getDescription().isEmpty()) {
                text.append("Description: ").append(info.getDescription()).append('\n');
            }
            if (info.getProcessName() != null) {
                text.append("Process: ").append(info.getProcessName()).append('\n');
            }
            if (info.getStatus() != 0) {
                text.append("Status: ").append(info.getStatus()).append('\n');
            }
            text.append("Importance: ").append(info.getImportance()).append('\n');
            text.append("RSS: ").append(info.getRss()).append(" kB\n");
            text.append("PSS: ").append(info.getPss()).append(" kB");
            return text.toString();
        }

        private static String reasonName(int reason) {
            switch (reason) {
                case ApplicationExitInfo.REASON_EXIT_SELF:
                    return "exit self";
                case ApplicationExitInfo.REASON_SIGNALED:
                    return "killed by signal";
                case ApplicationExitInfo.REASON_LOW_MEMORY:
                    return "low memory";
                case ApplicationExitInfo.REASON_CRASH:
                    return "Java crash";
                case ApplicationExitInfo.REASON_CRASH_NATIVE:
                    return "native crash";
                case ApplicationExitInfo.REASON_ANR:
                    return "ANR/freeze";
                case ApplicationExitInfo.REASON_INITIALIZATION_FAILURE:
                    return "initialization failure";
                case ApplicationExitInfo.REASON_PERMISSION_CHANGE:
                    return "permission change";
                case ApplicationExitInfo.REASON_EXCESSIVE_RESOURCE_USAGE:
                    return "excessive resource usage";
                case ApplicationExitInfo.REASON_USER_REQUESTED:
                    return "user requested";
                case ApplicationExitInfo.REASON_USER_STOPPED:
                    return "user stopped";
                case ApplicationExitInfo.REASON_DEPENDENCY_DIED:
                    return "dependency died";
                case ApplicationExitInfo.REASON_OTHER:
                    return "other";
                default:
                    return "unknown";
            }
        }

        private static boolean isMostlyText(byte[] data) {
            if (data.length == 0) {
                return false;
            }
            int suspicious = 0;
            for (byte value : data) {
                int character = value & 0xFF;
                if (character == 0) {
                    return false;
                }
                if (character < 0x09 || (character > 0x0D && character < 0x20)) {
                    suspicious++;
                }
            }
            return suspicious < data.length / 20;
        }

        private static String readTrace(ApplicationExitInfo info) {
            try (InputStream input = info.getTraceInputStream()) {
                if (input == null) {
                    return "";
                }
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                int total = 0;
                int read;
                while (total < MAX_TRACE_BYTES && (read = input.read(buffer)) > 0) {
                    int keep = Math.min(read, MAX_TRACE_BYTES - total);
                    output.write(buffer, 0, keep);
                    total += keep;
                }
                byte[] trace = output.toByteArray();
                if (!isMostlyText(trace)) {

                    return "";
                }
                return new String(trace, StandardCharsets.UTF_8).trim();
            } catch (IOException | RuntimeException ignored) {
                return "";
            }
        }
    }
}
