/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Handles brightness boost for Locket.

package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import java.lang.ref.WeakReference;
import me.toidicakhia.extension.locket.LocketSettings;

public final class LocketBrightnessBoost {

    private static final BrightnessState state = new BrightnessState();
    private static WeakReference<Activity> activityRef = new WeakReference<>(null);
    private static boolean cameraFocused;
    private static boolean foreground;

    private LocketBrightnessBoost() {}

    /** Called once from MainActivity.onCreate. */
    public static void install(Activity activity) {
        if (activity == null) return;
        Activity prior = activityRef.get();
        if (prior == activity) return;
        if (prior != null) restore(prior);
        activityRef = new WeakReference<>(activity);
        state.reset();
        cameraFocused = false;
        foreground = false;
        Application app = activity.getApplication();
        if (app == null) return;
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityCreated(Activity a, Bundle b) {}
            @Override public void onActivityStarted(Activity a) {}
            @Override public void onActivityResumed(Activity a) {
                if (a == activityRef.get()) {
                    foreground = true;
                    apply(a);
                }
            }
            @Override public void onActivityPaused(Activity a) {
                if (a == activityRef.get()) {
                    foreground = false;
                    apply(a);
                }
            }
            @Override public void onActivityStopped(Activity a) {}
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
            @Override public void onActivityDestroyed(Activity a) {
                if (a == activity) {
                    if (a == activityRef.get()) {
                        restore(a);
                        activityRef.clear();
                        cameraFocused = false;
                        foreground = false;
                    }
                    app.unregisterActivityLifecycleCallbacks(this);
                }
            }
        });
    }

    /** The home pager reports whether the camera composition page has focus. */
    public static void onCameraFocusChanged(boolean focused) {
        cameraFocused = focused;
        apply(activityRef.get());
    }

    public static void apply(Activity activity) {
        if (activity == null || activity != activityRef.get()) {
            return;
        }
        if (activity.isFinishing() || activity.isDestroyed()) {
            restore(activity);
            return;
        }
        update(activity, foreground && cameraFocused && !LocketSettings.isPaused()
                && LocketSettings.CAMERA_BRIGHTNESS_BOOST.get());
    }

    private static void restore(Activity activity) {
        update(activity, false);
    }

    private static void update(Activity activity, boolean enabled) {
        Window window = activity.getWindow();
        if (window == null) {
            return;
        }
        WindowManager.LayoutParams attributes = window.getAttributes();
        if (attributes == null) {
            return;
        }
        if (LocketAlwaysOnFlash.isFrontBrightnessOverrideActive()) return;
        if (!enabled && !state.isApplied()) return;
        attributes.screenBrightness = state.update(attributes.screenBrightness, enabled,
                LocketSettings.CAMERA_BRIGHTNESS_PERCENT.get());
        window.setAttributes(attributes);
    }

    static final class BrightnessState {
        private float previous = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
        private boolean applied;

        boolean isApplied() { return applied; }

        float update(float current, boolean enabled, int percent) {
            if (enabled) {
                if (!applied) {
                    previous = current;
                    applied = true;
                }
                return Math.max(1, Math.min(100, percent)) / 100f;
            }
            if (!applied) return current;
            applied = false;
            return previous;
        }

        void reset() {
            applied = false;
            previous = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
        }
    }
}
