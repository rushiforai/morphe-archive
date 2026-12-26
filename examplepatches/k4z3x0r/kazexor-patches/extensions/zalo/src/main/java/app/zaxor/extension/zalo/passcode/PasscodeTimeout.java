/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.passcode;

import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;

/**
 * "When app closes or screen turns off" passcode grace option. The patch adds that option to
 * Zalo's passcode timeout list with the value {@link Integer#MAX_VALUE}, so leaving Zalo for a
 * while never relocks it by time alone. Zalo already locks after the process dies; this class adds
 * the screen-off half: when the screen turns off and that option is selected, Zalo is locked as if
 * it had been left long ago, so its own grace checks keep it locked.
 *
 * <p>Any other timeout choice leaves Zalo's behavior untouched.
 */
public final class PasscodeTimeout {
    private static final String TAG = "PasscodeTimeout";

    /** The grace value stored for the "When app closes or screen turns off" option. */
    static final int LOCK_ON_SCREEN_OFF = Integer.MAX_VALUE;

    // Owned by the main looper; set only after the registration succeeds.
    private static boolean registered;

    private PasscodeTimeout() { }

    /** Called from {@code MainApplication.attachBaseContext}, in every process; does nothing outside the main one. */
    public static void install(Context context) {
        try {
            if (!(context instanceof Application) || !isMainProcess(context)) return;
            final Application application = (Application) context;
            // Registered once the application has finished attaching, from the main thread.
            new Handler(Looper.getMainLooper()).post(() -> register(application));
        } catch (Throwable failure) {
            ZaxorLog.swallowed(Patch.PASSCODE_RELOCK_GRACE, TAG, "install failed", failure);
        }
    }

    private static void register(Application application) {
        if (registered) return;
        try {
            IntentFilter filter = new IntentFilter(Intent.ACTION_SCREEN_OFF);
            BroadcastReceiver receiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    if (intent != null && Intent.ACTION_SCREEN_OFF.equals(intent.getAction())) onScreenOff();
                }
            };
            // SCREEN_OFF is a system broadcast; not-exported receivers still get it.
            if (Build.VERSION.SDK_INT >= 33) {
                Receiver33.register(application, receiver, filter);
            } else {
                application.registerReceiver(receiver, filter);
            }
            registered = true;
        } catch (Throwable failure) {
            ZaxorLog.swallowed(Patch.PASSCODE_RELOCK_GRACE, TAG, "screen-off receiver not registered", failure);
        }
    }

    private static final class Receiver33 {
        static void register(Application application, BroadcastReceiver receiver, IntentFilter filter) {
            application.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED);
        }
    }

    private static void onScreenOff() {
        try {
            Hits.passcodeRelockGrace();
            if (!PasscodeBridge.enabled()) return;
            if (PasscodeBridge.grace() != LOCK_ON_SCREEN_OFF) return;
            if (PasscodeBridge.skipLock()) return;
            PasscodeBridge.lockNow();
            ZaxorLog.d(Patch.PASSCODE_RELOCK_GRACE, TAG, "locked on screen off");
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.PASSCODE_RELOCK_GRACE, TAG, "screen-off lock failed", failure);
        }
    }

    private static boolean isMainProcess(Context context) {
        String process = null;
        if (Build.VERSION.SDK_INT >= 28) {
            process = ProcessName28.current();
        } else {
            try (FileInputStream in = new FileInputStream("/proc/self/cmdline")) {
                byte[] buffer = new byte[256];
                int length = in.read(buffer);
                int end = 0;
                while (end < length && buffer[end] != 0) end++;
                if (end > 0 && end < length) {
                    process = new String(buffer, 0, end, StandardCharsets.UTF_8);
                }
            } catch (IOException | RuntimeException failure) {
                ZaxorLog.swallowedOnce(Patch.PASSCODE_RELOCK_GRACE, TAG, "process name unavailable", failure);
            }
        }
        return matchesMainProcess(context.getPackageName(), process);
    }

    static boolean matchesMainProcess(String packageName, String processName) {
        return packageName != null && !packageName.isEmpty() && packageName.equals(processName);
    }

    private static final class ProcessName28 {
        static String current() { return Application.getProcessName(); }
    }
}
