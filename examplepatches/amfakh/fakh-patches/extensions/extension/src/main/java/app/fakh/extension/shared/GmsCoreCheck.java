/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.shared;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.provider.Settings;
import android.widget.Toast;

/**
 * Checks that GmsCore (microG RE) is installed and exempt from battery optimization. Runs once on the first resumed
 * activity via {@link GmsCoreInitProvider} so users notice a missing or battery-restricted microG RE even when they
 * never tap "Sign in with Google", and also exposes {@link #require} for sign-in entry points.
 */
public final class GmsCoreCheck {
    private static final String LEGACY_GMS_CORE = "app.revanced.android.gms";
    private static final String PREFS = "fakh_gmscore";
    private static final String KEY_IGNORE_MISSING = "ignore_missing";
    private static final String KEY_IGNORE_BATTERY = "ignore_battery";
    private static boolean warned;
    private static boolean registered;
    private static boolean checked;

    private GmsCoreCheck() {
    }

    /** Returns the provider selected when the app was patched. */
    public static String packageName(Context context) {
        try {
            ApplicationInfo info = context.getPackageManager().getApplicationInfo(
                    context.getPackageName(), PackageManager.GET_META_DATA);
            if (info.metaData != null) {
                return info.metaData.getString("app.revanced.MICROG_PACKAGE_NAME", LEGACY_GMS_CORE);
            }
        } catch (PackageManager.NameNotFoundException ignored) {
        }
        return LEGACY_GMS_CORE;
    }

    /** Uses the selected provider's name in prompts. */
    private static String providerName(Context context) {
        return LEGACY_GMS_CORE.equals(packageName(context)) ? "ReVanced MicroG" : "Morphe MicroG";
    }

    /**
     * Registers an activity lifecycle callback once per process to verify microG RE on the first resumed activity.
     *
     * @param application the app's Application instance
     */
    static void register(Application application) {
        if (registered) return;
        registered = true;
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity activity) {
                if (checked) return;
                activity.getWindow().getDecorView().post(() -> check(activity));
            }

            @Override public void onActivityCreated(Activity activity, Bundle savedInstanceState) {}
            @Override public void onActivityStarted(Activity activity) {}
            @Override public void onActivityPaused(Activity activity) {}
            @Override public void onActivityStopped(Activity activity) {}
            @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}
            @Override public void onActivityDestroyed(Activity activity) {}
        });
    }

    /**
     * Checks microG RE availability and battery optimization status on a live activity, prompting the user at most
     * once per process unless they chose to ignore the prompt.
     */
    private static void check(Activity activity) {
        if (checked || activity.isFinishing() || activity.isDestroyed()) return;
        SharedPreferences prefs = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);

        try {
            activity.getPackageManager().getPackageInfo(packageName(activity), 0);
        } catch (PackageManager.NameNotFoundException missing) {
            if (prefs.getBoolean(KEY_IGNORE_MISSING, false)) {
                checked = true;
                return;
            }
            try {
                new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                        .setTitle(I18n.tr("microG RE not installed").replace("microG RE", providerName(activity)))
                        .setMessage(I18n.tr("Google sign-in and push notifications need microG RE. Install it, or repatch with GmsCore support off if you do not need them.").replace("microG RE", providerName(activity)))
                        .setPositiveButton(android.R.string.ok, null)
                        .setNegativeButton(I18n.tr("Don't show again"), (d, w) ->
                                prefs.edit().putBoolean(KEY_IGNORE_MISSING, true).apply())
                        .show();
                checked = true;
            } catch (Throwable ignored) {
            }
            return;
        }

        if (Build.VERSION.SDK_INT >= 23 && !prefs.getBoolean(KEY_IGNORE_BATTERY, false)) {
            PowerManager power = (PowerManager) activity.getSystemService(Context.POWER_SERVICE);
            if (power != null && !power.isIgnoringBatteryOptimizations(packageName(activity))) {
                try {
                    new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                            .setTitle(I18n.tr("Disable battery optimization"))
                            .setMessage(I18n.tr("Battery optimization is on for microG RE, which can block push notifications. Set microG RE to unrestricted battery usage.").replace("microG RE", providerName(activity)))
                            .setPositiveButton(I18n.tr("Open settings"), (d, w) -> openBatterySettings(activity))
                            .setNeutralButton(I18n.tr("Later"), null)
                            .setNegativeButton(I18n.tr("Don't show again"), (d, w) ->
                                    prefs.edit().putBoolean(KEY_IGNORE_BATTERY, true).apply())
                            .show();
                    checked = true;
                } catch (Throwable ignored) {
                }
                return;
            }
        }

        checked = true;
    }

    /** Opens the system battery-optimization prompt for microG RE, falling back to its App Info screen. */
    private static void openBatterySettings(Activity activity) {
        Uri pkg = Uri.fromParts("package", packageName(activity), null);
        try {
            activity.startActivity(new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, pkg));
            return;
        } catch (Throwable ignored) {
        }
        try {
            activity.startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, pkg));
        } catch (Throwable ignored) {
        }
    }

    /**
     * Tells the user once per process that signing in needs GmsCore when it is missing; does nothing when it is
     * installed.
     *
     * @param button the name of the app's own Google sign-in button, such as "Sign in with Google"
     */
    public static void require(String button) {
        Application app = AppRuntime.application();
        if (app == null || warned) return;
        try {
            app.getPackageManager().getPackageInfo(packageName(app), 0);
        } catch (PackageManager.NameNotFoundException missing) {
            warned = true;
            String message = I18n.f("\"%1$s\" needs microG RE. Install it and sign in to a Google account, then try again.", button)
                    .replace("microG RE", providerName(app));
            new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(app, message, Toast.LENGTH_LONG).show());
        }
    }
}
