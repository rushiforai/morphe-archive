package app.morphe.extension.ghome.settings;

import static app.morphe.extension.shared.StringRef.str;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.PowerManager;
import android.provider.Settings;

import app.morphe.extension.shared.Logger;

/**
 * Unrestricted battery use, so Android lets the app save events and videos while it is closed
 * (on a camera push, or every so often).
 */
public final class BackgroundUse {
    private static final String OFFERED = "morphe_ghome_background_offered";

    /** Whether the app is exempt from battery optimization ("Unrestricted"). */
    public static boolean allowed(Context context) {
        try {
            PowerManager power = context.getSystemService(PowerManager.class);
            return power != null && power.isIgnoringBatteryOptimizations(context.getPackageName());
        } catch (Exception ex) {
            return false;
        }
    }

    /** Asks Android to allow unrestricted use (the system dialog, else the battery settings). */
    @SuppressWarnings("BatteryLife")
    public static void request(Activity activity) {
        if (activity == null) return;
        try {
            if (!allowed(activity)) {
                activity.startActivity(new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                        Uri.parse("package:" + activity.getPackageName())));
                return;
            }
        } catch (Exception ex) {
            Logger.printInfo(() -> "BackgroundUse request failed, opening app settings", ex);
        }
        try {
            activity.startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:" + activity.getPackageName())));
        } catch (Exception ex) {
            Logger.printException(() -> "BackgroundUse settings failure", ex);
        }
    }

    /** Once: explains why, and asks. */
    public static void offer(Activity activity) {
        if (activity == null || allowed(activity)) return;
        android.content.SharedPreferences prefs = activity.getSharedPreferences("morphe_ghome_events", Context.MODE_PRIVATE);
        if (prefs.getBoolean(OFFERED, false)) return;
        prefs.edit().putBoolean(OFFERED, true).apply();
        new AlertDialog.Builder(activity)
                .setTitle(str("morphe_ghome_background_use_dialog_title"))
                .setMessage(str("morphe_ghome_background_use_dialog_message"))
                .setPositiveButton(str("morphe_ghome_allow"), (dialog, which) -> request(activity))
                .setNegativeButton(str("morphe_ghome_not_now"), null)
                .show();
    }
}
