package org.ungoogled.ui;

import android.Manifest;
import android.app.Activity;
import android.app.NotificationManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.SystemClock;
import android.service.notification.StatusBarNotification;
import android.util.Log;

/**
 * The alert notification of the project, all there is to see when Maps is in the background: Android keeps Maps from
 * opening by itself. It needs a permission the project asks for in one corner of its settings only, and it left after
 * 20 seconds with the distance of the first one.
 */
final class AlertCard {
    private static final String KEY_ASKED = "alert_card_asked";
    private static final int ID = 41008; // MobileWatcherService.NOTIF_AA_ALERT_ID
    private static final long EVERY_MS = 1900;
    private static long updatedAt;
    /** While the notification is written again: it changes in place, and does not pop up once more. */
    static boolean updating;

    private AlertCard() {
    }

    /** From the Maps screen, with Watcher on. Asks once: afterwards only when the driver switches Watcher on ({@code now}). */
    static void ask(Context c, boolean now) {
        Loud.warmUp(c);
        try {
            if (Build.VERSION.SDK_INT < 33 || !(c instanceof Activity) || !MobileSpeedCameras.WATCHER
                    || !MobileSpeedCameras.AA_ALERTS || c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED) return;
            android.content.SharedPreferences prefs = c.getSharedPreferences(Shapes.PREFS, Context.MODE_PRIVATE);
            if (!now && prefs.getBoolean(KEY_ASKED, false)) return;
            prefs.edit().putBoolean(KEY_ASKED, true).apply();
            ((Activity) c).requestPermissions(new String[] {Manifest.permission.POST_NOTIFICATIONS}, 701);
        } catch (Throwable t) {
            Log.w("UA", "alert card: permission not asked for", t);
        }
    }

    static String text(String en, String de, String fr) {
        return MoreCameras.text(I18n.tr(en, de), fr);
    }

    /** Under the title. {@code reason}: "ROAD AHEAD", "ON ROUTE" or "ON " and the name of the road. */
    static String body(MobileSpeedCameras.MobileCamera cam, double metres, String reason) {
        String where = !cam.street.isEmpty() ? cam.street : reason == null ? "" : reason;
        if (cam.street.isEmpty() && !where.isEmpty() && !text("en", "de", "fr").equals("en"))
            where = where.equals("ROAD AHEAD") || where.equals("ON ROUTE") || !where.startsWith("ON ") ? ""
                    : text("on ", "auf ", "sur ") + where.substring(3);
        return apart(MoreCameras.distance(metres) + text(" ahead", " voraus", " devant toi") + (where.isEmpty() ? "" : " \u00B7 " + where));
    }

    /** Android 15 takes four digits for a code, and hides the whole message from the apps that pass it on, to a watch for instance: "D 1084", "D 1 084". */
    private static String apart(String words) {
        return words.replaceAll("(\\d)(?=(\\d{3})+(?!\\d))", "$1 ");
    }

    /** The distance first: it is read in passing, and all that a small screen may leave. */
    static String title(MobileSpeedCameras.MobileCamera cam, double metres) {
        int limit = OverLimit.limit(cam);
        return MoreCameras.distance(metres) + " · " + MoreCameras.what(cam) + (limit > 0 ? " · " + limit : "");
    }

    /** On each position while the camera is ahead: the distance is written again, and the 20 seconds start over. */
    static void ahead(MobileSpeedCameras.MobileCamera cam, double metres) {
        long now = SystemClock.elapsedRealtime();
        if (now - updatedAt < EVERY_MS && now >= updatedAt) return;
        updatedAt = now;
        try {
            Context c = Shapes.appContext();
            // Android Auto would read a changed message out again
            if (c == null || !shown(c) || MobileWatcherService.isCarMode(c)) return;
            updating = true;
            MobileWatcherService.postAaAlert(c, cam, metres, MobileSpeedCameras.activeWatcherWakeReason());
        } catch (Throwable t) {
            Log.w("UA", "alert card: not updated", t);
        } finally {
            updating = false;
        }
    }

    /** False once the driver has swiped it away or opened Maps with it: then it stays away. */
    private static boolean shown(Context c) {
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return false;
        for (StatusBarNotification n : nm.getActiveNotifications()) if (n.getId() == ID) return true;
        return false;
    }
}
