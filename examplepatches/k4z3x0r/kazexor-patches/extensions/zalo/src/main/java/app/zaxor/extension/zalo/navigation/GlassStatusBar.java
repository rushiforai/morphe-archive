/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.navigation;

import android.graphics.Color;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.Window;
import android.view.WindowInsetsController;
import android.view.WindowManager;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.WeakHashMap;

/** Main-thread ownership of only the status-bar properties written by Liquid Glass. */
final class GlassStatusBar {
    private static final int DRAWS_BAR = WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS;
    private static final WeakHashMap<Window, Lease> WINDOWS = new WeakHashMap<>();

    private GlassStatusBar() { }

    static void apply(Window window, View anchor, boolean light) {
        Lease lease = WINDOWS.get(window);
        if (lease == null) {
            lease = new Lease(window);
            WINDOWS.put(window, lease);
        }
        lease.bind(anchor);
        lease.update(window, light);
    }

    static void restore(Window window) {
        Lease lease = WINDOWS.remove(window);
        if (lease != null) {
            lease.bind(null);
            lease.restore(window);
        }
    }

    static void restoreAll() {
        for (Window window : new ArrayList<>(WINDOWS.keySet())) {
            if (window == null) continue;
            try {
                restore(window);
            } catch (RuntimeException | LinkageError ignored) {
                // A destroyed window must not prevent other live windows from restoring.
            }
        }
    }

    private static final class Lease implements View.OnAttachStateChangeListener {
        private final WeakReference<Window> window;
        private WeakReference<View> owner = new WeakReference<>(null);
        private Integer originalColor;
        private boolean addedDrawFlag;
        private Boolean originalLight;
        private Boolean appliedLight;

        Lease(Window window) { this.window = new WeakReference<>(window); }

        void bind(View anchor) {
            View previous = owner.get();
            if (previous == anchor) return;
            if (previous != null) previous.removeOnAttachStateChangeListener(this);
            owner = new WeakReference<>(anchor);
            if (anchor != null) anchor.addOnAttachStateChangeListener(this);
        }

        void update(Window target, boolean light) {
            int color = target.getStatusBarColor();
            if (color != Color.TRANSPARENT) originalColor = color;
            if ((target.getAttributes().flags & DRAWS_BAR) == 0) {
                target.addFlags(DRAWS_BAR);
                addedDrawFlag = true;
            }
            if (color != Color.TRANSPARENT) target.setStatusBarColor(Color.TRANSPARENT);

            Boolean current = lightAppearance(target);
            if (current == null) return;
            if (!current.equals(appliedLight)) {
                originalLight = null; // A different screen or theme now owns the light-icons bit.
                appliedLight = null;
            }
            if (current == light) return;
            if (originalLight == null) originalLight = current;
            setLightAppearance(target, light);
            appliedLight = lightAppearance(target);
        }

        void restore(Window target) {
            if (target.getStatusBarColor() == Color.TRANSPARENT) {
                if (originalColor != null) target.setStatusBarColor(originalColor);
                if (addedDrawFlag && (target.getAttributes().flags & DRAWS_BAR) != 0) target.clearFlags(DRAWS_BAR);
            }
            if (originalLight != null && appliedLight != null && appliedLight.equals(lightAppearance(target)))
                setLightAppearance(target, originalLight);
        }

        @Override public void onViewAttachedToWindow(View view) { }

        @Override public void onViewDetachedFromWindow(View view) {
            // Let another visible glass surface claim the same window during this transition.
            new Handler(Looper.getMainLooper()).post(() -> {
                Window target = window.get();
                if (target == null || WINDOWS.get(target) != this || owner.get() != view || view.isAttachedToWindow())
                    return;
                try {
                    GlassStatusBar.restore(target);
                } catch (RuntimeException | LinkageError ignored) { }
            });
        }
    }

    private static Boolean lightAppearance(Window window) {
        if (Build.VERSION.SDK_INT >= 30) return Api30.read(window);
        return (window.getDecorView().getSystemUiVisibility() & View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR) != 0;
    }

    private static void setLightAppearance(Window window, boolean light) {
        if (Build.VERSION.SDK_INT >= 30) {
            Api30.write(window, light);
        } else {
            View decor = window.getDecorView();
            int flags = decor.getSystemUiVisibility();
            int mask = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            decor.setSystemUiVisibility(light ? flags | mask : flags & ~mask);
        }
    }

    private static final class Api30 {
        private static final int MASK = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS;

        static Boolean read(Window window) {
            WindowInsetsController controller = window.getInsetsController();
            return controller == null ? null : (controller.getSystemBarsAppearance() & MASK) != 0;
        }

        static void write(Window window, boolean light) {
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) controller.setSystemBarsAppearance(light ? MASK : 0, MASK);
        }
    }
}
