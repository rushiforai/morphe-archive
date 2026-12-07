package app.template.extension.micunblock;

import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.lang.reflect.Method;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import rikka.shizuku.Shizuku;

/**
 * Unblocks the microphone (Android's "Microphone access" privacy toggle) when Gboard's voice typing
 * starts and blocks it again when it ends, by running {@code cmd sensor_privacy enable|disable}
 * through Shizuku.
 *
 * Called from two hooks added by the patch: the handler of Gboard's voice key (onVoiceKey) and the
 * "dictating state changed" callback (onDictating). Never throws into Gboard.
 */
public final class MicUnblockRuntime {
    private static final String TAG = "MicUnblock";

    /** Key code of Gboard's voice typing key (LAUNCH_VOICE_IME) and of STOP_VOICE_IME. */
    private static final int KEY_LAUNCH_VOICE = -10042;
    private static final int KEY_STOP_VOICE = -10066;

    /** If dictation never starts after the key was tapped, block the microphone again after this. */
    private static final long LAUNCH_TIMEOUT_MS = 20_000L;
    /** Wait a little after dictation ends so a quick restart does not flip the toggle twice. */
    private static final long REBLOCK_DELAY_MS = 1_500L;

    private static final int PERMISSION_REQUEST_CODE = 4217;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    // One thread, so unblock / block commands always run in the order they were requested.
    private static final ExecutorService EXEC = Executors.newSingleThreadExecutor();

    private static volatile boolean dictating;
    private static volatile boolean micUnblocked;
    private static volatile boolean launchPending;
    private static boolean permissionAsked;
    private static boolean listenerAdded;

    private static final Runnable REBLOCK = () -> {
        if (!dictating) {
            launchPending = false;
            enqueue(true);
        }
    };

    private MicUnblockRuntime() {
    }

    /** Hook in the handler of Gboard's key events: keyCode is the code of the pressed key. */
    public static void onVoiceKey(int keyCode) {
        try {
            if (keyCode == KEY_LAUNCH_VOICE) {
                MAIN.removeCallbacks(REBLOCK);
                launchPending = true;
                enqueue(false);
                MAIN.postDelayed(REBLOCK, LAUNCH_TIMEOUT_MS);
            } else if (keyCode == KEY_STOP_VOICE) {
                scheduleReblock();
            }
        } catch (Throwable t) {
            Log.w(TAG, "onVoiceKey failed", t);
        }
    }

    /** Hook in Gboard's "dictating state changed" callback. */
    public static void onDictating(boolean on) {
        try {
            dictating = on;
            MAIN.removeCallbacks(REBLOCK);
            if (on) {
                launchPending = false;
                if (!micUnblocked) {
                    enqueue(false);
                }
            } else {
                scheduleReblock();
            }
        } catch (Throwable t) {
            Log.w(TAG, "onDictating failed", t);
        }
    }

    private static void scheduleReblock() {
        MAIN.removeCallbacks(REBLOCK);
        MAIN.postDelayed(REBLOCK, REBLOCK_DELAY_MS);
    }

    private static void enqueue(boolean block) {
        EXEC.execute(() -> {
            try {
                if (setBlocked(block)) {
                    micUnblocked = !block;
                }
            } catch (Throwable t) {
                Log.w(TAG, "command failed", t);
            }
        });
    }

    /** Returns true when the command ran. Asks Shizuku for permission the first time. */
    private static boolean setBlocked(boolean block) throws Exception {
        if (!Shizuku.pingBinder() || Shizuku.isPreV11()) {
            Log.w(TAG, "Shizuku is not running");
            return false;
        }
        if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
            if (!permissionAsked) {
                permissionAsked = true;
                if (!listenerAdded) {
                    listenerAdded = true;
                    Shizuku.addRequestPermissionResultListener((code, result) -> {
                        if (code == PERMISSION_REQUEST_CODE
                                && result == PackageManager.PERMISSION_GRANTED
                                && (dictating || launchPending)) {
                            enqueue(false);
                        }
                    });
                }
                Shizuku.requestPermission(PERMISSION_REQUEST_CODE);
            }
            return false;
        }

        String[] cmd = {
                "cmd", "sensor_privacy", block ? "enable" : "disable",
                String.valueOf(android.os.Process.myUid() / 100000), "microphone"
        };
        // Shizuku.newProcess is private in the 13.x API, but still works through reflection.
        Method newProcess = Shizuku.class.getDeclaredMethod(
                "newProcess", String[].class, String[].class, String.class);
        newProcess.setAccessible(true);
        java.lang.Process process = (java.lang.Process) newProcess.invoke(null, cmd, null, null);
        int exit = process.waitFor();
        Log.i(TAG, (block ? "block" : "unblock") + " microphone, exit=" + exit);
        return exit == 0;
    }
}
