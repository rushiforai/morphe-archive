package app.dutchpharaoh.extension.gearslip;

import android.os.SystemClock;
import android.util.Log;

/**
 * Some cars press Play (KEYCODE_MEDIA_PLAY) themselves after connecting, whatever their own
 * resume setting says. That key is ignored at the start of a connection, until the driver touches
 * the screen. Play/pause (KEYCODE_MEDIA_PLAY_PAUSE), the steering wheel's usual key, is left alone.
 */
@SuppressWarnings("unused")
public final class NoCarAutoplayPatch {
    private static final int KEYCODE_MEDIA_PLAY = 126;
    private static final long WINDOW_MS = 30_000;

    private static volatile long connectedAt = -1;
    private static volatile boolean touched;

    private NoCarAutoplayPatch() {
    }

    public static void connected() {
        connectedAt = SystemClock.elapsedRealtime();
        touched = false;
    }

    public static void touched() {
        touched = true;
    }

    /** True to drop the key: a Play from the car early in a connection, before any touch. */
    public static boolean ignore(int keyCode) {
        if (keyCode != KEYCODE_MEDIA_PLAY || touched || connectedAt < 0) return false;
        long since = SystemClock.elapsedRealtime() - connectedAt;
        if (since > WINDOW_MS) return false;
        log("keys: ignored the car's Play " + (since / 1000) + "s after connecting (no autoplay)");
        return true;
    }

    private static long lastLog;

    private static void log(String message) {
        // Down and up come together: one line per press.
        long now = SystemClock.elapsedRealtime();
        if (now - lastLog < 1000) return;
        lastLog = now;
        Log.i("DutchPharaoh", message);
        try {
            Class.forName("app.seb3thehacker.gearslip.GearslipLog")
                    .getMethod("write", String.class, String.class, String.class)
                    .invoke(null, "I", message, "APP");
        } catch (Throwable ignored) {
        }
    }
}
