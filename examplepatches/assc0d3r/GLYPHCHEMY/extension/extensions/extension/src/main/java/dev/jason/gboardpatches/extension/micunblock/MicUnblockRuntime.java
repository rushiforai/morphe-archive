package dev.jason.gboardpatches.extension.micunblock;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

import rikka.shizuku.Shizuku;

/**
 * Opt-in "Auto unblock microphone" for voice typing.
 *
 * <p>When a dictation starts while the system microphone privacy toggle is on, this asks Shizuku
 * to disable that toggle, remembers that <em>we</em> did it, and reblocks the microphone when
 * dictation ends (or after a 20 s safety timeout). A microphone the user had already unblocked is
 * never touched, so this can not leave the device muted for other apps.</p>
 */
public final class MicUnblockRuntime {
    public static final String PREF_KEY_ENABLED = "pref_mic_unblock_enabled";
    public static final boolean DEFAULT_ENABLED = false;

    public static final int STATE_UNAVAILABLE = 0;
    public static final int STATE_PERMISSION_REQUIRED = 1;
    public static final int STATE_READY = 2;

    private static final int REQUEST_CODE = 4701;
    private static final long RESTORE_TIMEOUT_MS = 20_000L;
    private static final int MICROPHONE_SENSOR = 1;
    private static final Object LOCK = new Object();

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();
    private static final Runnable RESTORE = MicUnblockRuntime::stop;
    private static final MicUnblockGate GATE = new MicUnblockGate();

    private static Runnable pendingPermissionRefresh;
    private static boolean permissionListenerRegistered;
    private static final Shizuku.OnRequestPermissionResultListener PERMISSION_RESULT =
            (requestCode, grantResult) -> {
                if (requestCode != REQUEST_CODE) {
                    return;
                }
                Runnable refresh;
                synchronized (LOCK) {
                    refresh = pendingPermissionRefresh;
                    pendingPermissionRefresh = null;
                }
                if (refresh != null) {
                    MAIN.post(refresh);
                }
            };

    private MicUnblockRuntime() {
    }

    /** Called from Gboard's voice-key handler; -10042 starts dictation, -10066 stops it. */
    public static void onVoiceKey(int keyCode) {
        if (keyCode == -10042) {
            start();
        } else if (keyCode == -10066) {
            stop();
        }
    }

    /** Called from Gboard's "dictating state changed" callback. */
    public static void onDictating(boolean dictating) {
        if (dictating) {
            start();
        } else {
            stop();
        }
    }

    public static boolean isEnabled(Context context) {
        return GboardPatchesSettings.readRuntimeSetting(
                context,
                preferences -> preferences.getBoolean(PREF_KEY_ENABLED, DEFAULT_ENABLED),
                DEFAULT_ENABLED);
    }

    public static boolean writeEnabled(Context context, boolean enabled) {
        android.content.SharedPreferences preferences =
                GboardPatchesSettings.preferencesOrNull(context);
        if (preferences == null) {
            return false;
        }
        try {
            return preferences.edit().putBoolean(PREF_KEY_ENABLED, enabled).commit();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static int shizukuState() {
        try {
            if (Shizuku.getVersion() == 0) {
                return STATE_UNAVAILABLE;
            }
            return Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
                    ? STATE_READY
                    : STATE_PERMISSION_REQUIRED;
        } catch (Throwable ignored) {
            return STATE_UNAVAILABLE;
        }
    }

    /**
     * Requests Shizuku access and runs {@code onResult} on the main thread once the permission
     * dialog reports back, so the settings screen can rebuild its status without being reopened.
     */
    public static boolean requestPermission(Context context, Runnable onResult) {
        if (findActivity(context) == null) {
            return false;
        }
        synchronized (LOCK) {
            if (pendingPermissionRefresh != null) {
                return true;
            }
            pendingPermissionRefresh = onResult;
        }
        try {
            synchronized (LOCK) {
                if (!permissionListenerRegistered) {
                    Shizuku.addRequestPermissionResultListener(PERMISSION_RESULT);
                    permissionListenerRegistered = true;
                }
            }
            Shizuku.requestPermission(REQUEST_CODE);
            return true;
        } catch (Throwable ignored) {
            synchronized (LOCK) {
                pendingPermissionRefresh = null;
            }
            return false;
        }
    }

    private static Activity findActivity(Context context) {
        Context current = context;
        while (current instanceof ContextWrapper) {
            if (current instanceof Activity) {
                return (Activity) current;
            }
            current = ((ContextWrapper) current).getBaseContext();
        }
        return current instanceof Activity ? (Activity) current : null;
    }

    public static void start() {
        // Reserve before the settings/Shizuku checks so a stop arriving immediately after this
        // call invalidates the start even while those checks are still running.
        long token = GATE.beginStart();
        if (token == MicUnblockGate.START_ALREADY_UNBLOCKED) {
            scheduleRestoreIfOwned();
            return;
        }
        if (token == MicUnblockGate.START_IN_FLIGHT) {
            return;
        }
        Context context = applicationContext();
        if (context == null || !isEnabled(context) || shizukuState() != STATE_READY) {
            GATE.failStart(token);
            return;
        }
        IO.execute(() -> {
            boolean unblocked = false;
            try {
                if (!GATE.isStartCurrent(token)) {
                    return;
                }
                Boolean blocked = isMicrophoneBlocked(context);
                if (blocked == null || !blocked) {
                    GATE.failStart(token);
                    return;
                }
                if (!GATE.isStartCurrent(token)) {
                    return;
                }
                if (!setMicrophoneBlocked(false)) {
                    GATE.failStart(token);
                    return;
                }
                unblocked = true;
                if (!GATE.completeUnblock(token)) {
                    // stop() ran while the unblock command was in flight; undo it now rather
                    // than waiting for the 20 s safety timeout.
                    restoreAfterCancelledStart();
                    unblocked = false;
                    return;
                }
                scheduleRestoreIfOwned();
            } catch (Throwable ignored) {
                if (unblocked) {
                    restoreAfterCancelledStart();
                }
                GATE.failStart(token);
            }
        });
    }

    public static void stop() {
        boolean restore;
        synchronized (LOCK) {
            MAIN.removeCallbacks(RESTORE);
            restore = GATE.beginStop();
        }
        if (!restore) {
            return;
        }
        IO.execute(() -> {
            try {
                setMicrophoneBlocked(true);
            } catch (Throwable ignored) {
                // The 20 s timeout or the next stop will try again.
            }
        });
    }

    private static void scheduleRestoreIfOwned() {
        synchronized (LOCK) {
            if (!GATE.isUnblockedByUs()) {
                return;
            }
            MAIN.removeCallbacks(RESTORE);
            MAIN.postDelayed(RESTORE, RESTORE_TIMEOUT_MS);
        }
    }

    /**
     * Reblocks after a start lost the race. If the shell command fails, keep ownership so the
     * 20 s timeout (or a later stop) retries instead of leaving the toggle off indefinitely.
     */
    private static void restoreAfterCancelledStart() {
        try {
            if (setMicrophoneBlocked(true)) {
                return;
            }
        } catch (Throwable ignored) {
            // Fall through to the retry path.
        }
        GATE.claimForRestoreRetry();
        scheduleRestoreIfOwned();
    }

    /**
     * Reads the system microphone privacy state. Returns null when it cannot be determined, in
     * which case the caller leaves the toggle alone rather than guessing.
     */
    private static Boolean isMicrophoneBlocked(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return null;
        }
        try {
            Object manager = context.getSystemService("sensor_privacy");
            if (manager != null) {
                Method method = manager.getClass().getMethod(
                        "isSensorPrivacyEnabled", int.class);
                method.setAccessible(true);
                Object value = method.invoke(manager, MICROPHONE_SENSOR);
                if (value instanceof Boolean) {
                    return (Boolean) value;
                }
            }
        } catch (Throwable ignored) {
            // Fall through to the shell query.
        }
        String dump = runShell("dumpsys sensor_privacy").output;
        if (dump == null) {
            return null;
        }
        String lower = dump.toLowerCase(Locale.ROOT);
        int index = lower.indexOf("microphone");
        while (index >= 0) {
            String window = lower.substring(index, Math.min(lower.length(), index + 240));
            int trueAt = window.indexOf("true");
            int falseAt = window.indexOf("false");
            if (trueAt >= 0 || falseAt >= 0) {
                return falseAt < 0 || (trueAt >= 0 && trueAt < falseAt);
            }
            index = lower.indexOf("microphone", index + 1);
        }
        return null;
    }

    private static boolean setMicrophoneBlocked(boolean block) {
        String action = block ? "enable" : "disable";
        // UserHandle.myUserId() is missing from the stub android.jar this module compiles
        // against; the uid's user prefix is the same id the shell command expects.
        int userId = android.os.Process.myUid() / 100000;
        String command = "cmd sensor_privacy " + action + " " + userId + " microphone";
        return runShell(command).exitCode == 0;
    }

    private static ShellResult runShell(String command) {
        Process process = null;
        try {
            Method newProcess = Shizuku.class.getDeclaredMethod(
                    "newProcess", String[].class, String[].class, String.class);
            newProcess.setAccessible(true);
            process = (Process) newProcess.invoke(
                    null, new String[]{"sh", "-c", command}, null, null);
            if (process == null) {
                return new ShellResult(-1, null);
            }
            String output = read(process.getInputStream());
            read(process.getErrorStream());
            return new ShellResult(process.waitFor(), output);
        } catch (Throwable ignored) {
            return new ShellResult(-1, null);
        } finally {
            if (process != null) {
                try {
                    process.destroy();
                } catch (Throwable ignored) {
                    // Nothing to clean up.
                }
            }
        }
    }

    private static String read(InputStream input) {
        try {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[4 * 1024];
            int count;
            while ((count = input.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }
            return output.toString(StandardCharsets.UTF_8.name());
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Context applicationContext() {
        try {
            Class<?> activityThread = Class.forName("android.app.ActivityThread");
            Method current = activityThread.getDeclaredMethod("currentApplication");
            current.setAccessible(true);
            Object application = current.invoke(null);
            return application instanceof Context ? (Context) application : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static final class ShellResult {
        final int exitCode;
        final String output;

        ShellResult(int exitCode, String output) {
            this.exitCode = exitCode;
            this.output = output;
        }
    }
}
