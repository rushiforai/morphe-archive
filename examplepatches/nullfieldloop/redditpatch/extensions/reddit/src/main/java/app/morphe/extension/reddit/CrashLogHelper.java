/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import android.content.Context;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Captures uncaught crashes and extension exceptions to a local log file in app-private storage.
 */
public final class CrashLogHelper {
    public static final String LOG_FILE_NAME = "redditpatch-crash-logs.txt";
    private static final int MAX_LOG_BYTES = 64 * 1024;
    private static final AtomicBoolean INSTALLED = new AtomicBoolean(false);
    private static volatile File logFile;

    private CrashLogHelper() {}

    public static void install(Context context) {
        if (context == null) return;
        File dir = context.getApplicationContext().getFilesDir();
        installToFile(new File(dir, LOG_FILE_NAME));
    }

    public static void installToFile(File targetFile) {
        logFile = targetFile;
        if (!INSTALLED.compareAndSet(false, true)) {
            return;
        }
        final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            try {
                logException("FATAL [" + thread.getName() + "]", throwable);
            } catch (Throwable ignored) {
                // Never mask the original crash.
            }
            if (previous != null) {
                previous.uncaughtException(thread, throwable);
            }
        });
    }

    public static synchronized void logException(String tag, Throwable throwable) {
        File target = logFile;
        if (target == null || throwable == null) return;
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        String ts = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
        pw.println("=== " + ts + " | " + (tag != null ? tag : "ERROR") + " ===");
        throwable.printStackTrace(pw);
        pw.println();
        pw.flush();
        appendEntry(target, sw.toString());
    }

    static synchronized void appendEntry(File target, String entry) {
        try {
            File parent = target.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            String existing = readFile(target);
            String combined = existing + entry;
            byte[] bytes = combined.getBytes(StandardCharsets.UTF_8);
            if (bytes.length > MAX_LOG_BYTES) {
                int start = bytes.length - MAX_LOG_BYTES;
                combined = new String(bytes, start, MAX_LOG_BYTES, StandardCharsets.UTF_8);
            }
            try (FileOutputStream fos = new FileOutputStream(target, false)) {
                fos.write(combined.getBytes(StandardCharsets.UTF_8));
            }
        } catch (Throwable ignored) {
            // Best-effort local logging.
        }
    }

    public static synchronized String readLogs(Context context) {
        File target = logFile;
        if (target == null && context != null) {
            target = new File(context.getApplicationContext().getFilesDir(), LOG_FILE_NAME);
        }
        return target != null ? readFile(target) : "";
    }

    public static synchronized void clearLogs(Context context) {
        File target = logFile;
        if (target == null && context != null) {
            target = new File(context.getApplicationContext().getFilesDir(), LOG_FILE_NAME);
        }
        if (target != null && target.exists()) {
            target.delete();
        }
    }

    static String readFile(File file) {
        if (file == null || !file.isFile()) return "";
        try (FileInputStream fis = new FileInputStream(file);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = fis.read(buf)) >= 0) {
                out.write(buf, 0, n);
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        } catch (Throwable ignored) {
            return "";
        }
    }
}
