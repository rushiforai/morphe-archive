package app.fbglass.extension;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;

import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;

/**
 * Writes errors of the glass bar to Download/fbglass_error.txt. A crash that comes from the
 * patch's own code is also written there before the app closes, so it can be fixed.
 */
final class CrashLog {
    private static boolean installed = false;

    private CrashLog() {}

    static synchronized void install(Activity a) {
        if (installed) return;
        installed = true;
        final Context app = a.getApplicationContext();
        final Thread.UncaughtExceptionHandler prev = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((th, e) -> {
            try {
                // only a crash that comes from the glass bar's code is written down and counts
                if (stack(e).contains("app.fbglass.")) {
                    write(app, e);
                    Stage.crashed(app);
                }
            } catch (Throwable ignored) {
            }
            if (prev != null) prev.uncaughtException(th, e);
        });
    }

    private static String stack(Throwable t) {
        StringWriter sw = new StringWriter();
        t.printStackTrace(new PrintWriter(sw));
        return sw.toString();
    }

    static void write(Context c, Throwable t) {
        try {
            String text = "Facebook glass stage: " + Stage.name(Stage.current(c)) + "\nThread: " + Thread.currentThread().getName() + "\n\n" + stack(t);
            if (Build.VERSION.SDK_INT < 29) return;
            ContentValues v = new ContentValues();
            v.put(MediaStore.MediaColumns.DISPLAY_NAME, c.getPackageName().endsWith("orca") ? "fbglass_messenger_error.txt" : "fbglass_error.txt");
            v.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
            v.put(MediaStore.MediaColumns.RELATIVE_PATH, "Download/");
            Uri uri = c.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
            if (uri == null) return;
            try (OutputStream os = c.getContentResolver().openOutputStream(uri)) {
                if (os != null) os.write(text.getBytes(StandardCharsets.UTF_8));
            }
        } catch (Throwable ignored) {
        }
    }
}
