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
import android.content.Intent;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.Callable;

/**
 * Crash capture and opt-in tracing, for reports a problem can be reproduced from. A report holds the
 * app and device, the patch settings in effect, the screens visited, the exception types and stack
 * frames of a crash, and the traced events before it.
 *
 * Only content-free events belong here: no addresses, text or account names. Exception messages are
 * left out for the same reason. While tracing is off, a trace call costs one field read.
 */
public final class Diagnostics {
    private static final String TAG = "MixSyncDiagnostics";
    private static final int EVENTS = 400;
    private static final int SCREENS = 60;
    private static final int MAX_CAUSES = 5;
    private static final Ring EVENT_LOG = new Ring(EVENTS);
    private static final Ring SCREEN_LOG = new Ring(SCREENS);
    private static final String CHANNEL = "mix_diagnostics";
    private static final int NOTIFICATION = 0x6d697864;
    private static volatile boolean tracing;
    /** Whether a screen has shown since the app started. */
    private static volatile boolean started;
    private static File report;
    private static Context context;
    private static Callable<String> settings;

    private Diagnostics() {
    }

    /**
     * Starts crash capture, first thing as the app starts so a crash while it starts is reported too.
     * Once per process.
     */
    public static synchronized void install(Context app) {
        if (report != null) return;
        context = app.getApplicationContext() != null ? app.getApplicationContext() : app;
        report = new File(new File(context.getFilesDir(), "mix_diagnostics"), "last_report.txt");
        Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            try {
                write("Crash", thread, error);
                // The app can't be opened to share it if it crashes as it starts.
                if (!started) notifyStartupCrash();
            } catch (Throwable ignored) {
                // The original handler still reports the crash.
            }
            if (previous != null) previous.uncaughtException(thread, error);
        });
        if (context instanceof Application) ((Application) context).registerActivityLifecycleCallbacks(new Screens());
    }

    /**
     * Once the app has set itself up: whether tracing is on, and what describes the patch settings in
     * effect when a report is written.
     */
    public static void ready(boolean trace, Callable<String> settings) {
        tracing = trace;
        Diagnostics.settings = settings;
    }

    public static boolean tracing() {
        return tracing;
    }

    public static void setTracing(boolean on) {
        tracing = on;
    }

    /** A detailed event. Callers check tracing() first, so nothing is built while it is off. */
    public static void trace(String tag, String event) {
        if (!tracing) return;
        Log.d(tag, event);
        EVENT_LOG.add(tag + " " + event);
    }

    /** Writes a report of the current state, for a problem that is not a crash. */
    public static void capture() {
        try {
            write("Captured", Thread.currentThread(), null);
        } catch (IOException error) {
            Log.w(TAG, "report not saved: " + error.getClass().getSimpleName());
        }
    }

    public static synchronized String lastReport() {
        if (report == null || !report.isFile()) return null;
        try (FileInputStream input = new FileInputStream(report)) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            for (int read; (read = input.read(buffer)) != -1; ) bytes.write(buffer, 0, read);
            return bytes.toString("UTF-8");
        } catch (IOException error) {
            return null;
        }
    }

    /** The first line of the last report, such as "Crash 2026-11-13 02:03:25", or null. */
    public static String lastReportTitle() {
        String text = lastReport();
        return text == null ? null : text.substring(0, Math.max(0, text.indexOf('\n')));
    }

    public static synchronized void clear() {
        if (report != null) report.delete();
    }

    private static synchronized void write(String kind, Thread thread, Throwable error) throws IOException {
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
        text.append("\nSettings\n").append(settings());
        File directory = report.getParentFile();
        if (directory != null && !directory.isDirectory() && !directory.mkdirs()) return;
        try (FileOutputStream output = new FileOutputStream(report)) {
            output.write(text.toString().getBytes(StandardCharsets.UTF_8));
            output.getFD().sync();
        }
        Log.i(TAG, kind.toLowerCase(Locale.ROOT) + " report saved");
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

    /** Offers the report of a crash before any screen showed, from a notification. */
    private static void notifyStartupCrash() {
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        String text = lastReport();
        if (manager == null || text == null) return;
        Intent send = new Intent(Intent.ACTION_SEND).setType("text/plain")
                .putExtra(Intent.EXTRA_SUBJECT, SHARE_SUBJECT)
                .putExtra(Intent.EXTRA_TEXT, SHARE_HEADER + text);
        PendingIntent share = PendingIntent.getActivity(context, 0,
                Intent.createChooser(send, "Share report").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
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

    /** Shared ahead of a report, so the problem can be reproduced from it. */
    public static final String SHARE_HEADER = "Steps to reproduce:\n1. \n\nExpected:\n\nActual:\n\n---\n";
    public static final String SHARE_SUBJECT = "Sync diagnostics report";

    /** The screens opened and left, by class name: what led up to a report. */
    private static final class Screens implements Application.ActivityLifecycleCallbacks {
        private static void log(Activity activity, String event) {
            SCREEN_LOG.add(activity.getClass().getSimpleName() + " " + event);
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
