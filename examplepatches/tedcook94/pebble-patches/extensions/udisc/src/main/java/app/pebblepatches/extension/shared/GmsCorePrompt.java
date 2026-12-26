package app.pebblepatches.extension.shared;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.Log;

/**
 * Tells the user to give GmsCore the location permission, and opens {@link GmsCoreMissingActivity} if
 * GmsCore isn't installed.
 * <p>
 * Without the permission, GmsCore tries to ask for it when a map opens. Android blocks that, because
 * GmsCore is in the background, and the map then freezes the app while it waits for the answer.
 */
@SuppressWarnings("unused")
public final class GmsCorePrompt {
    private static final String TAG = "PebblePatches";
    private static final String PREFERENCES_NAME = "pebble_patches_gms_core";
    private static final String PREF_DONT_SHOW_LOCATION = "location_prompt_dont_show";
    /** Screens open and close while the app starts, which would take the dialog with them. */
    private static final long SETTLE_DELAY_MS = 1000;

    /** The app's own theme can make the buttons hard to see. */
    static final int DIALOG_THEME = android.R.style.Theme_DeviceDefault_Dialog_Alert;

    private static final Handler mainHandler = new Handler(Looper.getMainLooper());
    private static final Runnable showIfNeeded = GmsCorePrompt::showIfNeeded;
    // Main thread only.
    private static Activity resumedActivity;
    private static AlertDialog dialog;
    private static boolean declined;

    private GmsCorePrompt() {
    }

    public static void init(Context context) {
        ((Application) context).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity activity) {
                resumedActivity = activity;
                mainHandler.removeCallbacks(showIfNeeded);
                mainHandler.postDelayed(showIfNeeded, SETTLE_DELAY_MS);
            }

            // Also closes the dialog when the user leaves to fix the problem. The next resume checks again.
            @Override
            public void onActivityPaused(Activity activity) {
                if (resumedActivity != activity) return;
                resumedActivity = null;
                mainHandler.removeCallbacks(showIfNeeded);
                if (dialog != null) dialog.dismiss();
                dialog = null;
            }

            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                if (activity instanceof GmsCoreMissingActivity || GmsCoreConnection.isAvailable(activity)) return;
                Log.i(TAG, "GmsCore is not installed");
                activity.startActivity(new Intent(activity, GmsCoreMissingActivity.class));
                // Closing it this early keeps its content from being shown.
                activity.finish();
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

            @Override
            public void onActivityDestroyed(Activity activity) {
            }
        });
    }

    private static void showIfNeeded() {
        Activity activity = resumedActivity;
        if (activity == null || activity.isFinishing() || dialog != null || declined) return;
        if (preferences(activity).getBoolean(PREF_DONT_SHOW_LOCATION, false)) return;
        if (!isLocationPermissionMissing(activity)) return;
        Log.i(TAG, "GmsCore has no location permission");

        CharSequence appName = activity.getApplicationInfo().loadLabel(activity.getPackageManager());
        dialog = new AlertDialog.Builder(activity, DIALOG_THEME)
                .setTitle("Let MicroG use your location")
                .setMessage(appName + " gets your location through Morphe MicroG. Until MicroG has permission, "
                        + "maps can freeze.\n\n"
                        + "In settings, tap Permissions > Location > Allow all the time.")
                .setPositiveButton("Open settings", (d, which) -> openGmsCoreSettings(activity))
                .setNegativeButton("Not now", (d, which) -> declined = true)
                .setNeutralButton("Don't show again", (d, which) -> {
                    declined = true;
                    preferences(activity).edit().putBoolean(PREF_DONT_SHOW_LOCATION, true).apply();
                })
                .setOnCancelListener(d -> declined = true)
                .create();
        dialog.setOnDismissListener(dismissed -> {
            if (dialog == dismissed) dialog = null;
        });
        dialog.show();
    }

    private static boolean isLocationPermissionMissing(Context context) {
        if (!GmsCoreConnection.isAvailable(context)) return false;

        // GmsCore only looks for a location if the app itself may use it.
        PackageManager packageManager = context.getPackageManager();
        String app = context.getPackageName();
        if (!isGranted(packageManager, Manifest.permission.ACCESS_COARSE_LOCATION, app)
                && !isGranted(packageManager, Manifest.permission.ACCESS_FINE_LOCATION, app)) {
            return false;
        }

        // GmsCore asks for its permissions unless it has all of these.
        String gmsCore = GmsCoreConnection.GMS_CORE_PACKAGE;
        return !isGranted(packageManager, Manifest.permission.ACCESS_COARSE_LOCATION, gmsCore)
                || !isGranted(packageManager, Manifest.permission.ACCESS_FINE_LOCATION, gmsCore)
                || (Build.VERSION.SDK_INT >= 29
                && !isGranted(packageManager, Manifest.permission.ACCESS_BACKGROUND_LOCATION, gmsCore));
    }

    private static boolean isGranted(PackageManager packageManager, String permission, String packageName) {
        return packageManager.checkPermission(permission, packageName) == PackageManager.PERMISSION_GRANTED;
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    private static void openGmsCoreSettings(Context context) {
        try {
            context.startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", GmsCoreConnection.GMS_CORE_PACKAGE, null)));
        } catch (RuntimeException e) {
            Log.w(TAG, "Cannot open the settings of GmsCore", e);
        }
    }
}
