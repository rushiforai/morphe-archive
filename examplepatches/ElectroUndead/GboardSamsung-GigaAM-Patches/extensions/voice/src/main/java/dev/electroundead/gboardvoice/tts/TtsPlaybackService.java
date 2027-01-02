package dev.electroundead.gboardvoice.tts;

import android.app.Notification;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;
import android.os.SystemClock;
import android.util.Log;

/**
 * Lightweight {@code mediaPlayback} ForegroundService + {@link PowerManager#PARTIAL_WAKE_LOCK}
 * keeper that prevents Android / OEM battery managers (OriginOS, MIUI, One UI) from freezing
 * Gboard ASR or sleeping the CPU between sentences when reading long articles with the screen off.
 *
 * <p>Reuses the exact same compact TTS notification ({@link TtsNotificationHelper#NOTIFICATION_ID})
 * so no duplicate notification is ever shown. On Android 14+ if foreground-service start is ever
 * disallowed from a background context, transparently falls back to posting the notification and
 * holding the partial wake lock without failing playback.
 */
public final class TtsPlaybackService extends Service {
    private static final String TAG = "GboardTtsPlaybackSvc";
    private static final String EXTRA_CHUNK = "chunk";
    private static final String EXTRA_TOTAL = "total";
    private static final String WAKELOCK_TAG = "GboardASR:TtsPlayback";
    /** Safety ceiling per acquire so a crashed process can never hold the CPU awake forever. */
    private static final long WAKELOCK_TIMEOUT_MS = 45L * 60L * 1000L;
    private static final long WAKELOCK_RENEW_INTERVAL_MS = 15L * 60L * 1000L;

    private static final Object LOCK = new Object();
    private static volatile TtsPlaybackService activeInstance;
    private static volatile boolean shouldBeRunning = false;
    private static volatile boolean running = false;
    private static volatile int latestChunk = 1;
    private static volatile int latestTotal = 1;

    private static PowerManager.WakeLock sWakeLock;
    private static long sWakeLockAcquiredAtMs = 0L;

    /**
     * Starts the foreground playback keeper on first chunk (or updates the notification and
     * renews the partial wake lock on subsequent chunks). Safe to call from any thread or JVM tests.
     */
    public static void startOrUpdate(Context context, int currentOneBased, int totalChunks) {
        if (context == null) return;
        Context appCtx = context.getApplicationContext();
        if (appCtx == null) appCtx = context;

        int cur = Math.max(1, currentOneBased);
        int total = Math.max(1, totalChunks);
        boolean needStartService;
        synchronized (LOCK) {
            shouldBeRunning = true;
            latestChunk = cur;
            latestTotal = total;
            needStartService = !running;
        }

        ensureWakeLock(appCtx);

        if (!needStartService) {
            TtsNotificationHelper.showOrUpdate(appCtx, cur, total);
            return;
        }

        try {
            Intent intent = new Intent(appCtx, TtsPlaybackService.class);
            intent.putExtra(EXTRA_CHUNK, cur);
            intent.putExtra(EXTRA_TOTAL, total);
            if (Build.VERSION.SDK_INT >= 26) {
                appCtx.startForegroundService(intent);
            } else {
                appCtx.startService(intent);
            }
        } catch (Throwable t) {
            Log.w(TAG, "Foreground service start fell back to regular notification: " + t.getMessage());
            TtsNotificationHelper.showOrUpdate(appCtx, cur, total);
        }
    }

    /** Stops the foreground playback keeper, releases the partial wake lock, and cancels the notification. */
    public static void stop(Context context) {
        TtsPlaybackService inst;
        synchronized (LOCK) {
            shouldBeRunning = false;
            running = false;
            inst = activeInstance;
        }
        releaseWakeLock();

        if (inst != null) {
            inst.stopSelfCleanly();
        }
        if (context != null) {
            Context appCtx = context.getApplicationContext();
            if (appCtx == null) appCtx = context;
            try {
                appCtx.stopService(new Intent(appCtx, TtsPlaybackService.class));
            } catch (Throwable ignored) {
            }
            TtsNotificationHelper.cancel(appCtx);
        }
    }

    public static boolean isRunning() {
        return running;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        synchronized (LOCK) {
            activeInstance = this;
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        int cur = intent != null ? intent.getIntExtra(EXTRA_CHUNK, latestChunk) : latestChunk;
        int total = intent != null ? intent.getIntExtra(EXTRA_TOTAL, latestTotal) : latestTotal;

        // Always promote to foreground immediately so Android O+ never raises
        // ForegroundServiceDidNotStartInTimeException even if playback stopped in the meantime.
        boolean promoted = promoteToForeground(cur, total);
        if (!promoted || !shouldBeRunning) {
            stopSelfCleanly();
            return START_NOT_STICKY;
        }

        synchronized (LOCK) {
            activeInstance = this;
            running = true;
        }
        ensureWakeLock(this);
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        synchronized (LOCK) {
            running = false;
            if (activeInstance == this) {
                activeInstance = null;
            }
        }
        if (!shouldBeRunning) {
            releaseWakeLock();
        }
        super.onDestroy();
    }

    private boolean promoteToForeground(int cur, int total) {
        try {
            Notification notification = TtsNotificationHelper.buildNotification(this, cur, total);
            if (notification == null) {
                notification = Build.VERSION.SDK_INT >= 26
                        ? new Notification.Builder(this, TtsNotificationHelper.CHANNEL_ID)
                                .setSmallIcon(android.R.drawable.ic_lock_silent_mode_off)
                                .setContentTitle("Озвучка")
                                .setOngoing(true)
                                .build()
                        : new Notification.Builder(this)
                                .setSmallIcon(android.R.drawable.ic_lock_silent_mode_off)
                                .setContentTitle("Озвучка")
                                .setOngoing(true)
                                .build();
            }
            if (Build.VERSION.SDK_INT >= 29) {
                startForeground(
                        TtsNotificationHelper.NOTIFICATION_ID,
                        notification,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
            } else {
                startForeground(TtsNotificationHelper.NOTIFICATION_ID, notification);
            }
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "startForeground failed: " + t.getMessage());
            return false;
        }
    }

    private void stopSelfCleanly() {
        try {
            if (Build.VERSION.SDK_INT >= 24) {
                stopForeground(STOP_FOREGROUND_REMOVE);
            } else {
                @SuppressWarnings("deprecation")
                boolean remove = true;
                stopForeground(remove);
            }
        } catch (Throwable ignored) {
        }
        try {
            stopSelf();
        } catch (Throwable ignored) {
        }
    }

    private static void ensureWakeLock(Context context) {
        if (context == null) return;
        synchronized (LOCK) {
            if (!shouldBeRunning) return;
            long now = safeElapsedRealtime();
            if (sWakeLock != null && sWakeLock.isHeld()
                    && (now - sWakeLockAcquiredAtMs) < WAKELOCK_RENEW_INTERVAL_MS) {
                return;
            }
            try {
                if (sWakeLock == null) {
                    PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
                    if (pm == null) return;
                    sWakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, WAKELOCK_TAG);
                    sWakeLock.setReferenceCounted(false);
                }
                sWakeLock.acquire(WAKELOCK_TIMEOUT_MS);
                sWakeLockAcquiredAtMs = now;
            } catch (Throwable ignored) {
            }
        }
    }

    private static void releaseWakeLock() {
        synchronized (LOCK) {
            if (sWakeLock != null) {
                try {
                    if (sWakeLock.isHeld()) {
                        sWakeLock.release();
                    }
                } catch (Throwable ignored) {
                }
            }
            sWakeLockAcquiredAtMs = 0L;
        }
    }

    private static long safeElapsedRealtime() {
        try {
            return SystemClock.elapsedRealtime();
        } catch (Throwable ignored) {
            return System.nanoTime() / 1_000_000L;
        }
    }
}
