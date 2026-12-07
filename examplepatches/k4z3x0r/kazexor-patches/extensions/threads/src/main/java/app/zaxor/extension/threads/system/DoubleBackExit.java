/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.extension.threads.system;

import android.app.Activity;
import android.os.Build;
import android.os.SystemClock;
import android.widget.Toast;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

import androidx.annotation.RequiresApi;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

import app.zaxor.extension.threads.settings.FamilyNames;
import app.zaxor.extension.threads.settings.Settings;
import app.zaxor.extension.threads.settings.SettingsStatus;
import app.zaxor.extension.threads.shared.L10n;
import app.zaxor.extension.threads.shared.Utils;
import app.zaxor.extension.threads.shared.diagnostics.HookStatus;

/**
 * Guards against accidental exit on the root BarcelonaActivity across both legacy {@code onBackPressed}
 * (Android 9-12) and Android 13+ Predictive Back ({@code OnBackInvokedCallback} when
 * {@code enableOnBackInvokedCallback=true}), requiring a double back press ONLY when no nested
 * Fragment or AndroidX/Compose {@code OnBackPressedDispatcher} callback will handle in-app back
 * navigation.
 */
public final class DoubleBackExit {
    private static final String MAIN_ACTIVITY = "com.instagram.barcelona.mainactivity.BarcelonaActivity";
    private static final long WINDOW_MS = 2000L;
    private static volatile long lastPressMs;
    private static final Map<Activity, Object> REGISTERED_API33 =
            Collections.synchronizedMap(new WeakHashMap<>());

    private DoubleBackExit() {
    }

    /**
     * Synchronizes the Android 13+ {@link OnBackInvokedCallback} on {@code BarcelonaActivity}
     * whenever the activity resumes or the toggle changes so Predictive Back honors Double-back to exit.
     */
    public static void syncBackInvokedCallback(Activity activity) {
        if (activity == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return;
        if (!MAIN_ACTIVITY.equals(activity.getClass().getName())) return;
        try {
            boolean want = SettingsStatus.doubleBackToExit()
                    && Utils.settingsReady()
                    && Settings.DOUBLE_BACK_TO_EXIT.get();
            if (want) {
                Api33BackGuard.register(activity);
            } else {
                Api33BackGuard.unregister(activity);
            }
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.DOUBLE_BACK_TO_EXIT, "syncBackInvokedCallback", t);
        }
    }

    public static void unregisterBackInvokedCallback(Activity activity) {
        if (activity == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return;
        try {
            Api33BackGuard.unregister(activity);
        } catch (Throwable ignored) {
        }
    }

    /** Returns true if this back press should be consumed instead of exiting. */
    public static boolean consumeBackPress(Activity activity) {
        if (activity == null) return false;
        try {
            if (!SettingsStatus.doubleBackToExit()) return false;
            if (!MAIN_ACTIVITY.equals(activity.getClass().getName())) return false;
            HookStatus.invoked(FamilyNames.DOUBLE_BACK_TO_EXIT);
            if (!Utils.settingsReady() || !Settings.DOUBLE_BACK_TO_EXIT.get()) return false;
            if (!activity.isTaskRoot()) return false;
            if (hasInAppBackNavigation(activity)) {
                lastPressMs = 0L;
                return false;
            }
            long now = SystemClock.elapsedRealtime();
            if (now - lastPressMs <= WINDOW_MS) {
                lastPressMs = 0L;
                return false;
            }
            lastPressMs = now;
            HookStatus.counted(FamilyNames.DOUBLE_BACK_TO_EXIT, "accidental exits prevented");
            Toast.makeText(activity, L10n.t(activity, "Press back again to exit Threads"), Toast.LENGTH_SHORT).show();
            return true;
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.DOUBLE_BACK_TO_EXIT, "onBackPressed", t);
            return false;
        }
    }

    /** Dispatches in-app back navigation cleanly when triggered from an API 33+ OnBackInvokedCallback. */
    @SuppressWarnings("deprecation")
    private static boolean dispatchInAppBack(Activity activity) {
        try {
            Method getDispatcher = activity.getClass().getMethod("getOnBackPressedDispatcher");
            Object dispatcher = getDispatcher.invoke(activity);
            if (dispatcher != null) {
                Method hasEnabled = dispatcher.getClass().getMethod("hasEnabledCallbacks");
                if (Boolean.TRUE.equals(hasEnabled.invoke(dispatcher))) {
                    Method onBack = dispatcher.getClass().getMethod("onBackPressed");
                    onBack.invoke(dispatcher);
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            Method getSupportFm = activity.getClass().getMethod("getSupportFragmentManager");
            Object sfm = getSupportFm.invoke(activity);
            if (sfm != null) {
                Method getCount = sfm.getClass().getMethod("getBackStackEntryCount");
                Object count = getCount.invoke(sfm);
                if (count instanceof Integer && (Integer) count > 0) {
                    Method pop = sfm.getClass().getMethod("popBackStack");
                    pop.invoke(sfm);
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            android.app.FragmentManager fm = activity.getFragmentManager();
            if (fm != null && fm.getBackStackEntryCount() > 0) {
                fm.popBackStack();
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private static final class Api33BackGuard {
        static void register(Activity activity) {
            if (REGISTERED_API33.containsKey(activity)) return;
            OnBackInvokedDispatcher dispatcher = activity.getOnBackInvokedDispatcher();
            if (dispatcher == null) return;
            OnBackInvokedCallback cb = () -> {
                if (hasInAppBackNavigation(activity)) {
                    lastPressMs = 0L;
                    if (dispatchInAppBack(activity)) return;
                }
                if (consumeBackPress(activity)) return;
                if (activity.isTaskRoot()) {
                    activity.moveTaskToBack(true);
                } else {
                    activity.finish();
                }
            };
            dispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, cb);
            REGISTERED_API33.put(activity, cb);
        }

        static void unregister(Activity activity) {
            Object existing = REGISTERED_API33.remove(activity);
            if (existing instanceof OnBackInvokedCallback) {
                OnBackInvokedDispatcher dispatcher = activity.getOnBackInvokedDispatcher();
                if (dispatcher != null) {
                    dispatcher.unregisterOnBackInvokedCallback((OnBackInvokedCallback) existing);
                }
            }
        }
    }

    /**
     * Checks framework FragmentManager, AndroidX SupportFragmentManager, and AndroidX
     * ComponentActivity OnBackPressedDispatcher (Compose BackHandler) via reflection so nested
     * screens (post permalinks, profiles, DMs, search) navigate back on a single press.
     */
    @SuppressWarnings("deprecation")
    static boolean hasInAppBackNavigation(Activity activity) {
        try {
            android.app.FragmentManager fm = activity.getFragmentManager();
            if (fm != null && fm.getBackStackEntryCount() > 0) return true;
        } catch (Throwable ignored) {
        }
        try {
            Method getSupportFm = activity.getClass().getMethod("getSupportFragmentManager");
            Object sfm = getSupportFm.invoke(activity);
            if (sfm != null) {
                Method getCount = sfm.getClass().getMethod("getBackStackEntryCount");
                Object count = getCount.invoke(sfm);
                if (count instanceof Integer && (Integer) count > 0) return true;
            }
        } catch (Throwable ignored) {
        }
        try {
            Method getDispatcher = activity.getClass().getMethod("getOnBackPressedDispatcher");
            Object dispatcher = getDispatcher.invoke(activity);
            if (dispatcher != null) {
                Method hasEnabled = dispatcher.getClass().getMethod("hasEnabledCallbacks");
                Object enabled = hasEnabled.invoke(dispatcher);
                if (Boolean.TRUE.equals(enabled)) return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }
}
