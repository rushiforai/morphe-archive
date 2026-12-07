// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/SoundCloudLogger.java
// Java / Android API 26+ / Bounded in-memory diagnostic ring buffer + Android Logcat mirror

package app.zaxor.extension.soundcloud;

import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.Locale;

public final class SoundCloudLogger {

    private static final String TAG = "ZaxorSoundCloud";
    private static final int MAX_ENTRIES = 250;
    private static final ArrayDeque<String> RING = new ArrayDeque<>(MAX_ENTRIES);

    private SoundCloudLogger() {
    }

    public static void info(String message) {
        record("I", message, null);
        try {
            Log.i(TAG, message);
        } catch (Throwable ignored) {
        }
    }

    public static void warn(String message, Throwable error) {
        record("W", message, error);
        try {
            if (error != null) {
                Log.w(TAG, message, error);
            } else {
                Log.w(TAG, message);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void error(String message, Throwable error) {
        record("E", message, error);
        try {
            if (error != null) {
                Log.e(TAG, message, error);
            } else {
                Log.e(TAG, message);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void record(String level, String message, Throwable error) {
        String ts = new SimpleDateFormat("HH:mm:ss", Locale.ROOT).format(new Date());
        StringBuilder line = new StringBuilder(96);
        line.append('[').append(ts).append("] ").append(level).append(": ").append(message);
        if (error != null) {
            line.append(" (").append(error.getClass().getSimpleName());
            if (error.getMessage() != null && !error.getMessage().isEmpty()) {
                line.append(": ").append(error.getMessage());
            }
            line.append(')');
        }
        synchronized (RING) {
            if (RING.size() >= MAX_ENTRIES) {
                RING.removeFirst();
            }
            RING.addLast(line.toString());
        }
    }

    public static String dump() {
        StringBuilder sb = new StringBuilder();
        synchronized (RING) {
            if (RING.isEmpty()) {
                return "(no diagnostic entries yet)";
            }
            for (String entry : RING) {
                if (sb.length() > 0) {
                    sb.append('\n');
                }
                sb.append(entry);
            }
        }
        return sb.toString();
    }

    public static void clear() {
        synchronized (RING) {
            RING.clear();
        }
    }
}
