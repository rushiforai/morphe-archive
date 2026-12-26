/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.badfella.extension.linkedin;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentProviderClient;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;

/**
 * With GmsCore support, checks once per start that Morphe MicroG (or configured legacy microG RE) is installed,
 * recent enough, allowed to run in the background and running, and says what to do when it is not. Without it
 * "Continue with Google" fails silently.
 * <p>
 * The checks and the minimum version come from the runtime extension of Hoo-dles' MicroG integration patch (GPLv3):
 * https://github.com/hoo-dles/morphe-patches
 */
final class GmsCoreCheck {
    private static final String DEFAULT_GMS_CORE_PACKAGE = "app.morphe.android.gms";
    private static final String LEGACY_GMS_CORE_PACKAGE = "app.revanced.android.gms";
    /** Oldest MicroG this patch is known to work with. */
    private static final long MIN_VERSION_CODE = 255070104L;
    private static final String DOWNLOAD_URL = "https://github.com/MorpheApp/MicroG-RE/releases";
    private static final String DONT_KILL_MY_APP_URL = "https://dontkillmyapp.com/?app=MicroG";

    private static boolean checked;

    private GmsCoreCheck() {
    }

    /** Called when a screen of the app resumes; does its work once, a moment later so the screen is ready. */
    static void check(Activity activity) {
        if (checked || !Settings.isGmsCoreSupportIncluded()) return;
        checked = true;
        new Handler(Looper.getMainLooper()).postDelayed(() -> run(activity), 1500);
    }

    private static String configuredPackage(PackageManager manager, String selfPackage) {
        try {
            ApplicationInfo appInfo = manager.getApplicationInfo(selfPackage, PackageManager.GET_META_DATA);
            Bundle meta = appInfo.metaData;
            if (meta != null) {
                for (String key : new String[]{"app.morphe.MICROG_PACKAGE_NAME", "app.revanced.MICROG_PACKAGE_NAME"}) {
                    String val = meta.getString(key);
                    if (val != null && !val.isEmpty()) return val;
                }
            }
        } catch (Throwable ignored) {
        }
        return DEFAULT_GMS_CORE_PACKAGE;
    }

    private static boolean isInstalled(PackageManager manager, String pkg) {
        try {
            manager.getPackageInfo(pkg, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    private static void run(Activity activity) {
        try {
            PackageManager manager = activity.getPackageManager();
            String gmsPackage = configuredPackage(manager, activity.getPackageName());
            String vendor = gmsPackage.endsWith(".android.gms")
                    ? gmsPackage.substring(0, gmsPackage.length() - ".android.gms".length())
                    : "app.morphe";
            Uri gmsProvider = Uri.parse("content://" + vendor + ".android.gsf.gservices/prefix");

            PackageInfo info;
            try {
                info = manager.getPackageInfo(gmsPackage, 0);
            } catch (PackageManager.NameNotFoundException e) {
                if (DEFAULT_GMS_CORE_PACKAGE.equals(gmsPackage) && isInstalled(manager, LEGACY_GMS_CORE_PACKAGE)) {
                    Settings.debugLog("GmsCore check: only legacy microG RE is installed");
                    ask(activity, I18n.tr("Morphe MicroG is required. The old MicroG cannot update to it; "
                                    + "download and install Morphe MicroG without uninstalling the old one so your accounts are copied."),
                            I18n.tr("Download"), () -> open(activity, DOWNLOAD_URL), false);
                    return;
                }
                Settings.debugLog("GmsCore check: Morphe MicroG is not installed");
                Downloads.toast(activity, I18n.tr("Morphe MicroG is not installed. Opening its download page."));
                open(activity, DOWNLOAD_URL);
                return;
            }
            long version = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P ? info.getLongVersionCode() : info.versionCode;
            if (version < MIN_VERSION_CODE) {
                Settings.debugLog("GmsCore check: Morphe MicroG " + version + " is older than " + MIN_VERSION_CODE);
                Downloads.toast(activity, I18n.tr("Morphe MicroG is too old. Opening its download page to update it."));
                open(activity, DOWNLOAD_URL);
                return;
            }

            boolean automotive = manager.hasSystemFeature("android.hardware.type.automotive");
            PowerManager power = (PowerManager) activity.getSystemService(Activity.POWER_SERVICE);
            if (Settings.get(Settings.MICROG_BATTERY_REMINDER, true) && !automotive
                    && power != null && !power.isIgnoringBatteryOptimizations(gmsPackage)) {
                Settings.debugLog("GmsCore check: Morphe MicroG is under battery optimization");
                ask(activity, I18n.tr("Morphe MicroG is limited by battery optimization, so Google sign-in may fail. "
                                + "Allow it to run in the background."),
                        I18n.tr("Open settings"),
                        () -> activity.startActivity(
                                new Intent(android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)),
                        true);
                return;
            }

            ContentProviderClient client = activity.getContentResolver().acquireContentProviderClient(gmsProvider);
            if (client == null) {
                Settings.debugLog("GmsCore check: Morphe MicroG is not running");
                ask(activity, I18n.tr("Morphe MicroG is not running in the background, so Google sign-in may fail. "
                                + "Your phone may stop it; the website explains how to allow it."),
                        I18n.tr("Open website"), () -> open(activity, DONT_KILL_MY_APP_URL), false);
            } else {
                client.close();
            }
        } catch (Throwable t) {
            Diagnostics.error("GmsCore check failed", t);
        }
    }

    private static void ask(Activity activity, String message, String action, Runnable onAction,
                            boolean batteryReminder) {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity)
                .setTitle("Morphe MicroG")
                .setMessage(message)
                .setPositiveButton(action, (d, which) -> onAction.run())
                .setNegativeButton(I18n.tr("Not now"), null);
        if (batteryReminder) {
            builder.setNeutralButton(I18n.tr("Don't remind me"),
                    (dialog, which) -> Settings.set(Settings.MICROG_BATTERY_REMINDER, false));
        }
        SettingsActivity.tintButtons(builder.show(), activity);
    }

    private static void open(Activity activity, String url) {
        try {
            activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Throwable t) {
            Diagnostics.error("could not open " + url, t);
        }
    }
}
