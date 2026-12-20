package dev.filmcraft.extension.spotify.mornye;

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
import android.os.PowerManager;
import android.util.Log;

/**
 * Keeps active Mornye downloads alive when Spotify is backgrounded and exposes
 * a persistent progress notification with a Cancel All action.
 */
public final class MornyeDownloadService extends Service {
    private static final String TAG = "FilmCraftMornye";
    public static final String CHANNEL_ID = "filmcraft_mornye_downloads";
    public static final int NOTIFICATION_ID = 73104;
    public static final String ACTION_UPDATE = "dev.filmcraft.mornye.UPDATE";
    public static final String ACTION_CANCEL_ALL = "dev.filmcraft.mornye.CANCEL_ALL";
    public static final String ACTION_STOP = "dev.filmcraft.mornye.STOP";
    public static final String ACTION_AUTH_WAIT = "dev.filmcraft.mornye.AUTH_WAIT";
    public static final String ACTION_AUTH_CANCEL = "dev.filmcraft.mornye.AUTH_CANCEL";
    public static final String ACTION_AUTH_STOP = "dev.filmcraft.mornye.AUTH_STOP";
    public static final String EXTRA_ACTIVE_COUNT = "active_count";
    public static final String EXTRA_TITLE = "title";
    public static final String EXTRA_DETAIL = "detail";
    public static final String EXTRA_PERCENT = "percent";
    private static final long WAKE_LOCK_TIMEOUT_MS = 30 * 60 * 1000L;
    private static final long AUTH_WAKE_LOCK_TIMEOUT_MS = 6 * 60 * 1000L;

    private PowerManager.WakeLock wakeLock;
    private static volatile boolean serviceRunning = false;
    private static volatile boolean authWaiting = false;
    private static volatile long lastNotifyAtMs = 0L;
    private static volatile String lastNotifyKey = "";
    private static final long MIN_NOTIFY_INTERVAL_MS = 1000L;

    public static void setAuthWaiting(Context ctx, boolean waiting) {
        if (ctx == null) return;
        try {
            if (!waiting) {
                authWaiting = false;
                if (!serviceRunning) {
                    Intent stop = new Intent(ctx, MornyeDownloadService.class).setAction(ACTION_AUTH_STOP);
                    ctx.stopService(stop);
                    NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
                    if (nm != null) nm.cancel(NOTIFICATION_ID);
                }
                return;
            }
            if (serviceRunning) {
                authWaiting = true;
                return;
            }
            authWaiting = true;
            Intent intent = new Intent(ctx, MornyeDownloadService.class).setAction(ACTION_AUTH_WAIT);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                ctx.startForegroundService(intent);
            } else {
                ctx.startService(intent);
            }
        } catch (Throwable t) {
            Log.w(TAG, "Auth foreground service start skipped: " + t.getMessage());
        }
    }

    public static void syncState(Context ctx, int activeCount, String title, String detail, int percent) {
        if (ctx == null) return;
        try {
            if (activeCount <= 0) {
                lastNotifyKey = "";
                lastNotifyAtMs = 0L;
                if (serviceRunning) {
                    serviceRunning = false;
                    Intent stop = new Intent(ctx, MornyeDownloadService.class).setAction(ACTION_STOP);
                    ctx.stopService(stop);
                }
                NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
                if (nm != null) nm.cancel(NOTIFICATION_ID);
                return;
            }
            String safeTitle = title != null ? title : "";
            String safeDetail = detail != null ? detail : "";
            int clamped = Math.max(0, Math.min(100, percent));
            String key = activeCount + "|" + safeTitle + "|" + clamped;
            long now = android.os.SystemClock.elapsedRealtime();

            if (serviceRunning) {
                if (!key.equals(lastNotifyKey) || (now - lastNotifyAtMs) >= MIN_NOTIFY_INTERVAL_MS) {
                    lastNotifyKey = key;
                    lastNotifyAtMs = now;
                    postNotificationDirect(ctx, activeCount, safeTitle, safeDetail, clamped);
                }
                return;
            }

            lastNotifyKey = key;
            lastNotifyAtMs = now;
            Intent intent = new Intent(ctx, MornyeDownloadService.class)
                    .setAction(ACTION_UPDATE)
                    .putExtra(EXTRA_ACTIVE_COUNT, activeCount)
                    .putExtra(EXTRA_TITLE, safeTitle)
                    .putExtra(EXTRA_DETAIL, safeDetail)
                    .putExtra(EXTRA_PERCENT, clamped);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                ctx.startForegroundService(intent);
            } else {
                ctx.startService(intent);
            }
        } catch (Throwable t) {
            // Fall back to direct notification if Android denies foreground start while backgrounded.
            serviceRunning = false;
            Log.w(TAG, "Foreground service start skipped: " + t.getMessage());
            postNotificationDirect(ctx, activeCount, title, detail, percent);
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        ensureChannel(this);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent != null ? intent.getAction() : ACTION_UPDATE;
        if (ACTION_AUTH_CANCEL.equals(action)) {
            authWaiting = false;
            try {
                dev.filmcraft.extension.spotify.auth.SpotifyBrowserAuth.cancelActive();
            } catch (Throwable ignored) {
            }
            if (!serviceRunning) {
                releaseWakeLock();
                stopForegroundCompat();
                stopSelf();
            }
            return START_NOT_STICKY;
        }
        if (ACTION_AUTH_STOP.equals(action)) {
            authWaiting = false;
            if (!serviceRunning) {
                releaseWakeLock();
                stopForegroundCompat();
                stopSelf();
            }
            return START_NOT_STICKY;
        }
        if (ACTION_AUTH_WAIT.equals(action)) {
            authWaiting = true;
            acquireWakeLock(AUTH_WAKE_LOCK_TIMEOUT_MS);
            Notification notification = buildAuthNotification(this);
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
                } else {
                    startForeground(NOTIFICATION_ID, notification);
                }
            } catch (Throwable t) {
                Log.w(TAG, "Auth startForeground failed: " + t.getMessage());
            }
            return START_NOT_STICKY;
        }
        if (ACTION_CANCEL_ALL.equals(action)) {
            serviceRunning = false;
            lastNotifyKey = "";
            lastNotifyAtMs = 0L;
            MornyeDownloadManager.get(this).cancelAll();
            releaseWakeLock();
            stopForegroundCompat();
            stopSelf();
            return START_NOT_STICKY;
        }
        if (ACTION_STOP.equals(action)) {
            serviceRunning = false;
            lastNotifyKey = "";
            lastNotifyAtMs = 0L;
            releaseWakeLock();
            stopForegroundCompat();
            stopSelf();
            return START_NOT_STICKY;
        }

        int active = intent != null ? intent.getIntExtra(EXTRA_ACTIVE_COUNT, 1) : 1;
        String title = intent != null ? intent.getStringExtra(EXTRA_TITLE) : "Mornye downloading";
        String detail = intent != null ? intent.getStringExtra(EXTRA_DETAIL) : "";
        int percent = intent != null ? intent.getIntExtra(EXTRA_PERCENT, 0) : 0;
        if (active <= 0) {
            serviceRunning = false;
            releaseWakeLock();
            stopForegroundCompat();
            stopSelf();
            return START_NOT_STICKY;
        }
        acquireWakeLock();
        Notification notification = buildNotification(this, active, title, detail, percent);
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
            } else {
                startForeground(NOTIFICATION_ID, notification);
            }
            serviceRunning = true;
        } catch (Throwable t) {
            serviceRunning = false;
            Log.w(TAG, "startForeground failed; posting regular notification", t);
            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) nm.notify(NOTIFICATION_ID, notification);
        }
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        serviceRunning = false;
        releaseWakeLock();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void acquireWakeLock() {
        acquireWakeLock(WAKE_LOCK_TIMEOUT_MS);
    }

    private void acquireWakeLock(long timeoutMs) {
        try {
            if (wakeLock == null) {
                PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
                if (pm != null) {
                    wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "FilmCraftMornye:Download");
                    wakeLock.setReferenceCounted(false);
                }
            }
            if (wakeLock != null && !wakeLock.isHeld()) {
                wakeLock.acquire(timeoutMs);
            }
        } catch (Throwable ignored) {
        }
    }

    private void releaseWakeLock() {
        try {
            if (wakeLock != null && wakeLock.isHeld()) {
                wakeLock.release();
            }
        } catch (Throwable ignored) {
        }
    }

    private void stopForegroundCompat() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                stopForeground(STOP_FOREGROUND_REMOVE);
            } else {
                stopForeground(true);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void ensureChannel(Context ctx) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        try {
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            NotificationChannel ch = new NotificationChannel(
                    CHANNEL_ID,
                    "SongCraft Mornye Downloads",
                    NotificationManager.IMPORTANCE_LOW
            );
            ch.setDescription("Progress and status for SongCraft Mornye downloads");
            nm.createNotificationChannel(ch);
        } catch (Throwable ignored) {
        }
    }

    private static void postNotificationDirect(Context ctx, int active, String title, String detail, int percent) {
        try {
            ensureChannel(ctx);
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            if (active <= 0) {
                nm.cancel(NOTIFICATION_ID);
            } else {
                nm.notify(NOTIFICATION_ID, buildNotification(ctx, active, title, detail, percent));
            }
        } catch (Throwable ignored) {
        }
    }

    private static Notification buildNotification(Context ctx, int active, String title, String detail, int percent) {
        ensureChannel(ctx);
        int clamped = Math.max(0, Math.min(100, percent));
        Intent cancelIntent = new Intent(ctx, MornyeDownloadService.class).setAction(ACTION_CANCEL_ALL);
        int piFlags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        PendingIntent cancelPi = PendingIntent.getService(ctx, 1, cancelIntent, piFlags);

        Notification.Builder b = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? new Notification.Builder(ctx, CHANNEL_ID)
                : new Notification.Builder(ctx);
        b.setSmallIcon(android.R.drawable.stat_sys_download)
                .setContentTitle("SongCraft Mornye (" + active + " active)")
                .setContentText((title != null && !title.isEmpty()) ? title : "Preparing download")
                .setOnlyAlertOnce(true)
                .setOngoing(true)
                .setProgress(100, clamped, clamped == 0)
                .addAction(new Notification.Action.Builder(
                        android.R.drawable.ic_menu_close_clear_cancel,
                        "Cancel All",
                        cancelPi
                ).build());
        if (detail != null && !detail.isEmpty()) {
            b.setSubText(detail);
        }
        return b.build();
    }

    private static Notification buildAuthNotification(Context ctx) {
        ensureChannel(ctx);
        Intent cancelIntent = new Intent(ctx, MornyeDownloadService.class).setAction(ACTION_AUTH_CANCEL);
        int piFlags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        PendingIntent cancelPi = PendingIntent.getService(ctx, 2, cancelIntent, piFlags);

        Notification.Builder b = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? new Notification.Builder(ctx, CHANNEL_ID)
                : new Notification.Builder(ctx);
        b.setSmallIcon(android.R.drawable.ic_lock_idle_lock)
                .setContentTitle("Browser Sign-In")
                .setContentText("Waiting for sign-in callback from browser")
                .setOnlyAlertOnce(true)
                .setOngoing(true)
                .addAction(new Notification.Action.Builder(
                        android.R.drawable.ic_menu_close_clear_cancel,
                        "Cancel",
                        cancelPi
                ).build());
        return b.build();
    }
}
