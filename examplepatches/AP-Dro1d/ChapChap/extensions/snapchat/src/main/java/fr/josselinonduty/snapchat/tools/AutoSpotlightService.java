package fr.josselinonduty.snapchat.tools;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;
import android.util.Log;

import fr.josselinonduty.snapchat.Loc;
import fr.josselinonduty.snapchat.Prefs;

/**
 * Foreground-service host for the scheduled Auto Spotlight run. Alarm broadcasts are short-lived
 * (goAsync is still bounded by the broadcast ANR window), so the actual download + invisible
 * Spotlight upload runs here with an ongoing low-importance notification and a partial wake lock.
 * The next 2-3 minute slot is armed before the run begins so an interrupted process still leaves
 * the loop scheduled.
 */
public final class AutoSpotlightService extends Service {
    private static final String TAG = "SnapTweaksAutoSpotlight";
    private static final String CHANNEL_ID = "snaptweaks_auto_spotlight_bg";
    private static final int NOTIF_ID = 4213;
    private static final long WAKELOCK_TIMEOUT_MS = 10L * 60L * 1000L;

    private PowerManager.WakeLock wake;
    private boolean runStarted;
    private boolean finished;

    /** Starts the foreground service; throws when Android denies the background FGS launch. */
    public static void start(Context context) {
        if (context == null) throw new IllegalArgumentException("context == null");
        Context app = context.getApplicationContext();
        if (app == null) app = context;
        Intent intent = new Intent(app, AutoSpotlightService.class);
        if (Build.VERSION.SDK_INT >= 26) app.startForegroundService(intent);
        else app.startService(intent);
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (finished) {
            stopSelf();
            return START_NOT_STICKY;
        }
        if (!runStarted) {
            runStarted = true;
            final Context app = getApplicationContext();
            Prefs.init(app);
            startForegroundCompat();
            acquireWake();
            try {
                AutoSpotlightScheduler.scheduleAfterRun(app);
            } catch (Throwable ignored) {
            }
            try {
                AutoSpotlightRunner.run(app, (success, status) -> finishRun(app, success, status), true);
            } catch (Throwable t) {
                Log.w(TAG, "Auto Spotlight service run failed to start: " + t);
                finishRun(app, false, "Error: " + t);
            }
        }
        return START_NOT_STICKY;
    }

    private void startForegroundCompat() {
        try {
            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null && Build.VERSION.SDK_INT >= 26 && nm.getNotificationChannel(CHANNEL_ID) == null) {
                NotificationChannel ch = new NotificationChannel(CHANNEL_ID, Loc.t("Auto Spotlight background"),
                        NotificationManager.IMPORTANCE_LOW);
                ch.setDescription(Loc.t("Keeps scheduled Auto Spotlight uploads running while Snapchat is in the background"));
                ch.setShowBadge(false);
                ch.setSound(null, null);
                nm.createNotificationChannel(ch);
            }
            Notification.Builder b = Build.VERSION.SDK_INT >= 26
                    ? new Notification.Builder(this, CHANNEL_ID) : new Notification.Builder(this);
            b.setSmallIcon(android.R.drawable.stat_notify_sync)
                    .setContentTitle(Loc.t("Auto Spotlight"))
                    .setContentText(Loc.t("Running scheduled Spotlight check…"))
                    .setOngoing(true)
                    .setOnlyAlertOnce(true);
            Notification n = b.build();
            if (Build.VERSION.SDK_INT >= 34) {
                try {
                    startForeground(NOTIF_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
                } catch (Throwable t) {
                    startForeground(NOTIF_ID, n);
                }
            } else {
                startForeground(NOTIF_ID, n);
            }
        } catch (Throwable t) {
            Log.w(TAG, "startForeground failed: " + t);
        }
    }

    private void acquireWake() {
        try {
            PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
            if (pm == null) return;
            PowerManager.WakeLock lock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,
                    "SnapTweaks:AutoSpotlightService");
            lock.setReferenceCounted(false);
            lock.acquire(WAKELOCK_TIMEOUT_MS);
            wake = lock;
        } catch (Throwable t) {
            Log.w(TAG, "service wake lock failed: " + t);
        }
    }

    private void finishRun(Context app, boolean success, String status) {
        if (finished) return;
        finished = true;
        try {
            AutoSpotlightScheduler.scheduleAfterRun(app);
        } catch (Throwable ignored) {
        }
        releaseWake();
        try {
            if (Build.VERSION.SDK_INT >= 24) stopForeground(STOP_FOREGROUND_REMOVE);
            else stopForeground(true);
        } catch (Throwable ignored) {
        }
        stopSelf();
    }

    private void releaseWake() {
        try {
            if (wake != null && wake.isHeld()) wake.release();
        } catch (Throwable ignored) {
        }
        wake = null;
    }

    @Override
    public void onDestroy() {
        releaseWake();
        super.onDestroy();
    }
}
