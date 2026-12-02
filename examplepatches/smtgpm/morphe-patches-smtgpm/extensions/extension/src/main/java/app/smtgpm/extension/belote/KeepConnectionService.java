/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.extension.belote;

import android.app.ActivityManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

/**
 * Foreground service started while the game runs in the background (KeepConnectionPatch).
 * Android freezes cached background apps after a few seconds, network threads included; a
 * foreground service keeps the process running, so the table connection stays alive.
 * Declared in the manifest by the patch.
 */
public final class KeepConnectionService extends Service {
    private static final String TAG = "KeepConnection";
    /** Minimum importance: no status bar icon, no sound, folded in the shade. */
    private static final String CHANNEL = "keep_connection_min";
    /** Earlier channel (low importance); a channel's importance cannot be lowered once created. */
    private static final String OLD_CHANNEL = "keep_connection";
    private static final int NOTIFICATION_ID = 0x6b63;

    /** How long the process is kept from being frozen in the background. */
    private static final long GRACE_MILLIS = 5 * 60 * 1000L;
    /** How often the service checks that it is still needed. */
    private static final long CHECK_MILLIS = 15 * 1000L;

    private final Handler handler = new Handler(Looper.getMainLooper());
    /** End of the grace period, on the clock that keeps counting while the phone sleeps. */
    private long deadline;

    /**
     * Stops the service once the grace period is over or the game has no window left (closed in
     * a way that skipped the other stops). Handler delays pause while the phone sleeps, so the
     * deadline is checked against elapsedRealtime on every tick rather than trusted to one delay.
     */
    private final Runnable check = new Runnable() {
        @Override
        public void run() {
            if (SystemClock.elapsedRealtime() >= deadline) {
                Log.i(TAG, "Still in the background after " + GRACE_MILLIS / 1000 + " s: no longer kept connected");
                stopSelf();
            } else if (!gameHasWindow()) {
                Log.i(TAG, "Game closed: no longer kept connected");
                stopSelf();
            } else {
                handler.postDelayed(this, CHECK_MILLIS);
            }
        }
    };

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
        manager.deleteNotificationChannel(OLD_CHANNEL);
        NotificationChannel channel = new NotificationChannel(
                CHANNEL, "Game kept connected", NotificationManager.IMPORTANCE_MIN);
        channel.setShowBadge(false);
        manager.createNotificationChannel(channel);

        Intent launch = getPackageManager().getLaunchIntentForPackage(getPackageName());
        Notification.Builder builder = new Notification.Builder(this, CHANNEL)
                .setSmallIcon(getApplicationInfo().icon)
                .setContentTitle("Game still connected")
                .setContentText("Come back within 5 minutes to keep your seat.")
                .setOngoing(true)
                .setShowWhen(false);
        if (Build.VERSION.SDK_INT >= 31) {
            // Shown only if the game stays in the background for more than ~10 s.
            builder.setForegroundServiceBehavior(Notification.FOREGROUND_SERVICE_DEFERRED);
        }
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
        if (!gameHasWindow()) {
            // Android restarts a service whose process died mid-start (the game closing just as
            // it went to the background), in a new process without the game: nothing to keep.
            Log.i(TAG, "Started without the game: stopping");
            stopSelf();
            return START_NOT_STICKY;
        }
        deadline = SystemClock.elapsedRealtime() + GRACE_MILLIS;
        handler.removeCallbacks(check);
        handler.postDelayed(check, CHECK_MILLIS);
        return START_NOT_STICKY;
    }

    /** Whether the game still has a task in the recent apps. */
    private boolean gameHasWindow() {
        try {
            return !getSystemService(ActivityManager.class).getAppTasks().isEmpty();
        } catch (Exception e) {
            return true;
        }
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(check);
        super.onDestroy();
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
