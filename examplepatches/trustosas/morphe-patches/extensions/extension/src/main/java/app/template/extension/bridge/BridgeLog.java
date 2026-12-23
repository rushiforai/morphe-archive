package app.template.extension.bridge;

import android.content.Context;
import android.util.Log;

import java.io.File;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * TEMPORARY diagnostics. Some ROMs drop app log lines, so every line is also appended to
 * weather_bridge.log in the app's external files directory, which the shell can read.
 */
public final class BridgeLog {

    private static final String TAG = "WeatherBridge";
    private static final String FILE = "weather_bridge.log";
    private static final long MAX_BYTES = 100_000L;

    private static final List<String> pending = new ArrayList<>();
    private static volatile Context appContext;

    private BridgeLog() {
    }

    public static synchronized void init(Context context) {
        if (context == null || appContext != null) {
            return;
        }
        Context app = context.getApplicationContext();
        appContext = app != null ? app : context;
        for (String line : pending) {
            write(line);
        }
        pending.clear();
    }

    public static void log(String message, Throwable error) {
        log(message + (error == null ? "" : " :: " + error));
    }

    public static synchronized void log(String message) {
        Log.w(TAG, message);
        String line = new SimpleDateFormat("HH:mm:ss.SSS", Locale.US).format(new Date())
            + " [" + android.os.Process.myPid() + "] " + message;
        if (appContext == null) {
            if (pending.size() < 50) {
                pending.add(line);
            }
            return;
        }
        write(line);
    }

    private static void write(String line) {
        try {
            File dir = appContext.getExternalFilesDir(null);
            if (dir == null) {
                dir = appContext.getFilesDir();
            }
            File file = new File(dir, FILE);
            if (file.length() > MAX_BYTES) {
                file.delete();
            }
            try (FileWriter writer = new FileWriter(file, true)) {
                writer.write(line + "\n");
            }
        } catch (Throwable ignored) {
            // Diagnostics must never break the app.
        }
    }
}
