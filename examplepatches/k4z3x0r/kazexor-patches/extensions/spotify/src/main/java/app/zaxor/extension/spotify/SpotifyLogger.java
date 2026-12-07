// extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifyLogger.java
// Java / Android API 26+ / Ring-buffered diagnostics logger for Spotify X0R

package app.zaxor.extension.spotify;

import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public final class SpotifyLogger {

    public static final String TAG = "ZaxorSpotify";
    private static final int MAX_ENTRIES = 200;
    private static final ArrayDeque<String> RING = new ArrayDeque<>(MAX_ENTRIES);

    private SpotifyLogger() {
    }

    public static void info(String message) {
        record("I", message);
        try {
            Log.i(TAG, message);
        } catch (Throwable ignored) {
        }
    }

    public static void warn(String message) {
        record("W", message);
        try {
            Log.w(TAG, message);
        } catch (Throwable ignored) {
        }
    }

    public static void warn(String message, Throwable error) {
        String full = error == null ? message : message + " (" + error.getClass().getSimpleName() + ": " + error.getMessage() + ")";
        record("W", full);
        try {
            Log.w(TAG, message, error);
        } catch (Throwable ignored) {
        }
    }

    private static synchronized void record(String level, String message) {
        if (message == null) return;
        String ts = new SimpleDateFormat("HH:mm:ss.SSS", Locale.US).format(new Date());
        if (RING.size() >= MAX_ENTRIES) {
            RING.removeFirst();
        }
        RING.addLast(ts + " [" + level + "] " + message);
    }

    public static synchronized List<String> snapshot() {
        return new ArrayList<>(RING);
    }

    public static synchronized String dumpText() {
        if (RING.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (String line : RING) {
            sb.append(line).append('\n');
        }
        return sb.toString();
    }

    public static synchronized void clear() {
        RING.clear();
    }
}
