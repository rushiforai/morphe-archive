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
package me.toidicakhia.extension.azota;

import android.app.Activity;
import android.os.Looper;
import android.view.Window;
import java.lang.ref.WeakReference;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectMethod;

/**
 * Coordinates live {@code FLAG_SECURE} and screenshot/recording callback state
 * for Azota Student without retaining strong references to Activities or plugin instances.
 */
public final class AzotaScreenshotController {

    private static final int FLAG_SECURE = 0x2000;

    private static volatile boolean secureRequested;
    private static volatile WeakReference<Object> pluginRef = new WeakReference<>(null);
    private static volatile String registerMethodName;
    private static volatile String unregisterMethodName;

    private AzotaScreenshotController() {
    }

    public static void onSecureRequested(boolean secure) {
        secureRequested = secure;
    }

    public static boolean wasSecureRequested() {
        return secureRequested;
    }

    public static void registerPlugin(Object plugin, String registerMethod, String unregisterMethod) {
        pluginRef = new WeakReference<>(plugin);
        registerMethodName = registerMethod;
        unregisterMethodName = unregisterMethod;
    }

    public static void clearPlugin() {
        pluginRef = new WeakReference<>(null);
        registerMethodName = null;
        unregisterMethodName = null;
    }

    public static void applyFlagSecureState(Activity activity) {
        if (activity == null) {
            return;
        }
        Runnable task = () -> {
            try {
                if (activity.isFinishing() || activity.isDestroyed()) {
                    return;
                }
                Window window = activity.getWindow();
                if (window == null) {
                    return;
                }
                if (AzotaSettings.isBypassFlagSecureActive()) {
                    window.clearFlags(FLAG_SECURE);
                } else if (secureRequested) {
                    window.addFlags(FLAG_SECURE);
                }
            } catch (Throwable ignored) {
                // Ignore teardown window races.
            }
        };
        try {
            Looper main = Looper.getMainLooper();
            if (main != null && Looper.myLooper() != main) {
                activity.runOnUiThread(task);
                return;
            }
        } catch (RuntimeException ignored) {
            // Pure-JVM unit tests do not initialize Android Looper.
        }
        task.run();
    }

    public static boolean applyCaptureCallbackState() {
        Object plugin = pluginRef.get();
        if (plugin == null) {
            return false;
        }
        String targetMethod = AzotaSettings.isSuppressCaptureCallbacksActive()
                ? unregisterMethodName
                : registerMethodName;
        if (targetMethod == null || targetMethod.isEmpty()) {
            return false;
        }
        try {
            ReflectMethod method = Reflect.findDeclaredMethod(plugin.getClass(), targetMethod);
            if (method == null) {
                return false;
            }
            method.invoke(plugin);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static void resetForTest() {
        secureRequested = false;
        clearPlugin();
    }
}
