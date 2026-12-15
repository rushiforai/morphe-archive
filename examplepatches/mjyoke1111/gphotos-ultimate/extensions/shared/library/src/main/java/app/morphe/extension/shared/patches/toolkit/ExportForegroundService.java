package app.morphe.extension.shared.patches.toolkit;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;

import app.morphe.extension.shared.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Foreground Service ({@code dataSync}) hosting long-running Morphe Toolkit exports,
 * Safe Offloads, and bulk batch database operations detached from any UI {@code Activity}.
 */
public class ExportForegroundService extends Service {

    public static final String ACTION_START_EXPORT = "app.morphe.toolkit.ACTION_START_EXPORT";
    public static final String ACTION_PAUSE_EXPORT = "app.morphe.toolkit.ACTION_PAUSE_EXPORT";
    public static final String ACTION_RESUME_EXPORT = "app.morphe.toolkit.ACTION_RESUME_EXPORT";
    public static final String ACTION_CANCEL_EXPORT = "app.morphe.toolkit.ACTION_CANCEL_EXPORT";
    public static final String ACTION_START_BATCH = "app.morphe.toolkit.ACTION_START_BATCH";

    public static final int EXPORT_NOTIF_ID = 0x4D5058; // "MPX"
    public static final int BATCH_NOTIF_ID = 0x4D5041;  // "MPA"
    private static final String EXPORT_CHANNEL_ID = "morphe_export";
    private static final String BATCH_CHANNEL_ID = "morphe_actions";

    public interface BatchCompletionCallback {
        void onBatchComplete(StorageScanner.ActionResult result);
    }

    public static final class BatchRequest {
        public final StorageScanner.AccountInfo account;
        public final String actionId;
        public final String actionTitle;
        public final List<StorageScanner.MediaItem> items;
        public final String param;
        public final BatchCompletionCallback callback;

        public BatchRequest(StorageScanner.AccountInfo account, String actionId, String actionTitle,
                            List<StorageScanner.MediaItem> items, String param,
                            BatchCompletionCallback callback) {
            this.account = account;
            this.actionId = actionId;
            this.actionTitle = actionTitle;
            this.items = items != null ? new ArrayList<>(items) : new ArrayList<>();
            this.param = param;
            this.callback = callback;
        }
    }

    private static final ConcurrentLinkedQueue<BatchRequest> PENDING_BATCH_QUEUE = new ConcurrentLinkedQueue<>();

    private final ExecutorService exportCoordinator = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "MorpheExportServiceCoordinator");
        t.setPriority(Thread.NORM_PRIORITY - 1);
        return t;
    });
    private final ExecutorService batchCoordinator = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "MorpheBatchServiceCoordinator");
        t.setPriority(Thread.NORM_PRIORITY - 1);
        return t;
    });

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final AtomicBoolean exportActive = new AtomicBoolean(false);
    private final AtomicBoolean batchActive = new AtomicBoolean(false);
    private NotificationManager nm;

    public static void startExport(Context context) {
        if (context == null) return;
        dispatchServiceIntent(context.getApplicationContext(), ACTION_START_EXPORT);
    }

    public static void pauseExport(Context context) {
        if (context == null) return;
        Context appCtx = context.getApplicationContext();
        MediaExportEngine.getInstance(appCtx).pauseSession("Paused by user");
        dispatchServiceIntent(appCtx, ACTION_PAUSE_EXPORT);
    }

    public static void resumeExport(Context context) {
        if (context == null) return;
        Context appCtx = context.getApplicationContext();
        MediaExportEngine.getInstance(appCtx).prepareResumeSession();
        dispatchServiceIntent(appCtx, ACTION_RESUME_EXPORT);
    }

    public static void cancelExport(Context context) {
        if (context == null) return;
        Context appCtx = context.getApplicationContext();
        MediaExportEngine.getInstance(appCtx).cancelSession();
        dispatchServiceIntent(appCtx, ACTION_CANCEL_EXPORT);
    }

    public static void startBatchAction(Context context, BatchRequest request) {
        if (context == null || request == null) return;
        PENDING_BATCH_QUEUE.add(request);
        dispatchServiceIntent(context.getApplicationContext(), ACTION_START_BATCH);
    }

    private static void dispatchServiceIntent(Context appCtx, String action) {
        Intent intent = new Intent(appCtx, ExportForegroundService.class);
        intent.setAction(action);
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                appCtx.startForegroundService(intent);
            } else {
                appCtx.startService(intent);
            }
        } catch (Throwable t) {
            Logger.printException(() -> "Failed starting ExportForegroundService: " + action, t);
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        ensureChannels();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent != null ? intent.getAction() : ACTION_START_EXPORT;
        if (ACTION_PAUSE_EXPORT.equals(action)) {
            MediaExportEngine engine = MediaExportEngine.getInstance(this);
            engine.pauseSession("Paused by user");
            postPausedNotification(engine.getSnapshot());
            stopForegroundIfIdle(true);
            return START_NOT_STICKY;
        }
        if (ACTION_CANCEL_EXPORT.equals(action)) {
            MediaExportEngine.getInstance(this).cancelSession();
            if (nm != null) {
                try { nm.cancel(EXPORT_NOTIF_ID); } catch (Throwable ignored) {}
            }
            stopForegroundIfIdle(true);
            return START_NOT_STICKY;
        }
        if (ACTION_START_BATCH.equals(action)) {
            BatchRequest req = PENDING_BATCH_QUEUE.poll();
            if (req != null) {
                promoteForeground(BATCH_NOTIF_ID, buildBatchNotification(req.actionTitle, "Processing " + req.items.size() + " items...", true));
                runBatchJob(req);
            } else {
                stopForegroundIfIdle(false);
            }
            return START_NOT_STICKY;
        }

        // ACTION_START_EXPORT or ACTION_RESUME_EXPORT
        MediaExportEngine engine = MediaExportEngine.getInstance(this);
        if (ACTION_RESUME_EXPORT.equals(action)) {
            engine.prepareResumeSession();
        }
        promoteForeground(EXPORT_NOTIF_ID, buildExportNotification(engine.getSnapshot(), true));
        startExportJob();
        return START_NOT_STICKY;
    }

    @Override
    public void onTimeout(int startId, int fgsType) {
        // Android 15+ dataSync foreground quota reached: checkpoint cleanly and pause without crashing.
        MediaExportEngine engine = MediaExportEngine.getInstance(this);
        engine.pauseSession("Paused after OS time limit — tap Resume");
        postPausedNotification(engine.getSnapshot());
        stopForegroundCompat(false);
        stopSelf();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        exportCoordinator.shutdownNow();
        batchCoordinator.shutdownNow();
    }

    private void startExportJob() {
        if (!exportActive.compareAndSet(false, true)) {
            return;
        }
        exportCoordinator.execute(() -> {
            PowerManager.WakeLock wakeLock = null;
            WifiManager.WifiLock wifiLock = null;
            MediaExportEngine engine = MediaExportEngine.getInstance(this);

            MediaExportEngine.EngineListener notifListener = new MediaExportEngine.EngineListener() {
                @Override
                public void onProgressUpdated(ExportSessionLedger.SessionSnapshot snapshot) {
                    if (nm != null && snapshot.state == ExportSessionLedger.SessionState.RUNNING) {
                        try {
                            nm.notify(EXPORT_NOTIF_ID, buildExportNotification(snapshot, true));
                        } catch (Throwable ignored) {}
                    }
                }

                @Override
                public void onSessionFinished(ExportSessionLedger.SessionSnapshot snapshot) {
                    // Handled synchronously below after executeBlocking returns.
                }
            };

            try {
                try {
                    PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
                    if (pm != null) {
                        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Morphe:ToolkitExportWakeLock");
                        wakeLock.acquire();
                    }
                } catch (Throwable ignored) {}
                try {
                    WifiManager wm = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
                    if (wm != null) {
                        wifiLock = wm.createWifiLock(WifiManager.WIFI_MODE_FULL_HIGH_PERF, "Morphe:ToolkitExportWifiLock");
                        wifiLock.acquire();
                    }
                } catch (Throwable ignored) {}

                engine.addListener(notifListener);
                ExportSessionLedger.SessionSnapshot finalSnap = engine.executeBlocking();
                postFinalExportNotification(finalSnap);
            } finally {
                engine.removeListener(notifListener);
                if (wakeLock != null && wakeLock.isHeld()) {
                    try { wakeLock.release(); } catch (Throwable ignored) {}
                }
                if (wifiLock != null && wifiLock.isHeld()) {
                    try { wifiLock.release(); } catch (Throwable ignored) {}
                }
                exportActive.set(false);
                stopForegroundIfIdle(finalDetachNotification());
            }
        });
    }

    private boolean finalDetachNotification() {
        ExportSessionLedger.SessionState st = MediaExportEngine.getInstance(this).getLedger().state;
        return st == ExportSessionLedger.SessionState.CANCELLED;
    }

    private void runBatchJob(BatchRequest req) {
        batchActive.set(true);
        batchCoordinator.execute(() -> {
            PowerManager.WakeLock wakeLock = null;
            try {
                try {
                    PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
                    if (pm != null) {
                        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Morphe:ToolkitBatchWakeLock");
                        wakeLock.acquire();
                    }
                } catch (Throwable ignored) {}

                StorageScanner.sActionProgressCallback = msg -> {
                    if (nm != null) {
                        try {
                            nm.notify(BATCH_NOTIF_ID, buildBatchNotification(req.actionTitle, msg, true));
                        } catch (Throwable ignored) {}
                    }
                };
                StorageScanner.ActionResult res = StorageScanner.executeDatabaseAction(
                        getApplicationContext(), req.account, req.actionId, req.items, req.param);
                StorageScanner.sActionProgressCallback = null;

                if (nm != null) {
                    try {
                        nm.notify(BATCH_NOTIF_ID, buildBatchNotification(req.actionTitle, res.message, false));
                        mainHandler.postDelayed(() -> {
                            try { nm.cancel(BATCH_NOTIF_ID); } catch (Throwable ignored) {}
                        }, 5000L);
                    } catch (Throwable ignored) {}
                }
                if (req.callback != null) {
                    mainHandler.post(() -> req.callback.onBatchComplete(res));
                }
            } catch (Throwable t) {
                Logger.printException(() -> "Batch action execution failed", t);
                StorageScanner.sActionProgressCallback = null;
                if (req.callback != null) {
                    StorageScanner.ActionResult errRes = new StorageScanner.ActionResult(false, 0, "Action failed: " + t.getMessage());
                    mainHandler.post(() -> req.callback.onBatchComplete(errRes));
                }
            } finally {
                if (wakeLock != null && wakeLock.isHeld()) {
                    try { wakeLock.release(); } catch (Throwable ignored) {}
                }
                BatchRequest next = PENDING_BATCH_QUEUE.poll();
                if (next != null) {
                    runBatchJob(next);
                } else {
                    batchActive.set(false);
                    stopForegroundIfIdle(false);
                }
            }
        });
    }

    private void promoteForeground(int id, Notification notification) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(id, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
            } else {
                startForeground(id, notification);
            }
        } catch (Throwable t) {
            Logger.printException(() -> "startForeground failed", t);
        }
    }

    private void stopForegroundIfIdle(boolean removeNotification) {
        if (!exportActive.get() && !batchActive.get() && PENDING_BATCH_QUEUE.isEmpty()) {
            stopForegroundCompat(removeNotification);
            stopSelf();
        }
    }

    private void stopForegroundCompat(boolean removeNotification) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                stopForeground(removeNotification ? STOP_FOREGROUND_REMOVE : STOP_FOREGROUND_DETACH);
            } else {
                @SuppressWarnings("deprecation")
                boolean legacyRemove = removeNotification;
                stopForeground(legacyRemove);
            }
        } catch (Throwable ignored) {}
    }

    private void ensureChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && nm != null) {
            try {
                NotificationChannel chExport = new NotificationChannel(EXPORT_CHANNEL_ID, "Media Export", NotificationManager.IMPORTANCE_LOW);
                chExport.setDescription("Shows progress when exporting photos and videos");
                chExport.enableVibration(false);
                chExport.setSound(null, null);
                nm.createNotificationChannel(chExport);

                NotificationChannel chBatch = new NotificationChannel(BATCH_CHANNEL_ID, "Toolkit Batch Actions", NotificationManager.IMPORTANCE_LOW);
                chBatch.setDescription("Shows progress for bulk Toolkit actions");
                chBatch.enableVibration(false);
                chBatch.setSound(null, null);
                nm.createNotificationChannel(chBatch);
            } catch (Throwable ignored) {}
        }
    }

    private PendingIntent createOpenAppIntent() {
        try {
            Intent openIntent = getPackageManager().getLaunchIntentForPackage(getPackageName());
            if (openIntent != null) {
                openIntent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                openIntent.putExtra("morphe_action", "open_queue");
                int flags = Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                        ? PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                        : PendingIntent.FLAG_UPDATE_CURRENT;
                return PendingIntent.getActivity(this, 0, openIntent, flags);
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private PendingIntent createServiceActionIntent(String action, int reqCode, boolean foreground) {
        Intent i = new Intent(this, ExportForegroundService.class);
        i.setAction(action);
        int flags = Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                ? PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                : PendingIntent.FLAG_UPDATE_CURRENT;
        if (foreground && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return PendingIntent.getForegroundService(this, reqCode, i, flags);
        }
        return PendingIntent.getService(this, reqCode, i, flags);
    }

    private Notification buildExportNotification(ExportSessionLedger.SessionSnapshot snap, boolean ongoing) {
        String[] lines = MediaExportEngine.formatNotificationText(snap);
        Notification.Builder nb = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? new Notification.Builder(this, EXPORT_CHANNEL_ID)
                : new Notification.Builder(this);

        int max = 1000;
        int prog = (int) Math.min(max, (snap.downloadedBytes * max) / Math.max(1L, snap.totalEstimatedBytes));

        nb.setContentTitle(lines[0])
                .setContentText(lines[1])
                .setStyle(new Notification.BigTextStyle().bigText(lines[2]))
                .setSmallIcon(android.R.drawable.stat_sys_download)
                .setOngoing(ongoing)
                .setOnlyAlertOnce(true)
                .setProgress(max, prog, false);

        PendingIntent openPi = createOpenAppIntent();
        if (openPi != null) nb.setContentIntent(openPi);

        if (snap.state == ExportSessionLedger.SessionState.RUNNING) {
            nb.addAction(new Notification.Action.Builder(
                    android.R.drawable.ic_media_pause, "Pause",
                    createServiceActionIntent(ACTION_PAUSE_EXPORT, 10, false)).build());
        } else if (snap.state == ExportSessionLedger.SessionState.PAUSED) {
            nb.addAction(new Notification.Action.Builder(
                    android.R.drawable.ic_media_play, "Resume",
                    createServiceActionIntent(ACTION_RESUME_EXPORT, 11, true)).build());
        }
        nb.addAction(new Notification.Action.Builder(
                android.R.drawable.ic_menu_close_clear_cancel, "Cancel",
                createServiceActionIntent(ACTION_CANCEL_EXPORT, 12, false)).build());
        return nb.build();
    }

    private void postPausedNotification(ExportSessionLedger.SessionSnapshot snap) {
        if (nm == null) return;
        try {
            Notification.Builder nb = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                    ? new Notification.Builder(this, EXPORT_CHANNEL_ID)
                    : new Notification.Builder(this);
            String[] lines = MediaExportEngine.formatNotificationText(snap);
            nb.setContentTitle(lines[0])
                    .setContentText(lines[1])
                    .setStyle(new Notification.BigTextStyle().bigText(lines[2]))
                    .setSmallIcon(android.R.drawable.stat_sys_download_done)
                    .setOngoing(false)
                    .setOnlyAlertOnce(true);
            PendingIntent openPi = createOpenAppIntent();
            if (openPi != null) nb.setContentIntent(openPi);
            nb.addAction(new Notification.Action.Builder(
                    android.R.drawable.ic_media_play, "Resume",
                    createServiceActionIntent(ACTION_RESUME_EXPORT, 11, true)).build());
            nb.addAction(new Notification.Action.Builder(
                    android.R.drawable.ic_menu_close_clear_cancel, "Cancel",
                    createServiceActionIntent(ACTION_CANCEL_EXPORT, 12, false)).build());
            nm.notify(EXPORT_NOTIF_ID, nb.build());
        } catch (Throwable ignored) {}
    }

    private void postFinalExportNotification(ExportSessionLedger.SessionSnapshot snap) {
        if (nm == null) return;
        if (snap.state == ExportSessionLedger.SessionState.CANCELLED) {
            try { nm.cancel(EXPORT_NOTIF_ID); } catch (Throwable ignored) {}
            return;
        }
        if (snap.state == ExportSessionLedger.SessionState.PAUSED) {
            postPausedNotification(snap);
            return;
        }
        try {
            Notification.Builder nb = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                    ? new Notification.Builder(this, EXPORT_CHANNEL_ID)
                    : new Notification.Builder(this);
            String title = snap.deleteFromCloudAfter
                    ? (snap.failedCount == 0 ? "Safe Offload Complete" : "Safe Offload Completed with Errors")
                    : (snap.failedCount == 0 ? "Export Complete" : "Export Completed with Errors");
            String desc = snap.doneCount + " exported"
                    + (snap.deleteFromCloudAfter ? ", " + snap.trashedCount + " freed in cloud" : "")
                    + (snap.failedCount > 0 ? ", " + snap.failedCount + " failed" : "");
            nb.setContentTitle(title)
                    .setContentText(desc)
                    .setSmallIcon(android.R.drawable.stat_sys_download_done)
                    .setOngoing(false)
                    .setProgress(0, 0, false);
            PendingIntent openPi = createOpenAppIntent();
            if (openPi != null) nb.setContentIntent(openPi);
            nm.notify(EXPORT_NOTIF_ID, nb.build());
        } catch (Throwable ignored) {}
    }

    private Notification buildBatchNotification(String title, String content, boolean ongoing) {
        Notification.Builder nb = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? new Notification.Builder(this, BATCH_CHANNEL_ID)
                : new Notification.Builder(this);
        nb.setContentTitle(title)
                .setContentText(content)
                .setSmallIcon(android.R.drawable.stat_notify_sync)
                .setOngoing(ongoing)
                .setOnlyAlertOnce(true);
        PendingIntent openPi = createOpenAppIntent();
        if (openPi != null) nb.setContentIntent(openPi);
        return nb.build();
    }
}
