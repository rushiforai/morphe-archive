package app.morphe.extension.shared.patches.network;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ServiceInfo;
import android.graphics.drawable.Icon;
import android.net.ConnectivityManager;
import android.net.TrafficStats;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.os.Process;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.patches.toolkit.ThermalGovernor;

/**
 * Foreground DataSync service preventing Doze/App Standby throttling when explicitly enabled.
 */
public final class FullSpeedNetworkService extends Service {

    public static final String CHANNEL_ID = "morphe_full_speed_network";
    public static final int NOTIFICATION_ID = 49102;
    private static final int STOP_ACTION_REQUEST_CODE = 49105;
    private static final long TICK_INTERVAL_MS = 15_000L;
    private static final long WAKELOCK_SLICE_MS = 10 * 60_000L;

    private static volatile FullSpeedNetworkService sActiveInstance;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private PowerManager.WakeLock wakeLock;
    private WifiManager.WifiLock wifiLock;
    private BroadcastReceiver stateReceiver;
    private boolean receiverRegistered, thermalPaused;
    private long baselineTxBytes = -1L, baselineRxBytes = -1L, lastTxBytes = -1L, lastRxBytes = -1L;
    private long lastSampleMs, sessionStartMs, sessionTxBytes, sessionRxBytes, peakTxBps, peakRxBps;

    private final Runnable monitorTick = new Runnable() {
        @Override
        public void run() {
            if (!FullSpeedNetworkManager.shouldBoostNow(FullSpeedNetworkService.this)) {
                long timedUntilMs = FullSpeedNetworkManager.getTimedBoostUntilMs(FullSpeedNetworkService.this);
                if (timedUntilMs > 0L && !FullSpeedSchedule.isTimedBoostActive(System.currentTimeMillis(), timedUntilMs)) {
                    FullSpeedNetworkManager.syncState(getApplicationContext());
                } else if (FullSpeedNetworkManager.isEnabled(FullSpeedNetworkService.this)
                        && FullSpeedNetworkManager.isScheduleEnabled(FullSpeedNetworkService.this)) {
                    FullSpeedNetworkManager.scheduleNextTransitionAlarm(getApplicationContext());
                }
                stopSelf();
                return;
            }
            sampleTrafficAndThermal();
            updateNotification();
            handler.postDelayed(this, TICK_INTERVAL_MS);
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        ensureChannel();
        startAsForeground(buildNotification("Starting full-speed transfer priority...", null));
        sActiveInstance = this;
        int uid = Process.myUid();
        lastTxBytes = baselineTxBytes = Math.max(0L, TrafficStats.getUidTxBytes(uid));
        lastRxBytes = baselineRxBytes = Math.max(0L, TrafficStats.getUidRxBytes(uid));
        lastSampleMs = sessionStartMs = System.currentTimeMillis();
        sessionTxBytes = sessionRxBytes = peakTxBps = peakRxBps = 0L;
        registerGuardsReceiver();
    }

    static void refreshIfRunning() {
        FullSpeedNetworkService inst = sActiveInstance;
        if (inst == null) return;
        inst.handler.post(() -> {
            if (sActiveInstance != inst) return;
            if (!FullSpeedNetworkManager.shouldBoostNow(inst)) { inst.stopSelf(); return; }
            inst.acquireLocks();
            inst.updateNotification();
        });
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && FullSpeedNetworkManager.ACTION_STOP_NOW.equals(intent.getAction())) {
            Logger.printInfo(() -> "FullSpeedNetworkService: Stop Boost action triggered");
            FullSpeedNetworkManager.setEnabled(this, false);
            FullSpeedNetworkManager.clearTimedBoost(this);
            stopSelf();
            return START_NOT_STICKY;
        }
        ensureChannel();
        startAsForeground(buildNotification("Initializing full-speed transfer priority...", null));
        if (!FullSpeedNetworkManager.shouldBoostNow(this)) {
            stopSelf();
            return START_NOT_STICKY;
        }
        if (sessionStartMs <= 0L) sessionStartMs = System.currentTimeMillis();
        thermalPaused = false;
        acquireLocks();
        FullSpeedNetworkManager.updateRuntimeMetrics(true, false, sessionTxBytes, sessionRxBytes,
                FullSpeedNetworkManager.getCurrentTxBps(), FullSpeedNetworkManager.getCurrentRxBps(),
                peakTxBps, peakRxBps, sessionStartMs);
        updateNotification();
        handler.removeCallbacks(monitorTick);
        handler.postDelayed(monitorTick, TICK_INTERVAL_MS);
        return START_NOT_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }

    @Override
    public void onTimeout(int startId, int fgsType) {
        Logger.printInfo(() -> "FullSpeedNetworkService: OS dataSync timeout reached, entering standby");
        if (FullSpeedNetworkManager.isEnabled(this) && FullSpeedNetworkManager.isScheduleEnabled(this)) {
            FullSpeedNetworkManager.scheduleNextTransitionAlarm(getApplicationContext());
        }
        stopSelf();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onDestroy() {
        if (sActiveInstance == this) sActiveInstance = null;
        handler.removeCallbacks(monitorTick);
        unregisterGuardsReceiver();
        releaseLocks();
        FullSpeedNetworkManager.updateRuntimeMetrics(false, false, sessionTxBytes, sessionRxBytes, 0L, 0L, peakTxBps, peakRxBps, 0L);
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) stopForeground(STOP_FOREGROUND_REMOVE);
            else stopForeground(true);
        } catch (Throwable ignored) {}
        super.onDestroy();
    }

    private void startAsForeground(Notification notification) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
            } else {
                startForeground(NOTIFICATION_ID, notification);
            }
        } catch (Throwable t) {
            Logger.printException(() -> "startForeground(dataSync) fallback", t);
            try { startForeground(NOTIFICATION_ID, notification); } catch (Throwable ignored) {}
        }
    }

    @SuppressWarnings("deprecation")
    private void acquireLocks() {
        if (!FullSpeedNetworkManager.isKeepAwakeEnabled(this) || thermalPaused) {
            releaseLocks();
            return;
        }
        try {
            if (wakeLock == null) {
                PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
                if (pm != null) {
                    wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "MorphePhotos:FullSpeedNetwork");
                    wakeLock.setReferenceCounted(false);
                }
            }
            if (wakeLock != null) wakeLock.acquire(WAKELOCK_SLICE_MS);
        } catch (Throwable ignored) {}
        try {
            if (wifiLock == null) {
                WifiManager wm = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
                if (wm != null) {
                    int mode = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                            ? WifiManager.WIFI_MODE_FULL_LOW_LATENCY : WifiManager.WIFI_MODE_FULL_HIGH_PERF;
                    wifiLock = wm.createWifiLock(mode, "MorphePhotos:FullSpeedWifi");
                    wifiLock.setReferenceCounted(false);
                }
            }
            if (wifiLock != null && !wifiLock.isHeld()) wifiLock.acquire();
        } catch (Throwable ignored) {}
    }

    private void releaseLocks() {
        try { if (wakeLock != null && wakeLock.isHeld()) wakeLock.release(); } catch (Throwable ignored) {}
        try { if (wifiLock != null && wifiLock.isHeld()) wifiLock.release(); } catch (Throwable ignored) {}
    }

    private void sampleTrafficAndThermal() {
        long now = System.currentTimeMillis();
        if (sessionStartMs <= 0L) sessionStartMs = now;
        int uid = Process.myUid();
        long tx = Math.max(0L, TrafficStats.getUidTxBytes(uid)), rx = Math.max(0L, TrafficStats.getUidRxBytes(uid));
        long elapsedMs = Math.max(1000L, now - lastSampleMs);
        long txBps = (lastTxBytes >= 0 && tx >= lastTxBytes) ? ((tx - lastTxBytes) * 1000L) / elapsedMs : 0L;
        long rxBps = (lastRxBytes >= 0 && rx >= lastRxBytes) ? ((rx - lastRxBytes) * 1000L) / elapsedMs : 0L;
        sessionTxBytes = baselineTxBytes >= 0 && tx >= baselineTxBytes ? tx - baselineTxBytes : 0L;
        sessionRxBytes = baselineRxBytes >= 0 && rx >= baselineRxBytes ? rx - baselineRxBytes : 0L;
        peakTxBps = Math.max(peakTxBps, txBps);
        peakRxBps = Math.max(peakRxBps, rxBps);
        lastTxBytes = tx;
        lastRxBytes = rx;
        lastSampleMs = now;

        float batTemp = ThermalGovernor.readBatteryTemperature(this);
        int osThermal = ThermalGovernor.readThermalStatus(this);
        if (!thermalPaused && (batTemp >= 46.0f || osThermal >= 4)) {
            thermalPaused = true;
            releaseLocks();
            Logger.printInfo(() -> "FullSpeedNetworkService: thermal pause engaged (bat=" + batTemp + "C, os=" + osThermal + ")");
        } else if (thermalPaused && batTemp < 42.0f && osThermal <= 2) {
            thermalPaused = false;
            acquireLocks();
            Logger.printInfo(() -> "FullSpeedNetworkService: thermal pause cleared");
        } else if (!thermalPaused) {
            acquireLocks();
        }
        FullSpeedNetworkManager.updateRuntimeMetrics(true, thermalPaused, sessionTxBytes, sessionRxBytes,
                txBps, rxBps, peakTxBps, peakRxBps, sessionStartMs);
    }

    private void ensureChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        try {
            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null || nm.getNotificationChannel(CHANNEL_ID) != null) return;
            NotificationChannel ch = new NotificationChannel(CHANNEL_ID, "Full-Speed Background Network", NotificationManager.IMPORTANCE_LOW);
            ch.setDescription("Keeps Google Photos upload and download speeds unrestricted in the background.");
            ch.setShowBadge(false);
            ch.setSound(null, null);
            nm.createNotificationChannel(ch);
        } catch (Throwable ignored) {}
    }

    private void updateNotification() {
        try {
            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            long now = System.currentTimeMillis();
            int remMins = FullSpeedSchedule.remainingMinutes(now, FullSpeedNetworkManager.getTimedBoostUntilMs(this));
            String modeText = remMins > 0 ? "Boost " + FullSpeedSchedule.formatDuration(remMins * 60_000L) + " left"
                    : FullSpeedNetworkManager.isScheduleEnabled(this)
                    ? FullSpeedSchedule.formatWindow(FullSpeedNetworkManager.getStartMinutes(this), FullSpeedNetworkManager.getEndMinutes(this))
                    : "Always active";
            String elapsed = FullSpeedSchedule.formatDuration(sessionStartMs > 0L ? Math.max(0L, now - sessionStartMs) : 0L);
            String detail = thermalPaused ? "Thermal safety pause • " + modeText + " • " + elapsed
                    : modeText + " • " + elapsed + " • ↑ " + FullSpeedSchedule.formatBytes(sessionTxBytes)
                    + " / ↓ " + FullSpeedSchedule.formatBytes(sessionRxBytes);
            String expanded = thermalPaused ? null : detail + "\nPeak: ↑ " + FullSpeedSchedule.formatBytesPerSec(peakTxBps)
                    + " / ↓ " + FullSpeedSchedule.formatBytesPerSec(peakRxBps);
            nm.notify(NOTIFICATION_ID, buildNotification(detail, expanded));
        } catch (Throwable ignored) {}
    }

    @SuppressWarnings("deprecation")
    private Notification buildNotification(String contentText, String expandedText) {
        Notification.Builder b = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? new Notification.Builder(this, CHANNEL_ID) : new Notification.Builder(this));
        int iconRes = 0;
        try { iconRes = getResources().getIdentifier("quantum_gm_ic_cloud_upload_vd_theme_24", "drawable", getPackageName()); }
        catch (Throwable ignored) {}
        b.setSmallIcon(iconRes != 0 ? iconRes : android.R.drawable.stat_sys_upload_done)
                .setContentTitle("GPhotos Ultimate • Full-Speed Network")
                .setContentText(contentText).setOngoing(true).setOnlyAlertOnce(true);
        if (expandedText != null) b.setStyle(new Notification.BigTextStyle().bigText(expandedText));
        try {
            Intent launch = getPackageManager().getLaunchIntentForPackage(getPackageName());
            if (launch != null) {
                int piFlags = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0);
                b.setContentIntent(PendingIntent.getActivity(this, 0, launch, piFlags));
            }
        } catch (Throwable ignored) {}
        try {
            Intent stop = new Intent(this, FullSpeedScheduleReceiver.class).setAction(FullSpeedNetworkManager.ACTION_STOP_NOW);
            PendingIntent stopPi = PendingIntent.getBroadcast(this, STOP_ACTION_REQUEST_CODE, stop,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            b.addAction(new Notification.Action.Builder(
                    Icon.createWithResource("android", android.R.drawable.ic_menu_close_clear_cancel), "Stop Boost", stopPi).build());
        } catch (Throwable ignored) {}
        return b.build();
    }

    @SuppressWarnings("deprecation")
    private void registerGuardsReceiver() {
        if (receiverRegistered) return;
        stateReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (!FullSpeedNetworkManager.shouldBoostNow(FullSpeedNetworkService.this)) stopSelf();
            }
        };
        IntentFilter filter = new IntentFilter();
        filter.addAction(ConnectivityManager.CONNECTIVITY_ACTION);
        filter.addAction(Intent.ACTION_POWER_CONNECTED);
        filter.addAction(Intent.ACTION_POWER_DISCONNECTED);
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) registerReceiver(stateReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
            else registerReceiver(stateReceiver, filter);
            receiverRegistered = true;
        } catch (Throwable ignored) {}
    }

    private void unregisterGuardsReceiver() {
        if (!receiverRegistered || stateReceiver == null) return;
        try { unregisterReceiver(stateReceiver); } catch (Throwable ignored) {}
        receiverRegistered = false;
    }
}
