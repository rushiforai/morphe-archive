package app.morphe.extension.ghome.settings;

import static app.morphe.extension.shared.StringRef.str;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;

import app.morphe.extension.ghome.events.HomeNotificationListener;

/**
 * A cloned app gets no camera notifications: they go to the original Google Home app. With
 * notification access, the original app's camera notifications save events here right away.
 */
public final class NotificationAccess {
    private static final String DECLINED = "morphe_ghome_notification_access_declined";

    /** Whether to ask: a clone without notification access. */
    static boolean needed(Context context) {
        return HomeNotificationListener.cloned(context) && !HomeNotificationListener.allowed(context);
    }

    /** Opens the notification access settings, or the Play Store page of the original app. */
    public static void request(Activity activity) {
        try {
            if (originalInstalled(activity)) {
                activity.startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
                return;
            }
            try {
                activity.startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("market://details?id=" + HomeNotificationListener.ORIGINAL)));
            } catch (android.content.ActivityNotFoundException ex) {
                // No Play Store: its web page.
                activity.startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://play.google.com/store/apps/details?id=" + HomeNotificationListener.ORIGINAL)));
            }
        } catch (Exception ex) {
            app.morphe.extension.shared.Logger.printException(() -> "NotificationAccess request failure", ex);
        }
    }

    /** Explains why, and asks. Until the user says not to ask again. */
    public static void offer(Activity activity) {
        if (activity == null || !needed(activity)) return;
        android.content.SharedPreferences prefs = activity.getSharedPreferences("morphe_ghome_events", Context.MODE_PRIVATE);
        if (prefs.getBoolean(DECLINED, false)) return;
        boolean installed = originalInstalled(activity);
        new AlertDialog.Builder(activity)
                .setTitle(str("morphe_ghome_notification_access_title"))
                .setMessage(installed
                        ? str("morphe_ghome_notification_access_message")
                        : str("morphe_ghome_notification_access_install_message"))
                .setPositiveButton(str(installed ? "morphe_ghome_allow" : "morphe_ghome_install"), (dialog, which) -> request(activity))
                .setNegativeButton(str("morphe_ghome_not_now"), null)
                .setNeutralButton(str("morphe_ghome_dont_ask_again"), (dialog, which) -> prefs.edit().putBoolean(DECLINED, true).apply())
                .show();
    }

    static boolean originalInstalled(Context context) {
        try {
            context.getPackageManager().getPackageInfo(HomeNotificationListener.ORIGINAL, 0);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }
}
