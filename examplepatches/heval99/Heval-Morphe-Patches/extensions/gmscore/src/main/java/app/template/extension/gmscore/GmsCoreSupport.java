/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Original hard forked code:
 * https://github.com/ReVanced/revanced-patches/commit/724e6d61b2ecd868c1a9a37d465a688e83a74799
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 */

// Modified for Heval's Morphe Patches (2026-10-11): standalone, Android-SDK-only rewrite of
// app.morphe.extension.shared.patches.GmsCoreSupportPatch. No shared extension library,
// settings framework, string resources or network calls; hard-coded English strings; only the
// "not installed" and "battery optimisation" checks are kept.
// 2026-12-24: Morphe MicroG 8 (new package name), the old MicroG message, the push token check,
// and the battery dialog waits for a screen that stays open.

package app.template.extension.gmscore;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.provider.Settings;
import android.util.Log;
import android.widget.Toast;

/**
 * Checks at app start that Morphe MicroG 8 (GmsCore) is installed and allowed to run in the
 * background. The "GmsCore support" patch rewrites the app's Google Play services references to
 * MicroG's package, so Google sign-in and Google APIs only work while MicroG is installed.
 */
@SuppressWarnings("unused")
public final class GmsCoreSupport {
    private static final String TAG = "Morphe-GmsCore";

    /**
     * Morphe MicroG 8 and newer. The patch points every Google Play services reference at this
     * package. Must stay equal to GMS_CORE_PACKAGE in the patch (MicroGInterfaceTest compares them).
     */
    private static final String MICROG_PACKAGE = "app.morphe.android.gms";

    /**
     * MicroG RE 7 and older. MicroG 8 is installed next to it and copies its accounts, so it must
     * not be uninstalled first. The patched app does not call it.
     */
    private static final String OLD_MICROG_PACKAGE = "app.revanced.android.gms";

    /** Google Play services, which the sign-in-only mode keeps for everything but Google sign-in. */
    // Joined at run time so the patch's "com.google.android.gms" string rewrite cannot change it.
    private static final String GOOGLE_PLAY_SERVICES_PACKAGE =
            new StringBuilder("com").append(".google").append(".android").append(".gms").toString();

    /**
     * Vanced MicroG. It answers under its own package name, which the patched app does not call,
     * so it cannot stand in for MicroG.
     */
    private static final String VANCED_MICROG_PACKAGE = "com.mgoogle.android.gms";

    // The newest version is on top. morphe.software/microg only offers the newest stable one, which
    // is still MicroG 7 (2026-12-24).
    private static final String DOWNLOAD_URL = "https://github.com/MorpheApp/MicroG-RE/releases";

    private static final String PREFERENCES_NAME = "morphe_gmscore";
    private static final String PREFERENCE_SKIP_BATTERY_DIALOG = "skip_battery_optimization_dialog";
    // Not the name used before MicroG 8: users who saw the page then need it again for the new MicroG.
    private static final String PREFERENCE_DOWNLOAD_PAGE_OPENED = "download_page_opened_microg_8";
    private static final String PREFERENCE_PUSH_SERVICE_INSTALL_TIME = "push_service_install_time";

    /** Where Firebase Messaging caches its push tokens, under keys that contain "|T|". */
    private static final String FIREBASE_PREFERENCES_NAME = "com.google.android.gms.appid";
    private static final String FIREBASE_TOKEN_KEY_PART = "|T|";

    /** Lets the activity finish initialising (window, theme) before a dialog or page opens. */
    private static final long UI_DELAY_MILLIS = 100;

    /** How long a screen must be open before the battery question appears, to skip most splash screens. */
    private static final long SETTLED_MILLIS = 1500;

    /** Checked once per process, not on every activity recreation. */
    private static volatile boolean checked;

    private GmsCoreSupport() {
    }

    /**
     * Injection point: start of the main activity's onCreate. Never throws.
     */
    public static void checkGmsCore(Activity activity) {
        check(activity, false);
    }

    /**
     * Injection point of the sign-in-only mode (the "Push via Google Play services" option): only
     * Google sign-in uses MicroG, everything else, notifications included, keeps using Google
     * Play services. So MicroG is needed for sign-in only, and its battery optimisation does
     * not matter (it runs while the sign-in picker is open). Never throws.
     */
    public static void checkGmsCoreSignInOnly(Activity activity) {
        check(activity, true);
    }

    private static void check(Activity activity, boolean signInOnly) {
        if (checked || activity == null) return;
        checked = true;

        try {
            PackageManager packageManager = activity.getPackageManager();

            if (signInOnly && !isInstalledAndEnabled(packageManager, GOOGLE_PLAY_SERVICES_PACKAGE)) {
                Log.i(TAG, "Google Play services is not installed or disabled");
                Toast.makeText(activity.getApplicationContext(),
                        "Google Play services is missing. This app needs it for notifications.",
                        Toast.LENGTH_LONG).show();
            }

            String pushService = signInOnly ? GOOGLE_PLAY_SERVICES_PACKAGE : MICROG_PACKAGE;
            if (isInstalledAndEnabled(packageManager, pushService)) {
                dropPushTokenOfOtherService(activity, packageManager, pushService);
            }

            if (!isInstalledAndEnabled(packageManager, MICROG_PACKAGE)) {
                Log.i(TAG, "Morphe MicroG is not installed or disabled");

                String need = signInOnly ? "Google sign-in" : "Google sign-in and notifications";
                String message;
                if (isInstalledAndEnabled(packageManager, OLD_MICROG_PACKAGE)) {
                    Log.i(TAG, "Only the old MicroG is installed");
                    // Android shows two lines of a toast at most.
                    message = "This app needs MicroG 8. Install it before you remove the old one.";
                } else if (isInstalledAndEnabled(packageManager, VANCED_MICROG_PACKAGE)) {
                    message = "This app needs MicroG 8. Vanced MicroG does not work with it.";
                } else {
                    message = "MicroG 8 is not installed. This app needs it for " + need + ".";
                }
                // A toast, not a dialog: it still shows if the app fails to finish starting.
                Toast.makeText(activity.getApplicationContext(), message, Toast.LENGTH_LONG).show();
                // The download page opens once; after that only the toast reminds the user, so a
                // patched app without MicroG does not open the browser on every start.
                SharedPreferences preferences = getPreferences(activity);
                if (!preferences.getBoolean(PREFERENCE_DOWNLOAD_PAGE_OPENED, false)) {
                    preferences.edit().putBoolean(PREFERENCE_DOWNLOAD_PAGE_OPENED, true).apply();
                    runDelayed(() -> openDownloadPage(activity));
                }
                return;
            }

            if (!signInOnly && isBatteryOptimized(activity) && !getPreferences(activity)
                    .getBoolean(PREFERENCE_SKIP_BATTERY_DIALOG, false)) {
                Log.i(TAG, "MicroG is subject to battery optimisation");
                askToLiftBatteryOptimization(activity.getApplication());
            }
        } catch (Throwable t) {
            Log.e(TAG, "checkGmsCore failure", t);
        }
    }

    private static boolean isInstalledAndEnabled(PackageManager packageManager, String packageName) {
        try {
            ApplicationInfo info = packageManager.getApplicationInfo(packageName, 0);
            return info.enabled;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    /**
     * A push token only works with the install that issued it, but Firebase keeps a cached token for
     * up to 7 days. So after MicroG was installed again or replaced (MicroG 7 to 8), or push moved
     * between MicroG and Google Play services (the sign-in-only option), the cached token is dropped
     * once and Firebase registers again the next time it checks, at the latest on the next app
     * start. An update keeps the install time, and so the token.
     */
    private static void dropPushTokenOfOtherService(Context context, PackageManager packageManager,
                                                    String pushService) throws PackageManager.NameNotFoundException {
        long installTime = packageManager.getPackageInfo(pushService, 0).firstInstallTime;
        SharedPreferences preferences = getPreferences(context);
        if (preferences.getLong(PREFERENCE_PUSH_SERVICE_INSTALL_TIME, 0) == installTime) return;

        SharedPreferences firebase = context.getApplicationContext()
                .getSharedPreferences(FIREBASE_PREFERENCES_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = firebase.edit();
        int dropped = 0;
        for (String key : firebase.getAll().keySet()) {
            if (key.contains(FIREBASE_TOKEN_KEY_PART)) {
                editor.remove(key);
                dropped++;
            }
        }
        if (dropped > 0) editor.apply();
        preferences.edit().putLong(PREFERENCE_PUSH_SERVICE_INSTALL_TIME, installTime).apply();
        Log.i(TAG, "New push service install, dropped " + dropped + " cached push token(s)");
    }

    /**
     * @return True if MicroG may be stopped in the background, which breaks sign-in and
     *         token refresh. Android Automotive has no such setting.
     */
    private static boolean isBatteryOptimized(Context context) {
        if (context.getPackageManager().hasSystemFeature(PackageManager.FEATURE_AUTOMOTIVE)) {
            return false;
        }
        PowerManager powerManager = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        return powerManager != null && !powerManager.isIgnoringBatteryOptimizations(MICROG_PACKAGE);
    }

    /**
     * Asks on the first screen that stays open. Most of these apps start with a splash screen, and a
     * dialog on it closes with it; so a dialog nobody answered moves on to the next screen.
     */
    private static void askToLiftBatteryOptimization(Application application) {
        Handler handler = new Handler(Looper.getMainLooper());
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            private Runnable pending;
            private AlertDialog dialog;
            private Activity owner;

            @Override
            public void onActivityResumed(Activity activity) {
                cancelPending();
                if (owner != activity) closeUnanswered();
                if (dialog != null) return;
                pending = () -> {
                    owner = activity;
                    dialog = showBatteryOptimizationDialog(activity);
                    if (dialog == null) return;
                    dialog.setOnDismissListener(answered -> {
                        application.unregisterActivityLifecycleCallbacks(this);
                        dialog = null;
                        owner = null;
                    });
                };
                handler.postDelayed(pending, SETTLED_MILLIS);
            }

            @Override
            public void onActivityPaused(Activity activity) {
                cancelPending();
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
                if (owner == activity) closeUnanswered();
            }

            private void cancelPending() {
                if (pending != null) handler.removeCallbacks(pending);
                pending = null;
            }

            private void closeUnanswered() {
                AlertDialog unanswered = dialog;
                dialog = null;
                owner = null;
                if (unanswered == null) return;
                try {
                    unanswered.setOnDismissListener(null);
                    unanswered.dismiss();
                } catch (Throwable t) {
                    Log.e(TAG, "Could not close the battery optimisation dialog", t);
                }
            }

            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
            }

            @Override
            public void onActivityStarted(Activity activity) {
            }

            @Override
            public void onActivityStopped(Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
            }
        });
    }

    /** @return The dialog, or null if it could not be shown. */
    private static AlertDialog showBatteryOptimizationDialog(Activity activity) {
        try {
            if (activity.isFinishing() || activity.isDestroyed()) return null;

            return new AlertDialog.Builder(activity)
                    .setTitle("Morphe MicroG")
                    .setMessage("MicroG is restricted by battery optimisation, so Google sign-in, "
                            + "sync and notifications can fail in the background. Allow MicroG to run "
                            + "without restrictions?")
                    .setPositiveButton("Continue", (dialog, which) -> openBatteryOptimizationSettings(activity))
                    .setNegativeButton("Not now", null)
                    .setNeutralButton("Don't ask again", (dialog, which) -> getPreferences(activity)
                            .edit()
                            .putBoolean(PREFERENCE_SKIP_BATTERY_DIALOG, true)
                            .apply())
                    .setCancelable(true)
                    .show();
        } catch (Throwable t) {
            Log.e(TAG, "Could not show the battery optimisation dialog", t);
            return null;
        }
    }

    /**
     * Asks to exempt MicroG. The system prompt only needs MicroG itself to request the
     * permission, which it does; the list of all apps is the fallback.
     */
    private static void openBatteryOptimizationSettings(Activity activity) {
        try {
            Intent request = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                    Uri.fromParts("package", MICROG_PACKAGE, null));
            activity.startActivity(request);
        } catch (ActivityNotFoundException | SecurityException e) {
            try {
                activity.startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
            } catch (Throwable t) {
                Log.e(TAG, "Could not open the battery optimisation settings", t);
            }
        } catch (Throwable t) {
            Log.e(TAG, "Could not request the battery optimisation exemption", t);
        }
    }

    /**
     * Opens the MicroG releases page. The app keeps running: only Google features need MicroG.
     */
    private static void openDownloadPage(Activity activity) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(DOWNLOAD_URL));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(intent);
        } catch (Throwable t) {
            Log.e(TAG, "Could not open " + DOWNLOAD_URL, t);
        }
    }

    private static SharedPreferences getPreferences(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    private static void runDelayed(Runnable runnable) {
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            try {
                runnable.run();
            } catch (Throwable t) {
                Log.e(TAG, "Delayed GmsCore action failed", t);
            }
        }, UI_DELAY_MILLIS);
    }
}
