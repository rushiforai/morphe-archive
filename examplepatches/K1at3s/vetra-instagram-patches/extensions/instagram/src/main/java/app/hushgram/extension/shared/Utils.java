/*
 * Copyright 2026 Vetra contributors
 * https://github.com/K1at3s/vetra-instagram-patches
 *
 * Stands in for the HushGram class of the same name, for the features ported from
 * https://github.com/SysAdminDoc/HushGram (GPLv3). See scripts/port-hushgram.py.
 */
package app.hushgram.extension.shared;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.pm.ApplicationInfo;

import app.morphe.extension.crimera.sheet.ActivityTracker;

/** The parts of HushGram's Utils the ported features use, over Vetra's own. */
public final class Utils {
    private static volatile String resourcePackage;
    private static volatile boolean settingsReady;

    private Utils() {
    }

    /** Called from the application's onCreate, once Vetra has its context. */
    public static void setContext(Context application) {
        ActivityTracker.register(application);
        settingsReady = true;
    }

    /** Whether a setting can be read yet. A hook that runs before the application's onCreate asks first. */
    public static boolean settingsReady() {
        return settingsReady;
    }

    public static Context getContext() {
        return app.morphe.extension.shared.Utils.getContext();
    }

    public static Activity getActivity() {
        Activity shown = ActivityTracker.current();
        return shown != null ? shown : app.morphe.extension.shared.Utils.getActivity();
    }

    /** The package the app's resources are named under, which a cloned install's own name isn't. */
    public static String resourcePackage(Context context) {
        String known = resourcePackage;
        if (known != null) return known;
        String own = context.getPackageName();
        try {
            ApplicationInfo info = context.getApplicationInfo();
            for (int id : new int[]{info.theme, info.icon, info.labelRes}) {
                if ((id >>> 24) != 0x7f) continue;
                String named = context.getResources().getResourcePackageName(id);
                if (named == null || named.isEmpty()) continue;
                resourcePackage = named;
                return named;
            }
        } catch (Throwable unnamed) {
            Logger.printDebug(() -> "Resource package not read, using " + own);
        }
        return own;
    }

    public static boolean isMainProcess() {
        String name = Application.getProcessName();
        return name == null || name.indexOf(':') < 0;
    }

    public static boolean isCurrentlyOnMainThread() {
        return app.morphe.extension.shared.Utils.isCurrentlyOnMainThread();
    }

    public static boolean runOnBackgroundThread(Runnable task) {
        try {
            app.morphe.extension.shared.Utils.runOnBackgroundThread(task);
            return true;
        } catch (RuntimeException refused) {
            Logger.printException(() -> "Background task refused", refused);
            return false;
        }
    }

    public static void runOnMainThread(Runnable runnable) {
        app.morphe.extension.shared.Utils.runOnMainThread(runnable);
    }

    public static void runOnMainThreadDelayed(Runnable runnable, long delayMillis) {
        app.morphe.extension.shared.Utils.runOnMainThreadDelayed(runnable, delayMillis);
    }

    public static void runOnMainThreadNowOrLater(Runnable runnable) {
        app.morphe.extension.shared.Utils.runOnMainThreadNowOrLater(runnable);
    }

    public static void showToastShort(String message) {
        app.morphe.extension.shared.Utils.showToastShort(message);
    }
}
