package fr.josselinonduty.snapchat.tools;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

/**
 * Camera-type foreground service for the headless photo Snap engine.
 *
 * Android 14+ refuses to START a camera FGS while the app is in the background (it needs a visible
 * activity or one of the while-in-use exemptions we do not hold). So the service is "prewarmed"
 * while Snapchat is in the foreground (ACTION_KEEPALIVE): once it is already running with type
 * camera, background alarm runs reuse it via triggerWarmRun() with no Activity and no UI. If a run
 * arrives while the service is not warm, onStartCommand still starts it the old way (works when
 * the caller is foreground, e.g. the in-app Send now button).
 */
public final class HeadlessSnapService extends Service {
    private static final String TAG = "SnapTweaksHeadless";
    private static final String CHANNEL_ID = "snaptweaks_headless_camera";
    private static final int NOTIF_ID = 42077;
    public static final String ACTION_KEEPALIVE = "fr.josselinonduty.snapchat.action.HEADLESS_KEEPALIVE";
    public static final String ACTION_RUN = "fr.josselinonduty.snapchat.action.HEADLESS_RUN";

    private static volatile HeadlessSnapService instance;
    private static volatile boolean foregroundActive = false;
    private boolean workerRunning = false;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public static boolean isWarm() {
        return instance != null && foregroundActive;
    }

    /** Called from HeadlessSnapRunner when the service is already warm; runs on the main thread. */
    public static void triggerWarmRun() {
        final HeadlessSnapService s = instance;
        if (s == null) return;
        s.mainHandler.post(s::startWorkerIfIdle);
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        ensureChannel(this);
    }

    @Override
    public void onDestroy() {
        if (instance == this) instance = null;
        foregroundActive = false;
        super.onDestroy();
    }

    private static void ensureChannel(Context context) {
        try {
            if (Build.VERSION.SDK_INT >= 26) {
                NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
                if (nm != null && nm.getNotificationChannel(CHANNEL_ID) == null) {
                    NotificationChannel ch = new NotificationChannel(CHANNEL_ID, "SnapTweaks camera capture",
                            NotificationManager.IMPORTANCE_LOW);
                    ch.setDescription("Background photo Snap capture");
                    ch.setShowBadge(false);
                    nm.createNotificationChannel(ch);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private Notification buildNotification(boolean running) {
        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) {
            b = new Notification.Builder(this, CHANNEL_ID);
        } else {
            b = new Notification.Builder(this);
        }
        b.setContentTitle("SnapTweaks Photo Snap")
                .setContentText(running ? "Capturing with the camera in background\u2026"
                        : "Camera ready for background photo Snaps")
                .setSmallIcon(android.R.drawable.ic_menu_camera)
                .setOngoing(true);
        return b.build();
    }

    private void updateNotification(boolean running) {
        try {
            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) nm.notify(NOTIF_ID, buildNotification(running));
        } catch (Throwable ignored) {
        }
    }

    private void startForegroundCamera(boolean running) {
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(NOTIF_ID, buildNotification(running), ServiceInfo.FOREGROUND_SERVICE_TYPE_CAMERA);
        } else {
            startForeground(NOTIF_ID, buildNotification(running));
        }
        foregroundActive = true;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent == null ? ACTION_RUN : intent.getAction();
        if (!foregroundActive) {
            try {
                startForegroundCamera(ACTION_RUN.equals(action));
            } catch (Throwable t) {
                Log.w(TAG, "startForeground(camera) failed: " + t);
                HeadlessSnapRunner.onServiceFinished(false,
                        "Error: camera foreground service could not start in background — open Snapchat once with Headless engine selected so it can prewarm ("
                                + t.getClass().getSimpleName() + ")");
                stopSelf();
                return START_NOT_STICKY;
            }
        }
        if (ACTION_RUN.equals(action)) {
            startWorkerIfIdle();
        } else {
            updateNotification(false);
        }
        return START_STICKY;
    }

    private void startWorkerIfIdle() {
        if (workerRunning) return;
        workerRunning = true;
        updateNotification(true);
        final Context app = getApplicationContext();
        new Thread(() -> {
            boolean ok = false;
            String status;
            try {
                String result = HeadlessSnapRunner.execute(app);
                ok = result != null && result.startsWith("Done:");
                status = result == null ? "Error: headless run returned nothing" : result;
            } catch (Throwable t) {
                status = "Error: " + t.getClass().getSimpleName() + " " + (t.getMessage() == null ? "" : t.getMessage());
            }
            HeadlessSnapRunner.onServiceFinished(ok, status);
            workerRunning = false;
            if (foregroundActive) updateNotification(false);
        }, "SnapTweaksHeadlessWorker").start();
    }
}
