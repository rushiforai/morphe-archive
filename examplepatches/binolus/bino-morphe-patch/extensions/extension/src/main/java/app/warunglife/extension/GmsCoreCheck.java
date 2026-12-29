/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.warunglife.extension;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Window;
import android.widget.Toast;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tells the user when Google sign-in is started without MicroG-RE installed. Adapted from
 * amfakh's GmsCoreCheck (GPL-3.0-only): the installed MicroG package is detected at runtime
 * (v7: {@code app.revanced.android.gms}, v8: {@code app.morphe.android.gms}); the manifest
 * metadata written by the patch is only a fallback for the binary-repackaged case.
 */
public final class GmsCoreCheck {
    private static final String LEGACY_PACKAGE = "app.revanced.android.gms";
    private static final String CURRENT_PACKAGE = "app.morphe.android.gms";
    private static final String PREFS = "bino_gmscore";
    private static final String KEY_IGNORE_MISSING = "ignore_missing";
    private static final AtomicBoolean warned = new AtomicBoolean(false);
    private static final AtomicBoolean registered = new AtomicBoolean(false);
    private static final AtomicBoolean checked = new AtomicBoolean(false);

    private GmsCoreCheck() {
    }

    /** Returns the installed MicroG-RE package (v8 preferred), falling back to the metadata written by the patch. */
    public static String packageName(Context context) {
        if (context != null) {
            PackageManager pm = context.getPackageManager();
            if (pm != null) {
                if (isInstalled(pm, CURRENT_PACKAGE)) return CURRENT_PACKAGE;
                if (isInstalled(pm, LEGACY_PACKAGE)) return LEGACY_PACKAGE;
            }
            try {
                ApplicationInfo info = context.getPackageManager().getApplicationInfo(
                        context.getPackageName(), PackageManager.GET_META_DATA);
                if (info.metaData != null) {
                    String fromMeta = info.metaData.getString("app.revanced.MICROG_PACKAGE_NAME");
                    if (fromMeta != null && !fromMeta.isEmpty()) return fromMeta;
                }
            } catch (Throwable ignored) {
            }
        }
        return LEGACY_PACKAGE;
    }

    private static boolean isInstalled(PackageManager pm, String name) {
        try {
            pm.getPackageInfo(name, 0);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * Registers an activity lifecycle callback once per process to verify MicroG-RE on the first
     * resumed activity via {@link GmsCoreInitProvider}.
     */
    static void register(Application application) {
        if (!registered.compareAndSet(false, true)) return;
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity activity) {
                if (checked.get()) return;
                Window window = activity.getWindow();
                if (window != null) {
                    window.getDecorView().post(() -> check(activity));
                }
            }

            @Override public void onActivityCreated(Activity activity, Bundle savedInstanceState) {}
            @Override public void onActivityStarted(Activity activity) {}
            @Override public void onActivityPaused(Activity activity) {}
            @Override public void onActivityStopped(Activity activity) {}
            @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}
            @Override public void onActivityDestroyed(Activity activity) {}
        });
    }

    private static void check(Activity activity) {
        if (checked.get() || activity.isFinishing() || activity.isDestroyed()) return;
        Context context = activity.getApplicationContext();
        PackageManager pm = context.getPackageManager();
        try {
            pm.getPackageInfo(packageName(context), 0);
            checked.set(true);
            return;
        } catch (Throwable missing) {
        }
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        if (prefs.getBoolean(KEY_IGNORE_MISSING, false)) {
            checked.set(true);
            return;
        }
        try {
            new android.app.AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle("MicroG-RE not installed")
                    .setMessage("Google sign-in needs MicroG-RE. Install it, or repatch with Google login via MicroG-RE off if you do not need it.")
                    .setPositiveButton(android.R.string.ok, null)
                    .setNegativeButton("Don't show again", (d, w) ->
                            prefs.edit().putBoolean(KEY_IGNORE_MISSING, true).apply())
                    .show();
        } catch (Throwable ignored) {
        }
        checked.set(true);
    }

    /**
     * Tells the user once per process that signing in needs MicroG-RE when it is missing; does
     * nothing when it is installed. Called where the game starts the Google sign-in.
     */
    public static void require(String button) {
        Application app = appContext();
        if (app == null) return;
        if (!warned.compareAndSet(false, true)) return;
        try {
            app.getPackageManager().getPackageInfo(packageName(app), 0);
        } catch (Throwable missing) {
            String message = "\"" + button + "\" needs MicroG-RE. Install it and sign in to a Google account, then try again.";
            new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(app, message, Toast.LENGTH_LONG).show());
        }
    }

    private static Application appContext() {
        try {
            Class<?> activityThread = Class.forName("android.app.ActivityThread");
            Object app = activityThread.getMethod("currentApplication").invoke(null);
            if (app instanceof Application) return (Application) app;
        } catch (Throwable ignored) {}
        return null;
    }
}
