/*
 * Adapted from Morphe Patches MicroGSupportPatch extension:
 * https://github.com/MorpheApp/morphe-patches
 */

package app.morphe.extension.shared.patches;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentProviderClient;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.provider.Settings;
import android.util.Log;
import android.widget.Toast;

import java.util.Locale;

@SuppressWarnings("unused")
public final class GmsCoreSupportPatch {
    private static final String TAG = "MorpheGmsCoreSupport";

    private static final String GMS_CORE_PACKAGE_NAME =
            getGmsCoreVendorGroupId() + ".android.gms";
    private static final Uri GMS_CORE_PROVIDER =
            Uri.parse("content://" + getGmsCoreVendorGroupId() + ".android.gsf.gservices/prefix");

    private static final String DONT_KILL_MY_APP_URL = "https://dontkillmyapp.com/";
    private static final String DONT_KILL_MY_APP_NAME_PARAMETER = "?app=MicroG";
    private static final String BUILD_MANUFACTURER =
            Build.MANUFACTURER.toLowerCase(Locale.ROOT).replace(" ", "-");

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private GmsCoreSupportPatch() {
    }

    /**
     * Modified during patching to match the target GmsCore vendor group ID.
     */
    @SuppressWarnings("SameReturnValue")
    public static String getGmsCoreVendorGroupId() {
        return "app.morphe";
    }

    /**
     * Injection point called from the app's launcher activity onCreate.
     */
    public static void checkGmsCore(Activity activity) {
        try {
            if (!isPackageInstalled(activity, GMS_CORE_PACKAGE_NAME)) {
                Log.i(TAG, "GmsCore was not found: " + GMS_CORE_PACKAGE_NAME);
                Toast.makeText(
                        activity,
                        "MicroG (GmsCore) is not installed. Please install it to use Google login.",
                        Toast.LENGTH_LONG
                ).show();
                openUrlAndExit(activity, getGmsCoreDownloadUrl());
                return;
            }

            if (activity.getPackageManager().hasSystemFeature(PackageManager.FEATURE_AUTOMOTIVE)) {
                return;
            }

            if (isBatteryOptimizationEnabled(activity)) {
                Log.i(TAG, "GmsCore is not whitelisted from battery optimizations");
                showActionDialog(
                        activity,
                        "MicroG battery optimizations must be disabled to prevent login and notification issues.\n\nTap Continue and allow optimization changes.",
                        "Continue",
                        () -> openDisableBatteryOptimizations(activity)
                );
                return;
            }

            try (ContentProviderClient client =
                         activity.getContentResolver().acquireContentProviderClient(GMS_CORE_PROVIDER)) {
                if (client == null) {
                    Log.i(TAG, "GmsCore is not running in the background");
                    showActionDialog(
                            activity,
                            "MicroG does not have permission to run in the background.\n\nFollow the \"Don't kill my app\" guide for your device and apply it to MicroG.",
                            "Open website",
                            () -> openUrl(activity, DONT_KILL_MY_APP_URL + BUILD_MANUFACTURER + DONT_KILL_MY_APP_NAME_PARAMETER)
                    );
                }
            }
        } catch (Exception ex) {
            Log.e(TAG, "checkGmsCore failure", ex);
        }
    }

    private static boolean isPackageInstalled(Context context, String packageName) {
        try {
            context.getPackageManager().getPackageInfo(packageName, 0);
            return true;
        } catch (PackageManager.NameNotFoundException ex) {
            return false;
        }
    }

    private static boolean isBatteryOptimizationEnabled(Context context) {
        PowerManager powerManager = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        return powerManager != null && !powerManager.isIgnoringBatteryOptimizations(GMS_CORE_PACKAGE_NAME);
    }

    @SuppressLint("BatteryLife")
    private static void openDisableBatteryOptimizations(Activity activity) {
        try {
            Intent intent = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
            intent.setData(Uri.fromParts("package", GMS_CORE_PACKAGE_NAME, null));
            activity.startActivityForResult(intent, 0);
        } catch (Exception ex) {
            Log.e(TAG, "Could not open battery optimization settings", ex);
        }
    }

    private static void showActionDialog(
            Activity activity,
            String message,
            String positiveButtonText,
            Runnable onPositiveClick
    ) {
        MAIN_HANDLER.postDelayed(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            new AlertDialog.Builder(activity)
                    .setTitle("Action needed")
                    .setMessage(message)
                    .setCancelable(true)
                    .setPositiveButton(positiveButtonText, (dialog, which) -> onPositiveClick.run())
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        }, 100L);
    }

    private static void openUrl(Activity activity, String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(intent);
        } catch (Exception ex) {
            Log.e(TAG, "Could not open URL: " + url, ex);
        }
    }

    private static void openUrlAndExit(Activity activity, String url) {
        openUrl(activity, url);
        System.exit(0);
    }

    private static String getGmsCoreDownloadUrl() {
        String vendorGroupId = getGmsCoreVendorGroupId();
        if ("app.morphe".equals(vendorGroupId)) {
            return "https://morphe.software/microg";
        }
        return "https://github.com/ReVanced/GmsCore/releases/latest";
    }
}
