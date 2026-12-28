/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.os.Handler;
import android.os.Looper;
import app.zaxor.aurora.AuroraReflectCache;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;

/** Keeps the flashlight on for the live camera. Member names are resolved when the APK is patched. */
final class LocketTorch {
    private static WeakReference<Object> current = new WeakReference<>(null);
    private static String[] path;
    private static Runnable pending;
    private static boolean lit;

    private LocketTorch() {}

    static synchronized void stop() {
        if (pending != null) new Handler(Looper.getMainLooper()).removeCallbacks(pending);
        pending = null;
        if (lit && path != null) set(current.get(), path[1], path[2], path[3], false);
        lit = false;
        current.clear();
    }

    private static boolean wanted() {
        return LocketRuntime.foregroundActivity() != null && (LocketSettings.isApplied(LocketPatchFeature.KEEP_FLASH)
                ? LocketSettings.isActive(LocketPatchFeature.KEEP_FLASH)
                : LocketSettings.preset(LocketSettings.UiFlag.TORCH));
    }

    static synchronized void follow(Object camera, String[] names) {
        if (camera == null || names == null || names.length != 4 || !wanted()) { stop(); return; }
        if (current.get() != camera) stop();
        if (pending != null) return;
        current = new WeakReference<>(camera);
        path = names;
        pending = new Runnable() {
            @Override public void run() {
                synchronized (LocketTorch.class) {
                    if (pending != this) return;
                    pending = null;
                    if (wanted()) lit = set(current.get(), names[1], names[2], names[3], true) || lit;
                }
            }
        };
        new Handler(Looper.getMainLooper()).postDelayed(pending, 400);
    }

    static boolean set(Object camera, String field, String getter, String method, boolean on) {
        if (camera == null) return false;
        Object bound = AuroraReflectCache.readField(camera, field);
        if (bound == null) return false;
        Object control = AuroraReflectCache.invoke(bound, getter);
        if (control == null) return false;
        Method torch = AuroraReflectCache.findPublicMethod(control.getClass(), method, boolean.class);
        if (torch == null) return false;
        try {
            torch.invoke(control, on);
            return true;
        } catch (ReflectiveOperationException | RuntimeException unavailable) {
            return false;
        }
    }
}
