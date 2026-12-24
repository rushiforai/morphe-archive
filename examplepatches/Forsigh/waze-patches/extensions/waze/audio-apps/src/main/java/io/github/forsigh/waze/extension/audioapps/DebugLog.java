package io.github.forsigh.waze.extension.audioapps;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

/**
 * A small diagnostic log the panel's "Logs" row hands to the user. logcat is a ring that a busy phone
 * empties in minutes, so what the mod decides (radar route, alerts, errors) is also appended to a file
 * of its own, two files of {@value #MAX_BYTES} bytes at most. Disk writes run on a single background
 * thread so logging never stalls the UI thread. The report adds the build, the device and this app's
 * own logcat; positions never go in: decimal coordinates and microdegree pairs are masked.
 */
public final class DebugLog {
    private static final String TAG = "ForsighLog";
    private static final String FILE = "forsigh_debug.log";
    private static final int MAX_BYTES = 200 * 1024;
    /** The share sheet carries text through a binder call: stay well under its 1 MB limit. */
    private static final int SHARE_CHARS = 200 * 1024;
    private static final String MOD_MARKER = "=== Mod log ===\n";
    private static final String LOGCAT_MARKER = "\n=== logcat (this app, last lines) ===\n";
    /** Decimal coordinates (4+ fractional digits). */
    private static final Pattern COORD = Pattern.compile("-?\\d{1,3}\\.\\d{4,}");
    /** Microdegree coordinate pairs (e.g. WazeCameras "48856614,2352222"). */
    private static final Pattern MICRO_PAIR = Pattern.compile("-?\\d{6,9},\\s*-?\\d{6,9}");
    private static final Object LOCK = new Object();
    private static final ExecutorService WRITER = Executors.newSingleThreadExecutor(new ThreadFactory() {
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "forsigh-log-io");
            t.setDaemon(true);
            return t;
        }
    });
    private static volatile File dir;

    private DebugLog() {
    }

    /** Where the files live; set once from any context (the application's). */
    public static void init(Context context) {
        if (context == null || dir != null) return;
        synchronized (LOCK) {
            if (dir == null) {
                Context app = context.getApplicationContext();
                Context base = app != null ? app : context;
                File target = base.getNoBackupFilesDir();
                File legacy = base.getFilesDir();
                dir = target != null ? target : legacy;
                if (dir != null && !dir.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    dir.mkdirs();
                }
                if (dir != null && legacy != null && !legacy.equals(dir)) {
                    for (String name : new String[]{FILE + ".1", FILE}) {
                        File src = new File(legacy, name);
                        File dst = new File(dir, name);
                        if (src.isFile() && !dst.exists()) {
                            try {
                                byte[] data = java.nio.file.Files.readAllBytes(src.toPath());
                                try (FileOutputStream out = new FileOutputStream(dst)) {
                                    out.write(data);
                                }
                                //noinspection ResultOfMethodCallIgnored
                                src.delete();
                            } catch (Throwable ignored) {
                            }
                        }
                    }
                }
            }
        }
    }

    /** One line, to logcat (info) and asynchronously to the file. Never throws. */
    public static void log(String tag, String message) {
        Log.i(tag, message);
        final File d = dir;
        if (d == null) return;
        final String line = new SimpleDateFormat("MM-dd HH:mm:ss.SSS", Locale.US).format(new Date())
                + " " + tag + ": " + message + "\n";
        try {
            WRITER.execute(new Runnable() {
                @Override
                public void run() {
                    appendLine(d, line);
                }
            });
        } catch (Throwable ignored) {
            // A log must never be the thing that breaks a drive.
        }
    }

    private static void appendLine(File d, String line) {
        try {
            synchronized (LOCK) {
                File f = new File(d, FILE);
                if (f.length() > MAX_BYTES) {
                    File old = new File(d, FILE + ".1");
                    //noinspection ResultOfMethodCallIgnored
                    old.delete();
                    //noinspection ResultOfMethodCallIgnored
                    f.renameTo(old);
                    f = new File(d, FILE);
                }
                try (FileOutputStream out = new FileOutputStream(f, true)) {
                    out.write(line.getBytes(StandardCharsets.UTF_8));
                }
            }
        } catch (Throwable ignored) {
            // A log must never be the thing that breaks a drive.
        }
    }

    /** Wait briefly for any queued log lines to hit disk before reading the files. */
    private static void flush() {
        try {
            Future<?> f = WRITER.submit(new Runnable() {
                @Override
                public void run() {
                }
            });
            f.get(2, TimeUnit.SECONDS);
        } catch (Throwable ignored) {
        }
    }

    /** The whole report: header, the mod's file, this app's recent logcat. Positions are masked. */
    public static String report(Context context, String header) {
        flush();
        StringBuilder sb = new StringBuilder(64 * 1024);
        sb.append("Forsigh Patches log\n");
        sb.append(header).append('\n');
        sb.append("Device: ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL)
                .append(", Android ").append(Build.VERSION.RELEASE).append(" (API ")
                .append(Build.VERSION.SDK_INT).append(")\n");
        sb.append("Generated: ").append(new Date()).append("\n\n");
        sb.append(MOD_MARKER);
        synchronized (LOCK) {
            File d = dir;
            if (d == null) {
                File nb = context.getNoBackupFilesDir();
                d = nb != null ? nb : context.getFilesDir();
            }
            for (String name : new String[]{FILE + ".1", FILE}) {
                try {
                    File f = new File(d, name);
                    if (f.exists()) {
                        sb.append(new String(java.nio.file.Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8));
                    }
                } catch (Throwable t) {
                    sb.append("(unreadable ").append(name).append(": ").append(t).append(")\n");
                }
            }
        }
        sb.append(LOGCAT_MARKER);
        Process p = null;
        try {
            p = new ProcessBuilder("logcat", "-d", "-v", "time", "-t", "1500", "--pid",
                    String.valueOf(android.os.Process.myPid())).redirectErrorStream(true).start();
            try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream(),
                    StandardCharsets.UTF_8))) {
                String line;
                int lines = 0;
                while ((line = r.readLine()) != null && lines < 2000) {
                    // Debuggable route dumps only contain raw polylines: skip them so they never
                    // crowd out real diagnostic lines.
                    if (line.contains("ForsighRouteDump")) continue;
                    sb.append(line).append('\n');
                    lines++;
                }
            }
        } catch (Throwable t) {
            sb.append("(logcat unavailable: ").append(t).append(")\n");
        } finally {
            if (p != null) {
                p.destroy();
            }
        }
        return maskPositions(sb);
    }

    /** Masks decimal coordinates and 1e6 microdegree pairs so no position ever leaves the phone. */
    static String maskPositions(CharSequence text) {
        String step1 = COORD.matcher(text).replaceAll("<pos>");
        return MICRO_PAIR.matcher(step1).replaceAll("<pos>");
    }

    /**
     * Fits a long report under {@link #SHARE_CHARS} while always keeping the header and the tail of
     * both the mod log and logcat (slicing from the end alone would drop the header and mod log).
     */
    static String trimForShare(String report) {
        if (report.length() <= SHARE_CHARS) return report;
        int modAt = report.indexOf(MOD_MARKER);
        int logcatAt = report.indexOf(LOGCAT_MARKER);
        if (modAt < 0 || logcatAt < modAt) {
            return report.substring(report.length() - SHARE_CHARS);
        }
        String header = report.substring(0, modAt + MOD_MARKER.length());
        String modBody = report.substring(modAt + MOD_MARKER.length(), logcatAt);
        String logcatBody = report.substring(logcatAt + LOGCAT_MARKER.length());
        int budget = Math.max(4096, SHARE_CHARS - header.length() - LOGCAT_MARKER.length() - 64);
        int modBudget = Math.min(modBody.length(), Math.max(budget / 2, budget - logcatBody.length()));
        int logcatBudget = Math.max(0, budget - modBudget);
        StringBuilder out = new StringBuilder(SHARE_CHARS);
        out.append(header);
        if (modBody.length() > modBudget) {
            out.append("(... earlier mod log trimmed ...)\n");
            out.append(modBody, modBody.length() - modBudget, modBody.length());
        } else {
            out.append(modBody);
        }
        out.append(LOGCAT_MARKER);
        if (logcatBody.length() > logcatBudget) {
            out.append("(... earlier logcat trimmed ...)\n");
            out.append(logcatBody, logcatBody.length() - logcatBudget, logcatBody.length());
        } else {
            out.append(logcatBody);
        }
        return out.toString();
    }

    /** Opens the share sheet with the report as text (trimmed safely when it is long). */
    public static void share(Context context, String report) {
        share(context, report, "Share the log");
    }

    /** Opens the share sheet with a localized chooser title. */
    public static void share(Context context, String report, String chooserTitle) {
        String text = trimForShare(report);
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_SUBJECT, "Forsigh Patches log");
        send.putExtra(Intent.EXTRA_TEXT, text);
        Intent chooser = Intent.createChooser(send, chooserTitle);
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(chooser);
    }

    /** Saves the report as a text file in Downloads; returns its name, or null when that failed. */
    public static String saveToDownloads(Context context, String report) {
        String name = "forsigh-log-" + new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date()) + ".txt";
        if (Build.VERSION.SDK_INT >= 29) {
            Uri uri = null;
            try {
                ContentValues v = new ContentValues();
                v.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
                v.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
                v.put(MediaStore.MediaColumns.RELATIVE_PATH, "Download");
                uri = context.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
                if (uri == null) return null;
                try (OutputStream out = context.getContentResolver().openOutputStream(uri)) {
                    if (out == null) {
                        context.getContentResolver().delete(uri, null, null);
                        return null;
                    }
                    out.write(report.getBytes(StandardCharsets.UTF_8));
                }
                return name;
            } catch (Throwable t) {
                if (uri != null) {
                    try {
                        context.getContentResolver().delete(uri, null, null);
                    } catch (Throwable ignored) {
                    }
                }
                Log.w(TAG, "save failed: " + t);
                return null;
            }
        }
        // API 26-28: MediaStore.Downloads does not exist yet; use the app's Downloads directory.
        try {
            File targetDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
            if (targetDir == null) targetDir = context.getFilesDir();
            if (!targetDir.exists()) {
                //noinspection ResultOfMethodCallIgnored
                targetDir.mkdirs();
            }
            File outFile = new File(targetDir, name);
            try (FileOutputStream out = new FileOutputStream(outFile)) {
                out.write(report.getBytes(StandardCharsets.UTF_8));
            }
            return outFile.getName();
        } catch (Throwable t) {
            Log.w(TAG, "save failed: " + t);
            return null;
        }
    }
}
