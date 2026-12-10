/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.call;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.os.PowerManager;

import java.lang.ref.WeakReference;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;

/**
 * Whether the in-call screen (1-1 ZmInCallActivity or GroupCallActivity) is currently shown full screen: resumed, not in
 * Android picture-in-picture, and the display on. Tracked with Application activity-lifecycle
 * callbacks, so it covers the floating bubble, Home, app switch, another Zalo screen opened over
 * the call (ZmInCallActivity is singleInstance, so it is paused) and screen off/lock.
 */
final class CallScreen {
    private CallScreen() { }

    private static final String TAG = "CallScreen";
    static final String IN_CALL_ACTIVITY = "zm.voip.ui.incall.ZmInCallActivity";
    static final String GROUP_CALL_ACTIVITY = "zm.voip.ui.incall.GroupCallActivity";

    private static volatile boolean registered;
    private static volatile boolean resumed;
    private static volatile WeakReference<Activity> current = new WeakReference<>(null);

    /** Registers the lifecycle callbacks once; cheap after the first call. */
    static void ensureRegistered(Context context) {
        if (registered || context == null) return;
        synchronized (CallScreen.class) {
            if (registered) return;
            Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            if (!(app instanceof Application)) return;
            ((Application) app).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityCreated(Activity activity, Bundle state) {
                    if (isCallScreen(activity)) current = new WeakReference<>(activity);
                }

                @Override public void onActivityStarted(Activity activity) { }

                @Override public void onActivityResumed(Activity activity) {
                    if (!isCallScreen(activity)) return;
                    current = new WeakReference<>(activity);
                    resumed = true;
                }

                @Override public void onActivityPaused(Activity activity) {
                    if (isCallScreen(activity) && current.get() == activity) resumed = false;
                }

                @Override public void onActivityStopped(Activity activity) {
                    if (isCallScreen(activity) && current.get() == activity) resumed = false;
                }

                @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }

                @Override public void onActivityDestroyed(Activity activity) {
                    if (current.get() == activity) {
                        current = new WeakReference<>(null);
                        resumed = false;
                    }
                }
            });
            registered = true;
            ZaxorLog.d(Patch.CALL_RECORDING, TAG, "lifecycle tracking on");
        }
    }

    /** The in-call screen is being built (CallRecordingUi.attach); it is not resumed yet. */
    static void onAttach(Activity activity) {
        ensureRegistered(activity);
        if (activity != null && current.get() != activity) current = new WeakReference<>(activity);
    }

    private static boolean isCallScreen(Activity activity) {
        if (activity == null) return false;
        String name = activity.getClass().getName();
        return IN_CALL_ACTIVITY.equals(name) || GROUP_CALL_ACTIVITY.equals(name);
    }

    /** The group call screen (GroupCallActivity), which only exists during group calls. */
    static boolean isGroupCallScreen(Activity activity) {
        return activity != null && GROUP_CALL_ACTIVITY.equals(activity.getClass().getName());
    }

    /** The current in-call activity (1-1 or group), or null. */
    static Activity currentActivity() {
        return current.get();
    }

    /** True while the call screen is visible full screen. Call on the main thread. */
    static boolean isForeground(Context context) {
        Activity activity = current.get();
        if (!resumed || activity == null || activity.isFinishing()) return false;
        try {
            if (activity.isInPictureInPictureMode()) return false;
            PowerManager power = context == null ? null : (PowerManager) context.getSystemService(Context.POWER_SERVICE);
            return power == null || power.isInteractive();
        } catch (RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "call screen state check failed", failure);
            return true;
        }
    }
}
