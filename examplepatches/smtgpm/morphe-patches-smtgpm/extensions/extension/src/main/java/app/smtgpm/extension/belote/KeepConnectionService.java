/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.extension.belote;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

/**
 * Foreground service started while the game runs in the background (KeepConnectionPatch).
 * Android freezes cached background apps after a few seconds, network threads included; a
 * foreground service keeps the process running, so the table connection stays alive.
 * Declared in the manifest by the patch.
 */
public final class KeepConnectionService extends Service {
    private static final String TAG = "KeepConnection";
    private static final String CHANNEL = "keep_connection";
    private static final int NOTIFICATION_ID = 0x6b63;

    static void start(Context context) {
        try {
            context.startForegroundService(new Intent(context, KeepConnectionService.class));
        } catch (Exception e) {
            // e.g. ForegroundServiceStartNotAllowedException: the game is then frozen as before.
            Log.w(TAG, "Cannot start the foreground service", e);
        }
    }

    static void stop(Context context) {
        try {
            context.stopService(new Intent(context, KeepConnectionService.class));
        } catch (Exception e) {
            Log.w(TAG, "Cannot stop the foreground service", e);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        NotificationManager manager = getSystemService(NotificationManager.class);
        manager.createNotificationChannel(new NotificationChannel(
                CHANNEL, "Game kept connected", NotificationManager.IMPORTANCE_LOW));

        Intent launch = getPackageManager().getLaunchIntentForPackage(getPackageName());
        Notification.Builder builder = new Notification.Builder(this, CHANNEL)
                .setSmallIcon(getApplicationInfo().icon)
                .setContentTitle("Game still connected")
                .setContentText("Come back within 5 minutes to keep your seat.")
                .setOngoing(true);
        if (launch != null) {
            builder.setContentIntent(PendingIntent.getActivity(this, 0, launch, PendingIntent.FLAG_IMMUTABLE));
        }

        try {
            if (Build.VERSION.SDK_INT >= 34) {
                startForeground(NOTIFICATION_ID, builder.build(), ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
            } else {
                startForeground(NOTIFICATION_ID, builder.build());
            }
        } catch (Exception e) {
            Log.w(TAG, "Cannot enter the foreground", e);
            stopSelf();
        }
        return START_NOT_STICKY;
    }

    /** The game was swiped away from the recent apps: stop, with its notification. */
    @Override
    public void onTaskRemoved(Intent rootIntent) {
        stopSelf();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
