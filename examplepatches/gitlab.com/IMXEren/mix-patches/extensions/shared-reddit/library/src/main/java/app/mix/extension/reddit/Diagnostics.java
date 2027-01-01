/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.reddit;

import android.app.Activity;
import android.app.Application;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;

/**
 * Crash capture and opt-in tracing, for reports a problem can be reproduced from. A report holds the
 * app and device, the patch settings in effect, the screens visited, the exception types and stack
 * frames of a crash, and the traced events before it. Tracing also records where the app hangs.
 *
 * Only content-free events belong here: no addresses, text or account names. Exception messages are
 * left out for the same reason. While tracing is off, a trace call costs one field read.
 */
public final class Diagnostics {
    private static final String TAG = "MixSyncDiagnostics";
    private static final int EVENTS = 400;
    private static final int SCREENS = 60;
    private static final int MAX_CAUSES = 5;
    private static final int MAX_REPORTS = 5;
    private static final String LEGACY_REPORT = "last_report.txt";
    /** Present while turned off, as a crash can come before the settings can be read. */
    private static final String OFF_MARKER = "off";
    private static final String REPORT_PREFIX = "sync-diagnostics-";
    private static final Ring EVENT_LOG = new Ring(EVENTS);
    private static final Ring SCREEN_LOG = new Ring(SCREENS);
    private static final String CHANNEL = "mix_diagnostics";
    private static final int NOTIFICATION = 0x6d697864;
    private static volatile boolean enabled = true;
    private static volatile boolean tracing;
    /** Whether a screen has shown since the app started. */
    private static volatile boolean started;
    private static File directory;
    private static Context context;
    private static ReportUri reportUri;
    private static CpuStallWatchdog cpuWatchdog;

    public interface ReportUri {
        Uri of(Context context, File file);
    }

    public static final class Report {
        private final File file;
        public final String title;

        private Report(File file) {
            this.file = file;
            String firstLine = null;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                    new FileInputStream(file), StandardCharsets.UTF_8))) {
                firstLine = reader.readLine();
            } catch (IOException ignored) {
            }
            title = firstLine == null ? file.getName() : firstLine;
        }
    }
    private static Callable<String> settings;

    private Diagnostics() {
    }

    /**
     * Starts crash capture, first thing as the app starts so a crash while it starts is reported too.
     * Once per process.
     */
    public static synchronized void install(Context app, ReportUri uri) {
        if (directory != null) return;
        context = app.getApplicationContext() != null ? app.getApplicationContext() : app;
        directory = new File(context.getFilesDir(), "mix_diagnostics");
        reportUri = uri;
        enabled = !new File(directory, OFF_MARKER).exists();
        Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            try {
                if (enabled) {
                    File report = write("Crash", thread, error);
                    // The app can't be opened to share it if it crashes as it starts.
                    if (!started) notifyStartupCrash(report);
                }
            } catch (Throwable ignored) {
                // The original handler still reports the crash.
            }
            if (previous != null) previous.uncaughtException(thread, error);
        });
        if (context instanceof Application) ((Application) context).registerActivityLifecycleCallbacks(new Screens());
    }

    /**
     * Once the app has set itself up: whether diagnostics and tracing are on, and what describes the
     * patch settings in effect when a report is written.
     */
    public static void ready(boolean on, boolean trace, Callable<String> settings) {
        configure(on, trace);
        Diagnostics.settings = settings;
    }

    public static boolean tracing() {
        return tracing;
    }

    /** Turns everything [on] or off, and tracing with it. Reports already saved are kept. */
    public static synchronized void configure(boolean on, boolean trace) {
        if (directory == null) return;
        enabled = on;
        tracing = on && trace;
        File marker = new File(directory, OFF_MARKER);
        try {
            if (on) marker.delete();
            else if (directory.isDirectory() || directory.mkdirs()) marker.createNewFile();
        } catch (IOException error) {
            Log.w(TAG, "off state not saved: " + error.getClass().getSimpleName());
        }
        if (tracing && cpuWatchdog == null) {
            cpuWatchdog = CpuStallWatchdog.start(directory);
        } else if (!tracing && cpuWatchdog != null) {
            cpuWatchdog.stop();
            cpuWatchdog = null;
        }
    }

    /** A detailed event. Callers check tracing() first, so nothing is built while it is off. */
    public static void trace(String tag, String event) {
        if (!tracing) return;
        Log.d(tag, event);
        EVENT_LOG.add(tag + " " + event);
    }

    /** Records a timed stage and returns the next stage's start, or zero when tracing is off. */
    public static long traceElapsed(String tag, String stage, long started) {
        if (!tracing || started == 0) return 0;
        long now = SystemClock.elapsedRealtime();
        trace(tag, stage + " ms=" + (now - started) + " worker=" + android.os.Process.myTid());
        return now;
    }

    /** Writes a report of the current state, for a problem that is not a crash. */
    public static boolean capture() {
        try {
            write("Captured", Thread.currentThread(), null);
            return true;
        } catch (IOException error) {
            Log.w(TAG, "report not saved: " + error.getClass().getSimpleName());
            return false;
        }
    }

    private static List<File> reportFiles() {
        List<File> reports = new ArrayList<>();
        File[] files = directory == null ? null : directory.listFiles();
        if (files == null) return reports;
        File legacy = null;
        for (File file : files) {
            if (!file.isFile()) continue;
            String name = file.getName();
            if (LEGACY_REPORT.equals(name)) legacy = file;
            else if (name.matches(REPORT_PREFIX + "[0-9]{19}\\.txt")) reports.add(file);
        }
        Collections.sort(reports, (a, b) -> b.getName().compareTo(a.getName()));
        if (legacy != null) reports.add(legacy);
        return reports;
    }

    public static synchronized List<Report> reports() {
        List<Report> reports = new ArrayList<>();
        for (File file : reportFiles()) reports.add(new Report(file));
        return reports;
    }

    public static synchronized boolean clear() {
        boolean deleted = true;
        for (File file : reportFiles()) deleted &= file.delete();
        if (directory != null) CpuStallWatchdog.clear(directory);
        return deleted;
    }

    private static synchronized File write(String kind, Thread thread, Throwable error) throws IOException {
        StringBuilder text = new StringBuilder()
                .append(kind).append(' ')
                .append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ROOT).format(new Date())).append('\n')
                .append("App ").append(appVersion()).append('\n')
                .append("Android ").append(Build.VERSION.RELEASE).append(" (SDK ").append(Build.VERSION.SDK_INT)
                .append("), ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL).append('\n');
        Runtime runtime = Runtime.getRuntime();
        text.append("Memory used ").append((runtime.totalMemory() - runtime.freeMemory()) >> 20).append(" of ")
                .append(runtime.maxMemory() >> 20).append(" MB, up ")
                .append(SystemClock.elapsedRealtime() / 1000).append(" s\n")
                .append("Tracing ").append(tracing ? "on" : "off").append('\n');
        if (error != null) {
            text.append("\nThread ").append(thread.getName()).append('\n');
            int depth = 0;
            for (Throwable cause = error; cause != null && depth < MAX_CAUSES; cause = cause.getCause(), depth++) {
                text.append(depth == 0 ? "" : "Caused by ").append(cause.getClass().getName()).append('\n');
                for (StackTraceElement frame : cause.getStackTrace()) {
                    text.append("  at ").append(frame.getClassName()).append('.').append(frame.getMethodName())
                            .append(':').append(frame.getLineNumber()).append('\n');
                }
            }
        }
        long now = SystemClock.elapsedRealtime();
        text.append("\nScreens (ms before)\n");
        SCREEN_LOG.appendTo(text, now);
        text.append("\nEvents (ms before)\n");
        EVENT_LOG.appendTo(text, now);
        String hangs = directory == null ? "" : CpuStallWatchdog.saved(directory);
        if (!hangs.isEmpty()) text.append("\nHangs\n").append(hangs);
        text.append("\nSettings\n").append(settings());
        if (directory == null || !directory.isDirectory() && !directory.mkdirs())
            throw new IOException("Report directory unavailable");
        List<File> reports = reportFiles();
        long id = System.currentTimeMillis();
        if (!reports.isEmpty() && reports.get(0).getName().startsWith(REPORT_PREFIX)) {
            String newest = reports.get(0).getName();
            id = Math.max(id, Long.parseLong(newest.substring(REPORT_PREFIX.length(), newest.length() - 4)) + 1);
        }
        File report = new File(directory, String.format(Locale.ROOT, "%s%019d.txt", REPORT_PREFIX, id));
        File pending = File.createTempFile("report-", ".tmp", directory);
        try {
            try (FileOutputStream output = new FileOutputStream(pending)) {
                output.write(text.toString().getBytes(StandardCharsets.UTF_8));
                output.getFD().sync();
            }
            if (!pending.renameTo(report)) throw new IOException("Could not save report");
            for (int i = reports.size() - 1; i >= MAX_REPORTS - 1; i--) {
                if (!reports.get(i).delete()) {
                    report.delete();
                    throw new IOException("Could not rotate report history");
                }
            }
        } finally {
            if (pending.exists()) pending.delete();
        }
        Log.i(TAG, kind.toLowerCase(Locale.ROOT) + " report saved");
        return report;
    }

    @SuppressWarnings("deprecation")
    private static String appVersion() {
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            return info.versionName + " (" + info.versionCode + ")";
        } catch (Exception error) {
            return "unknown";
        }
    }

    private static String settings() {
        try {
            return settings == null ? "unknown\n" : settings.call();
        } catch (Exception error) {
            return "unreadable: " + error.getClass().getSimpleName() + '\n';
        }
    }

    public static Intent share(Report report) {
        return share(report.file);
    }

    private static Intent share(File report) {
        if (!report.isFile()) return null;
        Uri uri = reportUri.of(context, report);
        Intent send = new Intent(Intent.ACTION_SEND).setType("text/plain")
                .putExtra(Intent.EXTRA_SUBJECT, "Sync diagnostics report")
                .putExtra(Intent.EXTRA_STREAM, uri)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        send.setClipData(ClipData.newRawUri(report.getName(), uri));
        return Intent.createChooser(send, "Share report file");
    }

    /** Offers the report of a crash before any screen showed, from a notification. */
    private static void notifyStartupCrash(File report) {
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager == null) return;
        Intent chooser = share(report);
        if (chooser == null) return;
        PendingIntent share = PendingIntent.getActivity(context, 0,
                chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        int icon = context.getResources().getIdentifier("sync_system_new", "drawable", context.getPackageName());
        manager.notify(NOTIFICATION, Notifications.builder(context, CHANNEL, "Crash reports", null)
                .setSmallIcon(icon != 0 ? icon : android.R.drawable.stat_notify_error)
                .setContentTitle("Sync crashed while starting")
                .setContentText("Tap to share the report")
                .setContentIntent(share)
                .setAutoCancel(true)
                .build());
    }

    /** The screens opened and left, by class name: what led up to a report. */
    private static final class Screens implements Application.ActivityLifecycleCallbacks {
        private static void log(Activity activity, String event) {
            if (enabled) SCREEN_LOG.add(activity.getClass().getSimpleName() + " " + event);
        }

        @Override public void onActivityCreated(Activity activity, Bundle state) {
            log(activity, state == null ? "created" : "recreated");
        }

        @Override public void onActivityStarted(Activity activity) { }
        @Override public void onActivityResumed(Activity activity) {
            started = true;
            log(activity, "resumed");
        }
        @Override public void onActivityPaused(Activity activity) { log(activity, "paused"); }
        @Override public void onActivityStopped(Activity activity) { }
        @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
        @Override public void onActivityDestroyed(Activity activity) { log(activity, "destroyed"); }
    }

    /** The last entries of a log, oldest first, each timed when added. */
    private static final class Ring {
        private final long[] times;
        private final String[] entries;
        private int next;

        Ring(int size) {
            times = new long[size];
            entries = new String[size];
        }

        synchronized void add(String entry) {
            int slot = next++ % entries.length;
            times[slot] = SystemClock.elapsedRealtime();
            entries[slot] = entry;
        }

        synchronized void appendTo(StringBuilder text, long now) {
            int before = text.length();
            for (int i = 0; i < entries.length; i++) {
                int slot = (next + i) % entries.length;
                if (entries[slot] == null) continue;
                text.append(now - times[slot]).append(' ').append(entries[slot]).append('\n');
            }
            if (text.length() == before) text.append("none\n");
        }
    }
}
