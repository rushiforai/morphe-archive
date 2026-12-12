/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.app.Activity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Runtime ON/OFF controller for keeping the screen awake on MapsActivity
 * via standard Android FLAG_KEEP_SCREEN_ON (100% non-root).
 *
 * Tracks per-Window ownership so clearing only removes FLAG_KEEP_SCREEN_ON when Zaxor
 * itself applied it — preserving Google Maps' native keep-awake flag during active navigation.
 * Re-asserts the flag after cold-start initialization so Maps' own idle navigation teardown
 * cannot drop the user's explicit Keep Screen Awake preference.
 */
public final class MapsKeepAwake {
    private static final Map<Window, Boolean> APPLIED_WINDOWS =
            Collections.synchronizedMap(new WeakHashMap<Window, Boolean>());
    private static final Map<Window, Runnable> PENDING_REASSERTS =
            Collections.synchronizedMap(new WeakHashMap<Window, Runnable>());

    private MapsKeepAwake() {}

    public static void apply(Activity activity) {
        if (activity == null) return;
        try {
            Window window = activity.getWindow();
            if (window == null) return;
            ZaxorMapsPrefs.refresh(activity);
            cancelPending(window);
            if (ZaxorMapsPrefs.keepAwakePatched() && !ZaxorMapsPrefs.isMasterPaused() && ZaxorMapsPrefs.KEEP_AWAKE) {
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                APPLIED_WINDOWS.put(window, Boolean.TRUE);
                ZaxorMapsPrefs.recordHit("keep_awake.on");
                scheduleReassert(activity, window);
            } else if (Boolean.TRUE.equals(APPLIED_WINDOWS.remove(window))) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }
        } catch (Throwable ignored) {}
    }

    private static void scheduleReassert(Activity activity, Window window) {
        View decor = window.getDecorView();
        if (decor == null) return;
        final WeakReference<Activity> ref = new WeakReference<>(activity);
        Runnable task = () -> {
            Activity a = ref.get();
            if (a == null || a.isFinishing() || a.isDestroyed()) return;
            Window w = a.getWindow();
            if (w == null) return;
            if (ZaxorMapsPrefs.keepAwakePatched() && !ZaxorMapsPrefs.isMasterPaused() && ZaxorMapsPrefs.KEEP_AWAKE) {
                w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                APPLIED_WINDOWS.put(w, Boolean.TRUE);
            }
        };
        PENDING_REASSERTS.put(window, task);
        decor.postDelayed(task, 900L);
        decor.postDelayed(task, 2200L);
    }

    static void cancelPending(Activity activity) {
        if (activity == null) return;
        try {
            Window w = activity.getWindow();
            if (w != null) cancelPending(w);
        } catch (Throwable ignored) {}
    }

    private static void cancelPending(Window window) {
        Runnable prev = PENDING_REASSERTS.remove(window);
        if (prev != null) {
            View decor = window.getDecorView();
            if (decor != null) decor.removeCallbacks(prev);
        }
    }

    static boolean isAppliedForTest(Window window) {
        return Boolean.TRUE.equals(APPLIED_WINDOWS.get(window));
    }
}
