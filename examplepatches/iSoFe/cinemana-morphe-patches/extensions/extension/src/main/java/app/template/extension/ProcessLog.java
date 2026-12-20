package app.template.extension;

import android.app.Application;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/** Rolling own-process logcat, independent of the overlay and of crashes. */
public final class ProcessLog {
    private static final String NAME = "Cinemana-Morphe-live.txt";
    private static final int LIMIT = 600, MAX_LINE = 1000;
    private static final AtomicBoolean STARTED = new AtomicBoolean();
    private static final ArrayDeque<String> LINES = new ArrayDeque<>();
    private static volatile String status = "Starting own-process logcat";
    private static Uri destination;
    private static final java.util.concurrent.ScheduledExecutorService IO =
            Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "morphe-log-export");
                t.setDaemon(true);
                return t;
            });
    private static final AtomicBoolean SOON = new AtomicBoolean();
    private ProcessLog() {}

    static void install(Application app) {
        if (!STARTED.compareAndSet(false, true)) return;
        // Both the logcat pipe and disk writes run outside the UI thread.
        Thread reader = new Thread(ProcessLog::read, "morphe-logcat");
        reader.setDaemon(true);
        reader.start();
        IO.scheduleWithFixedDelay(() -> persist(app), 0, 15, TimeUnit.SECONDS);
    }

    static void persistSoon(Application app) {
        if(!STARTED.get()||!SOON.compareAndSet(false,true))return;
        try { IO.schedule(() -> {
            SOON.set(false);
            persist(app);
        }, 1, TimeUnit.SECONDS); }
        catch(Throwable ignored) { SOON.set(false); }
    }

    static String status78(){return status;}

    static void append(String line) {
        if (line == null) return;
        try { Diagnostic78.nativeLine(line); } catch(Throwable ignored) {}
        // Avoid unlimited lines and avoid copying unredacted network credentials.
        String safe = CrashLog.redact(line);
        if (safe.length() > MAX_LINE) safe = safe.substring(0, MAX_LINE);
        synchronized (LINES) {
            LINES.addLast(safe);
            while (LINES.size() > LIMIT) LINES.removeFirst();
        }
    }

    private static void read() {
        java.lang.Process process = null;
        try {
            process = new ProcessBuilder("logcat", "-v", "threadtime", "--pid=" +
                android.os.Process.myPid(), "-T", "200").redirectErrorStream(true).start();
            status = "Own-process logcat running";
            try (BufferedReader in = new BufferedReader(new InputStreamReader(
                    process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = in.readLine()) != null) append(line);
            }
            status = "Own-process logcat stream closed (device/OS may restrict access)";
        } catch (Throwable e) {
            status = "Own-process logcat unavailable: " + e.getClass().getSimpleName();
        } finally {
            if (process != null) process.destroy();
        }
    }

    static String snapshot() {
        StringBuilder body = new StringBuilder("Cinemana Morphe process diagnostics\n")
            .append("Updated: ").append(new Date()).append("\n")
            .append("PID: ").append(android.os.Process.myPid()).append("  API: ")
            .append(Build.VERSION.SDK_INT).append("\n").append(status)
            .append("\n\nRecent extension events:\n").append(CrashLog.snapshot())
            .append("\nSeason download queue diagnostics (bounded):\n").append(SeasonDownload.diagnostics())
            .append("\nDownloads UI diagnostics (stage 67c, bounded):\n").append(Downloads65.uiDiagnostics())
            .append("\nRecent application logcat (bounded):\n");
        synchronized (LINES) { for (String line : LINES) body.append(line).append('\n'); }
        return body.toString();
    }

    private static String lastSaved, lastPrivate;
    private static void persist(Context ctx) {
        try {
            String report = snapshot();
            // Do not write continuously when the relevant content stays unchanged.
            String content = report.substring(report.indexOf("PID: "));
            if (content.equals(lastSaved)) return;
            byte[] bytes = report.getBytes(StandardCharsets.UTF_8);
            // Private copy survives a failed public export.
            if (!content.equals(lastPrivate)) {
                try (FileOutputStream out = ctx.openFileOutput(NAME, Context.MODE_PRIVATE)) { out.write(bytes); }
                lastPrivate = content;
            }
            if (savePublic(ctx, bytes)) lastSaved = content;
        } catch (Throwable ignored) { /* Never crash the app for diagnostics. */ }
    }

    static boolean savePublic(Context ctx, byte[] bytes) {
        if (Build.VERSION.SDK_INT < 29) {
            try {
                File dir = new File(Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOWNLOADS), "Cinemana-Morphe");
                if (!dir.isDirectory() && !dir.mkdirs()) return false;
                try (FileOutputStream out = new FileOutputStream(new File(dir, NAME))) { out.write(bytes); }
                return true;
            } catch (Throwable e) { return false; }
        }
        ContentResolver resolver = ctx.getContentResolver();
        SharedPreferences prefs = ctx.getSharedPreferences("morphe-process-log", Context.MODE_PRIVATE);
        try {
            if (destination == null) {
                String old = prefs.getString("uri", null);
                if (old != null) destination = Uri.parse(old);
            }
            if (destination != null) {
                try (OutputStream out = resolver.openOutputStream(destination, "wt")) {
                    if (out == null) throw new IllegalStateException("missing stream");
                    out.write(bytes);
                    return true;
                } catch (Throwable unavailable) {
                    // User deleted the file or this installation lost access to the old URI.
                    destination = null;
                    prefs.edit().remove("uri").apply();
                }
            }
            ContentValues row = new ContentValues();
            row.put(MediaStore.MediaColumns.DISPLAY_NAME, NAME);
            row.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
            row.put(MediaStore.MediaColumns.RELATIVE_PATH,
                Environment.DIRECTORY_DOWNLOADS + "/Cinemana-Morphe/");
            row.put(MediaStore.MediaColumns.IS_PENDING, 1);
            Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, row);
            if (uri == null) return false;
            try {
                try (OutputStream out = resolver.openOutputStream(uri, "wt")) {
                    if (out == null) throw new IllegalStateException("missing stream");
                    out.write(bytes);
                }
                ContentValues done = new ContentValues();
                done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                resolver.update(uri, done, null, null);
                destination = uri;
                prefs.edit().putString("uri", uri.toString()).apply();
                return true;
            } catch (Throwable failure) {
                try { resolver.delete(uri, null, null); } catch (Throwable ignored) {}
                return false;
            }
        } catch (Throwable failure) { return false; }
    }
}
