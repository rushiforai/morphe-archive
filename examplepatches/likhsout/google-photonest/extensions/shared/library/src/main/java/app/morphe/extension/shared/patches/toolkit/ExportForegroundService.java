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

/** Foreground Service ({@code dataSync}) hosting long-running Morphe Toolkit exports, Safe Offloads, and batch DB jobs. */
public class ExportForegroundService extends Service {
    public static final String ACTION_START_EXPORT = "app.morphe.toolkit.ACTION_START_EXPORT";
    public static final String ACTION_PAUSE_EXPORT = "app.morphe.toolkit.ACTION_PAUSE_EXPORT";
    public static final String ACTION_RESUME_EXPORT = "app.morphe.toolkit.ACTION_RESUME_EXPORT";
    public static final String ACTION_CANCEL_EXPORT = "app.morphe.toolkit.ACTION_CANCEL_EXPORT";
    public static final String ACTION_START_BATCH = "app.morphe.toolkit.ACTION_START_BATCH";

    public static final int EXPORT_NOTIF_ID = 0x4D5058;
    public static final int BATCH_NOTIF_ID = 0x4D5041;
    private static final String EXPORT_CHANNEL_ID = "morphe_export";
    private static final String BATCH_CHANNEL_ID = "morphe_actions";

    public interface BatchCompletionCallback { void onBatchComplete(StorageScanner.ActionResult result); }

    public static final class BatchRequest {
        public final StorageScanner.AccountInfo account;
        public final String actionId, actionTitle, param;
        public final List<StorageScanner.MediaItem> items;
        public final BatchCompletionCallback callback;

        public BatchRequest(StorageScanner.AccountInfo account, String actionId, String actionTitle,
                            List<StorageScanner.MediaItem> items, String param, BatchCompletionCallback callback) {
            this.account = account; this.actionId = actionId; this.actionTitle = actionTitle;
            this.items = items != null ? new ArrayList<>(items) : new ArrayList<>();
            this.param = param; this.callback = callback;
        }
    }

    private static final ConcurrentLinkedQueue<BatchRequest> PENDING_BATCH_QUEUE = new ConcurrentLinkedQueue<>();

    private static ExecutorService newWorker(String name) {
        return Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, name);
            t.setPriority(Thread.NORM_PRIORITY - 1);
            return t;
        });
    }

    private final ExecutorService exportCoordinator = newWorker("MorpheExportServiceCoordinator");
    private final ExecutorService batchCoordinator = newWorker("MorpheBatchServiceCoordinator");
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final AtomicBoolean exportActive = new AtomicBoolean(false);
    private final AtomicBoolean batchActive = new AtomicBoolean(false);
    private NotificationManager nm;

    public static void startExport(Context c) { if (c != null) dispatch(c.getApplicationContext(), ACTION_START_EXPORT); }

    public static void pauseExport(Context c) {
        if (c == null) return;
        Context app = c.getApplicationContext();
        MediaExportEngine.getInstance(app).pauseSession("Paused by user");
        dispatch(app, ACTION_PAUSE_EXPORT);
    }

    public static void resumeExport(Context c) {
        if (c == null) return;
        Context app = c.getApplicationContext();
        MediaExportEngine.getInstance(app).prepareResumeSession();
        dispatch(app, ACTION_RESUME_EXPORT);
    }

    public static void cancelExport(Context c) {
        if (c == null) return;
        Context app = c.getApplicationContext();
        MediaExportEngine.getInstance(app).cancelSession();
        dispatch(app, ACTION_CANCEL_EXPORT);
    }

    public static void startBatchAction(Context c, BatchRequest req) {
        if (c == null || req == null) return;
        PENDING_BATCH_QUEUE.add(req);
        dispatch(c.getApplicationContext(), ACTION_START_BATCH);
    }

    private static void dispatch(Context appCtx, String action) {
        Intent i = new Intent(appCtx, ExportForegroundService.class).setAction(action);
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) appCtx.startForegroundService(i);
            else appCtx.startService(i);
        } catch (Throwable t) { Logger.printException(() -> "Failed starting ExportForegroundService: " + action, t); }
    }

    @Override public void onCreate() {
        super.onCreate();
        nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && nm != null) {
            try {
                NotificationChannel chE = new NotificationChannel(EXPORT_CHANNEL_ID, "Media Export", NotificationManager.IMPORTANCE_LOW);
                chE.setDescription("Shows progress when exporting photos and videos"); chE.enableVibration(false); chE.setSound(null, null);
                NotificationChannel chB = new NotificationChannel(BATCH_CHANNEL_ID, "Toolkit Batch Actions", NotificationManager.IMPORTANCE_LOW);
                chB.setDescription("Shows progress for bulk Toolkit actions"); chB.enableVibration(false); chB.setSound(null, null);
                nm.createNotificationChannel(chE);
                nm.createNotificationChannel(chB);
            } catch (Throwable ignored) {}
        }
    }

    @Override public IBinder onBind(Intent intent) { return null; }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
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
            if (nm != null) try { nm.cancel(EXPORT_NOTIF_ID); } catch (Throwable ignored) {}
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
        MediaExportEngine engine = MediaExportEngine.getInstance(this);
        if (ACTION_RESUME_EXPORT.equals(action)) engine.prepareResumeSession();
        promoteForeground(EXPORT_NOTIF_ID, buildExportNotification(engine.getSnapshot(), true));
        startExportJob();
        return START_NOT_STICKY;
    }

    @Override public void onTimeout(int startId, int fgsType) {
        MediaExportEngine engine = MediaExportEngine.getInstance(this);
        engine.pauseSession("Paused after OS time limit — tap Resume");
        postPausedNotification(engine.getSnapshot());
        stopForegroundCompat(false);
        stopSelf();
    }

    @Override public void onDestroy() { super.onDestroy(); exportCoordinator.shutdownNow(); batchCoordinator.shutdownNow(); }

    private PowerManager.WakeLock acquireWakeLock(String tag) {
        try {
            PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
            if (pm != null) { PowerManager.WakeLock wl = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, tag); wl.acquire(); return wl; }
        } catch (Throwable ignored) {}
        return null;
    }

    private void startExportJob() {
        if (!exportActive.compareAndSet(false, true)) return;
        exportCoordinator.execute(() -> {
            PowerManager.WakeLock wakeLock = acquireWakeLock("Morphe:ToolkitExportWakeLock");
            WifiManager.WifiLock wifiLock = null;
            MediaExportEngine engine = MediaExportEngine.getInstance(this);
            MediaExportEngine.EngineListener listener = new MediaExportEngine.EngineListener() {
                @Override public void onProgressUpdated(ExportSessionLedger.SessionSnapshot snap) {
                    if (nm != null && snap.state == ExportSessionLedger.SessionState.RUNNING) {
                        try { nm.notify(EXPORT_NOTIF_ID, buildExportNotification(snap, true)); } catch (Throwable ignored) {}
                    }
                }
                @Override public void onSessionFinished(ExportSessionLedger.SessionSnapshot snap) {}
            };
            try {
                try {
                    WifiManager wm = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
                    if (wm != null) { wifiLock = wm.createWifiLock(WifiManager.WIFI_MODE_FULL_HIGH_PERF, "Morphe:ToolkitExportWifiLock"); wifiLock.acquire(); }
                } catch (Throwable ignored) {}
                engine.addListener(listener);
                postFinalExportNotification(engine.executeBlocking());
            } finally {
                engine.removeListener(listener);
                if (wakeLock != null && wakeLock.isHeld()) try { wakeLock.release(); } catch (Throwable ignored) {}
                if (wifiLock != null && wifiLock.isHeld()) try { wifiLock.release(); } catch (Throwable ignored) {}
                exportActive.set(false);
                stopForegroundIfIdle(engine.getLedger().state == ExportSessionLedger.SessionState.CANCELLED);
            }
        });
    }

    private void runBatchJob(BatchRequest req) {
        batchActive.set(true);
        batchCoordinator.execute(() -> {
            PowerManager.WakeLock wakeLock = acquireWakeLock("Morphe:ToolkitBatchWakeLock");
            try {
                StorageScanner.sActionProgressCallback = msg -> {
                    if (nm != null) try { nm.notify(BATCH_NOTIF_ID, buildBatchNotification(req.actionTitle, msg, true)); } catch (Throwable ignored) {}
                };
                StorageScanner.ActionResult res = StorageScanner.executeDatabaseAction(
                        getApplicationContext(), req.account, req.actionId, req.items, req.param);
                StorageScanner.sActionProgressCallback = null;
                if (nm != null) {
                    try {
                        nm.notify(BATCH_NOTIF_ID, buildBatchNotification(req.actionTitle, res.message, false));
                        mainHandler.postDelayed(() -> { try { nm.cancel(BATCH_NOTIF_ID); } catch (Throwable ignored) {} }, 5000L);
                    } catch (Throwable ignored) {}
                }
                if (req.callback != null) mainHandler.post(() -> req.callback.onBatchComplete(res));
            } catch (Throwable t) {
                Logger.printException(() -> "Batch action execution failed", t);
                StorageScanner.sActionProgressCallback = null;
                if (req.callback != null) {
                    StorageScanner.ActionResult err = new StorageScanner.ActionResult(false, 0, "Action failed: " + t.getMessage());
                    mainHandler.post(() -> req.callback.onBatchComplete(err));
                }
            } finally {
                if (wakeLock != null && wakeLock.isHeld()) try { wakeLock.release(); } catch (Throwable ignored) {}
                BatchRequest next = PENDING_BATCH_QUEUE.poll();
                if (next != null) runBatchJob(next);
                else { batchActive.set(false); stopForegroundIfIdle(false); }
            }
        });
    }

    private void promoteForeground(int id, Notification n) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) startForeground(id, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
            else startForeground(id, n);
        } catch (Throwable t) { Logger.printException(() -> "startForeground failed", t); }
    }

    private void stopForegroundIfIdle(boolean removeNotification) {
        if (!exportActive.get() && !batchActive.get() && PENDING_BATCH_QUEUE.isEmpty()) {
            stopForegroundCompat(removeNotification);
            stopSelf();
        }
    }

    @SuppressWarnings("deprecation")
    private void stopForegroundCompat(boolean removeNotification) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) stopForeground(removeNotification ? STOP_FOREGROUND_REMOVE : STOP_FOREGROUND_DETACH);
            else stopForeground(removeNotification);
        } catch (Throwable ignored) {}
    }

    private static int pendingFlags() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                ? (PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE) : PendingIntent.FLAG_UPDATE_CURRENT;
    }

    private PendingIntent createOpenAppIntent() {
        try {
            Intent open = getPackageManager().getLaunchIntentForPackage(getPackageName());
            if (open != null) {
                open.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                open.putExtra("morphe_action", "open_queue");
                return PendingIntent.getActivity(this, 0, open, pendingFlags());
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private PendingIntent serviceIntent(String action, int reqCode, boolean fg) {
        Intent i = new Intent(this, ExportForegroundService.class).setAction(action);
        return (fg && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                ? PendingIntent.getForegroundService(this, reqCode, i, pendingFlags())
                : PendingIntent.getService(this, reqCode, i, pendingFlags());
    }

    private Notification.Builder notifBuilder(String channelId, String title, String text, int icon, boolean ongoing) {
        Notification.Builder nb = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? new Notification.Builder(this, channelId) : new Notification.Builder(this);
        nb.setContentTitle(title).setContentText(text).setSmallIcon(icon).setOngoing(ongoing).setOnlyAlertOnce(true);
        PendingIntent openPi = createOpenAppIntent();
        if (openPi != null) nb.setContentIntent(openPi);
        return nb;
    }

    private Notification buildExportNotification(ExportSessionLedger.SessionSnapshot snap, boolean ongoing) {
        String[] lines = MediaExportEngine.formatNotificationText(snap);
        int prog = (int) Math.min(1000L, (snap.downloadedBytes * 1000L) / Math.max(1L, snap.totalEstimatedBytes));
        Notification.Builder nb = notifBuilder(EXPORT_CHANNEL_ID, lines[0], lines[1], android.R.drawable.stat_sys_download, ongoing)
                .setStyle(new Notification.BigTextStyle().bigText(lines[2])).setProgress(1000, prog, false);
        if (snap.state == ExportSessionLedger.SessionState.RUNNING) {
            nb.addAction(new Notification.Action.Builder(android.R.drawable.ic_media_pause, "Pause", serviceIntent(ACTION_PAUSE_EXPORT, 10, false)).build());
        } else if (snap.state == ExportSessionLedger.SessionState.PAUSED) {
            nb.addAction(new Notification.Action.Builder(android.R.drawable.ic_media_play, "Resume", serviceIntent(ACTION_RESUME_EXPORT, 11, true)).build());
        }
        nb.addAction(new Notification.Action.Builder(android.R.drawable.ic_menu_close_clear_cancel, "Cancel", serviceIntent(ACTION_CANCEL_EXPORT, 12, false)).build());
        return nb.build();
    }

    private void postPausedNotification(ExportSessionLedger.SessionSnapshot snap) {
        if (nm == null) return;
        try {
            String[] lines = MediaExportEngine.formatNotificationText(snap);
            Notification.Builder nb = notifBuilder(EXPORT_CHANNEL_ID, lines[0], lines[1], android.R.drawable.stat_sys_download_done, false)
                    .setStyle(new Notification.BigTextStyle().bigText(lines[2]));
            nb.addAction(new Notification.Action.Builder(android.R.drawable.ic_media_play, "Resume", serviceIntent(ACTION_RESUME_EXPORT, 11, true)).build());
            nb.addAction(new Notification.Action.Builder(android.R.drawable.ic_menu_close_clear_cancel, "Cancel", serviceIntent(ACTION_CANCEL_EXPORT, 12, false)).build());
            nm.notify(EXPORT_NOTIF_ID, nb.build());
        } catch (Throwable ignored) {}
    }

    private void postFinalExportNotification(ExportSessionLedger.SessionSnapshot snap) {
        if (nm == null) return;
        if (snap.state == ExportSessionLedger.SessionState.CANCELLED) { try { nm.cancel(EXPORT_NOTIF_ID); } catch (Throwable ignored) {} return; }
        if (snap.state == ExportSessionLedger.SessionState.PAUSED) { postPausedNotification(snap); return; }
        try {
            String title = (snap.deleteFromCloudAfter ? "Safe Offload " : "Export ")
                    + (snap.failedCount == 0 ? "Complete" : "Completed with Errors");
            String desc = snap.doneCount + " exported" + (snap.deleteFromCloudAfter ? ", " + snap.trashedCount + " freed in cloud" : "")
                    + (snap.failedCount > 0 ? ", " + snap.failedCount + " failed" : "");
            nm.notify(EXPORT_NOTIF_ID, notifBuilder(EXPORT_CHANNEL_ID, title, desc,
                    android.R.drawable.stat_sys_download_done, false).setProgress(0, 0, false).build());
        } catch (Throwable ignored) {}
    }

    private Notification buildBatchNotification(String title, String content, boolean ongoing) {
        return notifBuilder(BATCH_CHANNEL_ID, title, content, android.R.drawable.stat_notify_sync, ongoing).build();
    }
}
