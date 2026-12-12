package app.mapsvoice.extension.maps;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.PowerManager;
import android.provider.Settings;
import android.util.Log;

/**
 * Runtime side of the "MicroG-RE support" patch for Google Maps Automotive: the location service MicroG-RE answers
 * to, whether Android has the car library, and the start-up check that MicroG-RE is there.
 */
@SuppressWarnings("unused")
public final class MapsSupport {
    private static final String TAG = "MapsMicroG";

    /** MicroG-RE's package (ReVanced GmsCore). */
    public static final String MICROG = "app.revanced.android.gms";
    private static final String GOOGLE_LOCATION_ACTION =
            "com.google.android.location.internal.GoogleLocationManagerService.START";
    private static final String MICROG_LOCATION_ACTION =
            "app.revanced.android.location.internal.GoogleLocationManagerService.START";

    private static Boolean carLibrary;
    private static boolean checked;

    private MapsSupport() {
    }

    // ---- Location ----

    /**
     * Injection point: the location service action Maps binds to in Play services, now MicroG-RE. MicroG-RE versions
     * answer to Google's name or to their own; the one MicroG-RE has wins. Not cached: MicroG-RE can be updated
     * while Maps runs.
     */
    public static String locationAction() {
        try {
            Context context = application();
            if (context != null) {
                PackageManager packages = context.getPackageManager();
                if (answers(packages, GOOGLE_LOCATION_ACTION)) return GOOGLE_LOCATION_ACTION;
                if (answers(packages, MICROG_LOCATION_ACTION)) return MICROG_LOCATION_ACTION;
            }
        } catch (RuntimeException error) {
            Log.w(TAG, "location action", error);
        }
        return GOOGLE_LOCATION_ACTION;
    }

    private static boolean answers(PackageManager packages, String action) {
        ResolveInfo service = packages.resolveService(new Intent(action).setPackage(MICROG), 0);
        return service != null && service.serviceInfo != null && service.serviceInfo.enabled
                && service.serviceInfo.exported && MICROG.equals(service.serviceInfo.packageName);
    }

    // ---- Car library ----

    /**
     * Whether Android has its car library (android.car), which Android Automotive OS has and a BYD head unit on plain
     * Android does not. Maps' Car.createCar calls go through a bridge that answers "no car service" without it.
     */
    public static boolean hasCarLibrary() {
        if (carLibrary == null) {
            boolean found;
            try {
                Class.forName("android.car.Car", false, MapsSupport.class.getClassLoader());
                found = true;
            } catch (Throwable missing) {
                found = false;
            }
            carLibrary = found;
            if (!found) Log.i(TAG, "No car library (android.car): Maps runs without the car service");
        }
        return carLibrary;
    }

    // ---- MicroG-RE check ----

    /**
     * Injection point: Maps' main screen opening. Once per process, says what is missing when MicroG-RE is not
     * installed or is turned off, and offers to let Maps run in the background for MicroG-RE's notifications.
     */
    public static void checkMicroG(Activity activity) {
        if (checked || activity == null) return;
        checked = true;
        try {
            PackageManager packages = activity.getPackageManager();
            boolean installed;
            boolean enabled = true;
            try {
                enabled = packages.getApplicationInfo(MICROG, 0).enabled;
                installed = true;
            } catch (PackageManager.NameNotFoundException missing) {
                installed = false;
            }
            if (!installed) {
                show(activity, "MicroG-RE is not installed",
                        "Maps needs MicroG-RE (" + MICROG + ") for sign-in, location and traffic. Install MicroG-RE, "
                                + "then open Maps again.", null);
            } else if (!enabled) {
                show(activity, "MicroG-RE is turned off",
                        "Maps needs MicroG-RE for sign-in, location and traffic. Turn MicroG-RE on in Settings > Apps.",
                        appSettings(MICROG));
            } else if (!ignoresBatteryOptimizations(activity, MICROG)) {
                Log.i(TAG, "MicroG-RE is restricted in the background; its notifications may be late");
            }
        } catch (Throwable error) {
            Log.w(TAG, "MicroG-RE check", error);
        }
    }

    private static boolean ignoresBatteryOptimizations(Context context, String packageName) {
        PowerManager power = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        return power == null || power.isIgnoringBatteryOptimizations(packageName);
    }

    private static Intent appSettings(String packageName) {
        return new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
    }

    private static void show(Activity activity, String title, String message, Intent action) {
        Log.w(TAG, title + ": " + message);
        activity.runOnUiThread(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            AlertDialog.Builder dialog = new AlertDialog.Builder(activity)
                    .setTitle(title)
                    .setMessage(message)
                    .setNegativeButton(android.R.string.ok, null);
            if (action != null) {
                dialog.setPositiveButton("Open settings", (d, which) -> {
                    try {
                        activity.startActivity(action);
                    } catch (ActivityNotFoundException ignored) {
                        // No settings screen on this head unit.
                    }
                });
            }
            dialog.show();
        });
    }

    private static Context application() {
        try {
            Object app = Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);
            return app instanceof Application ? (Application) app : null;
        } catch (Throwable error) {
            return null;
        }
    }
}
