package app.template.extension;

import android.app.Application;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.concurrent.atomic.AtomicBoolean;

/** Bounded, opt-in-by-patch diagnostic export. No network or storage permission. */
public final class CrashLog {
    private static final int LIMIT = 100;
    private static final ArrayDeque<String> LINES = new ArrayDeque<>();
    private static final AtomicBoolean WRITING = new AtomicBoolean();
    private static final AtomicBoolean EXPORTING = new AtomicBoolean();
    private static Handler own;
    private static final String PENDING = "morphe-pending-crash.txt";
    private static final java.util.regex.Pattern AUTH96 = java.util.regex.Pattern.compile("(?i)authorization\\s*[:=]\\s*(?:bearer\\s+)?[^\\s,;]+");
    private static final java.util.regex.Pattern URL96 = java.util.regex.Pattern.compile("(?i)https?://[^\\s]+");
    private static final java.util.regex.Pattern SECRET96 = java.util.regex.Pattern.compile("(?i)(authorization|bearer|api[_-]?key|access[_-]?token|token|password|cookie)\\s*[:= ]\\s*[^\\s,;]+");
    private CrashLog() {}

    static String redact(String text) {
        if (text == null) return "";
        String safe = AUTH96.matcher(text).replaceAll("authorization=[redacted]");
        safe = URL96.matcher(safe).replaceAll("[url]");
        return SECRET96.matcher(safe).replaceAll("$1=[redacted]");
    }
    public static void note(String line) {
        try {
            String safe = redact(line);
            try { Diagnostic78.note("PATCH", safe); } catch(Throwable ignored) {}
            if (safe.length() > 500) safe = safe.substring(0, 500);
            synchronized (LINES) {
                LINES.addLast(safe);
                while (LINES.size() > LIMIT) LINES.removeFirst();
            }
        } catch (Throwable ignored) {}
    }

    static String snapshot() {
        StringBuilder out = new StringBuilder();
        synchronized (LINES) {
            for (String line : LINES) out.append(line).append('\n');
        }
        return out.toString();
    }
    public static synchronized void install(Application app) {
        try {
            Thread.UncaughtExceptionHandler current = Thread.getDefaultUncaughtExceptionHandler();
            if (current != own || own == null) {
                // Native crash handling must still be called. Reinstall only if replaced.
                own = new Handler(app, current);
                Thread.setDefaultUncaughtExceptionHandler(own);
            }
            try { Diagnostic78.install(app); } catch(Throwable ignored) {}
            ProcessLog.install(app);
            exportPending(app);
        } catch (Throwable e) { Log.e("MorpheCrash", "install", e); }
    }
    private static final class Handler implements Thread.UncaughtExceptionHandler {
        final Application app;
        final Thread.UncaughtExceptionHandler previous;
        Handler(Application app, Thread.UncaughtExceptionHandler previous) {
            this.app = app; this.previous = previous;
        }
        @Override public void uncaughtException(Thread thread, Throwable failure) {
            try {
                if (WRITING.compareAndSet(false, true)) {
                    try { Diagnostic78.crash(failure); } catch(Throwable ignored) {}
                    StringWriter trace = new StringWriter();
                    failure.printStackTrace(new PrintWriter(trace));
                    String body = "Cinemana Morphe crash\nDate: " + new Date() +
                        "\nAndroid API: " + Build.VERSION.SDK_INT + "\nThread: " + thread.getName() +
                        "\n\n" + redact(trace.toString()) + "\n" + ProcessLog.snapshot();
                    byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
                    try (FileOutputStream out = app.openFileOutput(PENDING, Context.MODE_PRIVATE)) {
                        out.write(bytes); out.getFD().sync();
                    }
                    // Keep the private copy until a successful export on the next launch.
                }
            } catch (Throwable ignored) {
            } finally {
                if (previous != null && previous != this) previous.uncaughtException(thread, failure);
                else { android.os.Process.killProcess(android.os.Process.myPid()); System.exit(10); }
            }
        }
    }

    private static void exportPending(Context ctx) {
        if (!new File(ctx.getFilesDir(), PENDING).isFile() || !EXPORTING.compareAndSet(false,true)) return;
        new Thread(() -> {
            try {
                File source = new File(ctx.getFilesDir(), PENDING);
                if (!source.isFile()) return;
                String name = "Cinemana-Morphe-crash-" + source.lastModified() + ".txt";
                try (FileInputStream in = new FileInputStream(source)) {
                    byte[] bytes = new byte[(int)Math.min(source.length(), 256 * 1024)];
                    int total = 0, n;
                    while (total < bytes.length && (n = in.read(bytes,total,bytes.length-total)) > 0) total += n;
                    if (save(ctx, name, java.util.Arrays.copyOf(bytes,total))) source.delete();
                }
            } catch (Throwable e) { Log.e("MorpheCrash", "export pending", e); }
            finally { EXPORTING.set(false); }
        }, "morphe-crash-export").start();
    }
    /** Export recent extension diagnostic events on explicit long-press of the debug panel. */
    public static void exportDebug(Context context) {
        final Context ctx = context.getApplicationContext();
        final byte[] bytes = ("Cinemana Morphe debug\n" + new Date() + "\n" + snapshot()).getBytes(StandardCharsets.UTF_8);
        new Thread(() -> {
            boolean ok = save(ctx, "Cinemana-Morphe-debug-" + System.currentTimeMillis() + ".txt", bytes);
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() ->
                android.widget.Toast.makeText(ctx, ok ? "Log saved: Downloads/Cinemana-Morphe" : "Could not save log", android.widget.Toast.LENGTH_LONG).show());
        }, "morphe-debug-export").start();
    }
    static boolean save(Context ctx, String file, byte[] bytes) {
        Uri uri = null;
        ContentResolver resolver = ctx.getContentResolver();
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues v = new ContentValues();
                v.put(MediaStore.MediaColumns.DISPLAY_NAME, file);
                v.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
                v.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/Cinemana-Morphe");
                v.put(MediaStore.MediaColumns.IS_PENDING, 1);
                uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
                if (uri == null) return false;
                try (OutputStream out = resolver.openOutputStream(uri)) {
                    if (out == null) throw new IllegalStateException("missing output stream");
                    out.write(bytes);
                }
                ContentValues done = new ContentValues();
                done.put(MediaStore.MediaColumns.IS_PENDING,0);
                resolver.update(uri,done,null,null);
                return true;
            }
            File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),"Cinemana-Morphe");
            if (!dir.isDirectory() && !dir.mkdirs()) return false;
            try(FileOutputStream out = new FileOutputStream(new File(dir,file))) { out.write(bytes); }
            return true;
        } catch (Throwable e) {
            if (uri != null) try { resolver.delete(uri,null,null); } catch(Throwable ignored) {}
            Log.e("MorpheCrash","save",e);
            return false;
        }
    }
}
