package io.github.forsigh.waze.extension.audioapps.drive;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;

import io.github.forsigh.waze.extension.audioapps.radars.RadarApi;
import io.github.forsigh.waze.extension.audioapps.radars.RouteTracker;

import java.util.Locale;

/**
 * The end of the trip on foot: when the car is parked short of the destination (the car screen
 * disconnects, or the car stands still for {@link #PARKED_MS} near the end of the route), the walking
 * route to the destination opens in the phone's maps app (Google Maps' walking mode, else any app that
 * takes a {@code geo:} link). With Waze in front it opens at once; otherwise a notification offers it,
 * since Android does not let an app in the background open a screen.
 */
final class WalkEnd {
    static final long PARKED_MS = 60_000;
    private static final long DEST_STALE_MS = 5 * 60_000L;
    static final int MIN_WALK_M = 80;
    static final int MAX_WALK_M = 2500;
    private static final String CHANNEL = "forsigh_walk";

    private static double destLat = Double.NaN, destLon = Double.NaN;
    private static long routeClearedAt;
    private static long stillSince;
    private static boolean drove;
    private static boolean offered;

    private WalkEnd() {
    }

    static void onRoute(RouteTracker.Route r) {
        if (r == null || r.size() == 0) {
            // keep the last destination briefly (parking clears the route), then forget it
            if (!Double.isNaN(destLat) && routeClearedAt == 0) routeClearedAt = Drive.now();
            return;
        }
        routeClearedAt = 0;
        double la = r.lat[r.size() - 1], lo = r.lon[r.size() - 1];
        if (Double.isNaN(destLat) || far(destLat, destLon, la, lo, 200)) offered = false;
        destLat = la;
        destLon = lo;
    }

    private static boolean expired() {
        if (routeClearedAt > 0 && Drive.now() - routeClearedAt > DEST_STALE_MS) {
            destLat = Double.NaN;
            destLon = Double.NaN;
            routeClearedAt = 0;
            return true;
        }
        return false;
    }

    static void onFix(RouteTracker.Route r, Location f, float sp) {
        if (!DriveConfig.on(DriveConfig.WALK) || Double.isNaN(destLat) || offered || expired()) return;
        long now = Drive.now();
        if (sp > 15 / 3.6f) {
            drove = true;
            stillSince = 0;
            return;
        }
        if (!drove) return;
        if (sp < 1.5f) {
            if (stillSince == 0) stillSince = now;
            if (now - stillSince >= PARKED_MS) parked(f);
        } else {
            stillSince = 0;
        }
    }

    static void onCarEnded() {
        if (!DriveConfig.on(DriveConfig.WALK) || Double.isNaN(destLat) || offered || !drove || expired()) return;
        Location f = Drive.fix;
        if (f != null) parked(f);
    }

    private static void parked(Location f) {
        float[] d = new float[1];
        Location.distanceBetween(f.getLatitude(), f.getLongitude(), destLat, destLon, d);
        if (d[0] < MIN_WALK_M || d[0] > MAX_WALK_M) return;
        offered = true;
        drove = false;
        Drive.log("walk: parked " + Math.round(d[0]) + " m from the destination");
        Context context = Drive.app();
        if (context == null) return;
        final Intent walk = walkIntent(context, destLat, destLon);
        if (walk == null) return;
        final Activity a = Drive.screen();
        final int meters = (int) d[0];
        if (a != null && !a.isFinishing() && !a.isDestroyed()) {
            try {
                final AlertDialog dlg = new AlertDialog.Builder(a, DriveUi.dialogTheme(a))
                        .setTitle(T.t("Walk to the destination"))
                        .setMessage(T.f("Parked %1$s away. Open walking directions?", RadarApi.distance(meters)))
                        .setPositiveButton(T.t("Open maps"), new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                try {
                                    a.startActivity(walk);
                                } catch (Throwable t) {
                                    Drive.log("walk: " + t);
                                }
                            }
                        })
                        .setNegativeButton(T.t("Not now"), null)
                        .show();
                DriveUi.styleDialog(a, dlg);
                Drive.MAIN.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            if (dlg.isShowing()) dlg.dismiss();
                        } catch (Throwable ignored) {
                        }
                    }
                }, 15_000);
                return;
            } catch (Throwable t) {
                Drive.log("walk: " + t);
            }
        }
        notify(context, walk, meters);
    }

    /** Google Maps walking navigation, else a plain {@code geo:} link; null when no app takes either. */
    static Intent walkIntent(Context context, double lat, double lon) {
        PackageManager pm = context.getPackageManager();
        Intent g = new Intent(Intent.ACTION_VIEW, Uri.parse(String.format(Locale.ROOT,
                "google.navigation:q=%.6f,%.6f&mode=w", lat, lon)));
        g.setPackage("com.google.android.apps.maps");
        g.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (g.resolveActivity(pm) != null) return g;
        Intent geo = new Intent(Intent.ACTION_VIEW, Uri.parse(String.format(Locale.ROOT,
                "geo:%.6f,%.6f?q=%.6f,%.6f", lat, lon, lat, lon)));
        geo.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        // not Waze itself: it would drive there again
        for (android.content.pm.ResolveInfo ri : pm.queryIntentActivities(geo, 0)) {
            if (!ri.activityInfo.packageName.equals(context.getPackageName())) {
                geo.setPackage(ri.activityInfo.packageName);
                return geo;
            }
        }
        return null;
    }

    @android.annotation.SuppressLint("NotificationPermission")
    private static void notify(Context context, Intent walk, int meters) {
        try {
            if (android.os.Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(
                    "android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
                Drive.log("walk: notifications not allowed, no offer");
                return;
            }
            NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            if (nm.getNotificationChannel(CHANNEL) == null) {
                nm.createNotificationChannel(new NotificationChannel(CHANNEL, T.t("Walk to the destination"),
                        NotificationManager.IMPORTANCE_HIGH));
            }
            PendingIntent pi = PendingIntent.getActivity(context, 0x57414c4b, walk,
                    PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            Notification n = new Notification.Builder(context, CHANNEL)
                    .setSmallIcon(android.R.drawable.ic_dialog_map)
                    .setContentTitle(T.t("Walk to the destination"))
                    .setContentText(T.f("%1$s on foot: tap for the walking route", RadarApi.distance(meters)))
                    .setContentIntent(pi)
                    .setAutoCancel(true)
                    .build();
            nm.notify(0x57414c4b, n);
        } catch (Throwable t) {
            Drive.log("walk: notification " + t);
        }
    }

    private static boolean far(double la1, double lo1, double la2, double lo2, int m) {
        float[] d = new float[1];
        Location.distanceBetween(la1, lo1, la2, lo2, d);
        return d[0] > m;
    }
}
