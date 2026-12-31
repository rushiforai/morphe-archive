package app.mapsvoice.extension.maps;

import static app.mapsvoice.words.Words.t;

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
 * Runtime side of the "MicroG-RE support" patch for Google Maps Automotive: the name of MicroG's location service,
 * and the start-up check that MicroG is there.
 */
@SuppressWarnings("unused")
public final class MapsSupport {
    private static final String TAG = "MapsMicroG";

    /** Morphe MicroG's package, from 8.0. */
    public static final String MICROG = "app.morphe.android.gms";
    /** MicroG 7 and older (MicroG-RE): it stays installed next to 8.0, and Maps can't use it. */
    private static final String OLD_MICROG = "app.revanced.android.gms";

    private static boolean checked;

    private MapsSupport() {
    }

    // ---- Location ----

    /**
     * Injection point: where Maps names the location service it wants from Play services. Each MicroG listens to one
     * name for it, Google's or its own version of it, and an update can change which: so MicroG is asked every time.
     *
     * @return the name to use, [google] itself unless MicroG knows only its own.
     */
    public static String locationService(String google) {
        Context context = application();
        if (context == null || microGHas(context, google)) return google;
        String own = google.replaceFirst("com\\.google", "app.morphe");
        return microGHas(context, own) ? own : google;
    }

    private static boolean microGHas(Context context, String service) {
        try {
            for (ResolveInfo found : context.getPackageManager().queryIntentServices(new Intent(service).setPackage(MICROG), 0)) {
                if (found.serviceInfo.exported) return true;
            }
        } catch (RuntimeException e) {
            Log.w(TAG, "asking MicroG for " + service, e);
        }
        return false;
    }

    // ---- MicroG check ----

    /**
     * Injection point: Maps' main screen opening. Once per process, says what is missing when MicroG is not
     * installed or is turned off, and offers to let Maps run in the background for MicroG's notifications.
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
                boolean old = isInstalled(packages, OLD_MICROG);
                show(activity, old ? "Maps needs MicroG 8.0" : "Maps needs Morphe MicroG", missingText(old), null);
            } else if (!enabled) {
                show(activity, "Morphe MicroG is turned off",
                        "Maps needs Morphe MicroG for sign-in, location and traffic. Turn it on in Settings > Apps.",
                        appSettings(MICROG));
            } else if (!ignoresBatteryOptimizations(activity, MICROG)) {
                Log.i(TAG, "MicroG is restricted in the background; its notifications may be late");
            }
        } catch (Throwable error) {
            Log.w(TAG, "MicroG check", error);
        }
    }

    private static boolean isInstalled(PackageManager packages, String name) {
        try {
            packages.getPackageInfo(name, 0);
            return true;
        } catch (PackageManager.NameNotFoundException missing) {
            return false;
        }
    }

    /** What to do without MicroG 8.0; {@code old}: MicroG 7 or older is there. */
    static String missingText(boolean old) {
        return old
                ? t("This Maps works with Morphe MicroG 8.0 or newer ({0}). You have MicroG 7 or older, which has "
                        + "another name and isn't updated by it. Install MicroG 8.0 next to it and open it once: it copies your "
                        + "accounts and settings. Then open Maps again. Keep the old one while other apps still need it.", MICROG)
                : t("Maps needs Morphe MicroG 8.0 or newer ({0}) for sign-in, location and traffic. Install it, "
                        + "then open Maps again.", MICROG);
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
                    .setTitle(t(title))
                    .setMessage(t(message))
                    .setNegativeButton(android.R.string.ok, null);
            if (action != null) {
                dialog.setPositiveButton(t("Open settings"), (d, which) -> {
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
