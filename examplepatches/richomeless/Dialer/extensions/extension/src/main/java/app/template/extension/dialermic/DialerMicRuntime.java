package app.template.extension.dialermic;

import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.Looper;
import android.telecom.InCallService;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import rikka.shizuku.Shizuku;

/**
 * Unblocks the microphone (Android's "Microphone access" privacy toggle) when a call is added
 * (outgoing, or incoming while ringing) and blocks it again when the last call is gone, by running
 * {@code cmd sensor_privacy enable|disable} through Shizuku.
 *
 * Called from hooks the patch adds to InCallServiceImpl.onCallAdded / onCallRemoved.
 * Never throws into the Phone app.
 */
public final class DialerMicRuntime {
    private static final String TAG = "DialerMic";

    /** Wait after the last call ends so back-to-back calls do not flip the toggle twice. */
    private static final long REBLOCK_DELAY_MS = 1_500L;

    private static final int PERMISSION_REQUEST_CODE = 4218;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    // One thread, so unblock / block commands always run in the order they were requested.
    private static final ExecutorService EXEC = Executors.newSingleThreadExecutor();

    private static volatile boolean wantUnblocked;
    private static volatile WeakReference<InCallService> service;
    private static boolean permissionAsked;
    private static boolean listenerAdded;

    private static final Runnable REBLOCK = () -> {
        try {
            InCallService svc = service == null ? null : service.get();
            // Still has calls: keep the microphone unblocked.
            if (svc != null && !svc.getCalls().isEmpty()) {
                return;
            }
            wantUnblocked = false;
            enqueue(true);
        } catch (Throwable t) {
            Log.w(TAG, "reblock failed", t);
        }
    };

    private DialerMicRuntime() {
    }

    /** Hook at the start of InCallServiceImpl.onCallAdded. */
    public static void onCallAdded(InCallService svc) {
        try {
            service = new WeakReference<>(svc);
            MAIN.removeCallbacks(REBLOCK);
            wantUnblocked = true;
            enqueue(false);
        } catch (Throwable t) {
            Log.w(TAG, "onCallAdded failed", t);
        }
    }

    /** Hook at the start of InCallServiceImpl.onCallRemoved. */
    public static void onCallRemoved(InCallService svc) {
        try {
            service = new WeakReference<>(svc);
            // The removed call may still be in getCalls() right now, so check after a short delay.
            MAIN.removeCallbacks(REBLOCK);
            MAIN.postDelayed(REBLOCK, REBLOCK_DELAY_MS);
        } catch (Throwable t) {
            Log.w(TAG, "onCallRemoved failed", t);
        }
    }

    private static void enqueue(boolean block) {
        EXEC.execute(() -> {
            try {
                setBlocked(block);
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
                                && wantUnblocked) {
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
