package dev.jason.gboardpatches.extension.diagnostic;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;

import java.io.PrintWriter;
import java.io.StringWriter;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

public final class CrashRecorder {

    private static final String PREFS = "glyphchemy_crash";
    private static final String KEY = "last";

    private static final int LIMIT = 3500;
    private static final int HEAD = 2300;
    private static final int TAIL = 1100;

    private static volatile boolean installed;

    private CrashRecorder() {
    }

    public static synchronized void install(Context context) {
        try {
            if (installed || context == null) {
                return;
            }
            Context app = context.getApplicationContext();
            if (app == null) {
                app = context;
            }
            deliver(app);
            Thread.setDefaultUncaughtExceptionHandler(
                    handler(app, Thread.getDefaultUncaughtExceptionHandler()));
            installed = true;
        } catch (Throwable oops) {
        }
    }

    public static Thread.UncaughtExceptionHandler handler(
            Context context, Thread.UncaughtExceptionHandler previous) {
        return new Recorder(context, previous);
    }

    private static final class Recorder implements Thread.UncaughtExceptionHandler {
        private final Context context;
        private final Thread.UncaughtExceptionHandler previous;

        Recorder(Context context, Thread.UncaughtExceptionHandler previous) {
            this.context = context;
            this.previous = previous;
        }

        @Override
        public void uncaughtException(Thread thread, Throwable error) {
            try {
                record(context, describe(thread, error));
            } catch (Throwable oops) {
            }
            if (previous != null) {
                previous.uncaughtException(thread, error);
            }
        }
    }

    public static String describe(Thread thread, Throwable error) {
        StringWriter buffer = new StringWriter();
        PrintWriter writer = new PrintWriter(buffer);
        writer.print("GLYPHCHEMY crash report\nthread: ");
        writer.println(thread == null ? "?" : thread.getName());
        if (error == null) {
            writer.println("(no exception)");
        } else {
            error.printStackTrace(writer);
        }
        writer.flush();
        String text = buffer.toString();
        if (text.length() <= LIMIT) {
            return text;
        }
        return text.substring(0, HEAD) + "\n... (middle omitted) ...\n"
                + text.substring(text.length() - TAIL);
    }

    public static void record(Context context, String report) {
        SharedPreferences preferences = GboardPatchesSettings.openPreferences(context, PREFS);
        if (preferences != null) {
            preferences.edit().putString(KEY, report).commit();
        }
    }

    public static boolean deliver(Context context) {
        try {
            SharedPreferences prefs = GboardPatchesSettings.openPreferences(context, PREFS);
            if (prefs == null) {
                return false;
            }
            String report = prefs.getString(KEY, null);
            if (report == null) {
                return false;
            }
            Object service = context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (!(service instanceof ClipboardManager)) {
                return false;
            }
            ((ClipboardManager) service).setPrimaryClip(ClipData.newPlainText("GLYPHCHEMY crash", report));
            return prefs.edit().remove(KEY).commit();
        } catch (Throwable oops) {
            return false;
        }
    }
}
