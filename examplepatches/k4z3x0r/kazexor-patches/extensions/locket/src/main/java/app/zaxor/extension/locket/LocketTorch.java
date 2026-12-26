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
    private static boolean lit;

    private LocketTorch() {}

    /** Called for each camera state the app computes; the delay lets a new camera finish binding. */
    static void follow(Object camera, String[] names) {
        if (camera == null || names == null || names.length != 4) return;
        boolean wanted = LocketSettings.preset(LocketSettings.UiFlag.TORCH) && !LocketSettings.isMasterPaused();
        if (!wanted && !lit) return;
        lit = wanted;
        WeakReference<Object> ref = new WeakReference<>(camera);
        new Handler(Looper.getMainLooper()).postDelayed(
                () -> set(ref.get(), names[1], names[2], names[3], wanted), 400);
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
