package org.ungoogled.ui;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;

/**
 * Battery-conscious foreground location service for Watcher Mode.
 * Keeps intelligent road-matched speed-trap monitoring alive when Google Maps is backgrounded or
 * the screen is off. Never posts Android alert notifications — on approach, directly wakes the
 * display and brings Maps to the front showing the approaching trap.
 *
 * Uses named static classes exclusively (zero lambdas / anonymous classes) for D8 safety.
 */
public final class MobileWatcherService extends Service {
    static final String ACTION_START = "org.ungoogled.ui.watcher.START";
    static final String ACTION_STOP = "org.ungoogled.ui.watcher.STOP";
    static final String EXTRA_TRAP_ID = "org.ungoogled.ui.watcher.TRAP_ID";

    private static final String MAPS_ACTIVITY = "com.google.android.maps.MapsActivity";
    private static final String CHANNEL_STATUS = "ua_watcher_fg";
    private static final int NOTIF_STATUS_ID = 41007;
    private static final long WATCHDOG_ACTIVE_MS = 60_000L;
    private static final long WATCHDOG_SLEEP_MS = 180_000L;

    private static volatile boolean running;
    private static volatile long lastNotifUpdateElapsed;
    private static volatile String lastNotifSubtitle = "";
    private static MobileWatcherService activeInstance;

    private Handler handler;
    private WatchdogRunnable watchdog;
    private ScreenReceiver screenReceiver;

    static boolean isRunning() {
        return running;
    }

    static void sync(Context c) {
        if (c == null) return;
        Context app = c.getApplicationContext();
        if (app == null) app = c;
        boolean want = MobileSpeedCameras.ON && MobileSpeedCameras.WATCHER && MobileSpeedCameras.watcher(app);
        if (!want) {
            if (running) {
                try {
                    app.stopService(new Intent(app, MobileWatcherService.class));
                } catch (Throwable ignored) {}
            }
            return;
        }
        if (!Screens.declared(app, MobileWatcherService.class)) {
            return;
        }
        if (!hasLocationPermission(app)) {
            return;
        }
        try {
            Intent i = new Intent(app, MobileWatcherService.class).setAction(ACTION_START);
            if (Build.VERSION.SDK_INT >= 26) {
                app.startForegroundService(i);
            } else {
                app.startService(i);
            }
        } catch (Throwable t) {
            android.util.Log.w("UA", "watcher service start skipped: " + t.getMessage());
        }
    }

    private static String currentStatusSubtitle() {
        if (MobileSpeedCameras.isWatcherSleeping()) {
            return "Standing by (stationary)";
        }
        int cachedCount = MobileSpeedCameras.cachedCount();
        return cachedCount > 0
                ? ("Road-matched guard active \u00B7 " + cachedCount + " traps loaded")
                : "Road-matched guard active";
    }

    static void refreshNotificationIfRunning() {
        MobileWatcherService inst = activeInstance;
        if (inst == null || !running) return;
        String sub = currentStatusSubtitle();
        if (sub.equals(lastNotifSubtitle)) return;
        long now = SystemClock.elapsedRealtime();
        if ((now - lastNotifUpdateElapsed) < 8_000L) return;
        lastNotifUpdateElapsed = now;
        lastNotifSubtitle = sub;
        try {
            NotificationManager nm = (NotificationManager) inst.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) {
                nm.notify(NOTIF_STATUS_ID, buildStatusNotification(inst, sub));
            }
        } catch (Throwable ignored) {}
    }

    /**
     * Wakes the screen when off and brings Google Maps directly to the foreground without posting
     * any Android heads-up or alert notifications.
     */
    static void wakeAndShowMaps(Context c, MobileSpeedCameras.MobileCamera cam) {
        if (c == null || cam == null) return;
        Context app = c.getApplicationContext();
        if (app == null) app = c;

        try {
            PowerManager pm = (PowerManager) app.getSystemService(Context.POWER_SERVICE);
            if (pm != null) {
                @SuppressWarnings("deprecation")
                PowerManager.WakeLock wl = pm.newWakeLock(
                        PowerManager.SCREEN_BRIGHT_WAKE_LOCK
                                | PowerManager.ACQUIRE_CAUSES_WAKEUP
                                | PowerManager.ON_AFTER_RELEASE,
                        "ungoogled:WatcherWake");
                wl.setReferenceCounted(false);
                wl.acquire(12_000L);
            }
        } catch (Throwable t) {
            android.util.Log.w("UA", "watcher WakeLock error", t);
        }

        try {
            Intent showIntent = new Intent();
            showIntent.setClassName(app.getPackageName(), MAPS_ACTIVITY);
            showIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                    | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            showIntent.putExtra(EXTRA_TRAP_ID, cam.id);
            app.startActivity(showIntent);
        } catch (Throwable t) {
            android.util.Log.w("UA", "watcher launch Maps error", t);
        }
    }

    private static boolean hasLocationPermission(Context c) {
        try {
            return c.checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    || c.checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable t) {
            return false;
        }
    }

    private static int resolveAppIcon(Context c) {
        int icon = c.getApplicationInfo().icon;
        return icon != 0 ? icon : android.R.drawable.ic_menu_compass;
    }

    private static void ensureSilentChannel(Context c) {
        if (Build.VERSION.SDK_INT < 26) return;
        try {
            NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            NotificationChannel status = new NotificationChannel(
                    CHANNEL_STATUS, "Background watcher service", NotificationManager.IMPORTANCE_MIN);
            status.setDescription("Silent foreground location anchor for road-matched Watcher mode");
            status.setShowBadge(false);
            status.setSound(null, null);
            status.enableVibration(false);
            status.enableLights(false);
            nm.createNotificationChannel(status);
        } catch (Throwable ignored) {}
    }

    private static Notification buildStatusNotification(Context c, String sub) {
        ensureSilentChannel(c);

        Intent openIntent = new Intent();
        openIntent.setClassName(c.getPackageName(), MAPS_ACTIVITY);
        openIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent openPi = PendingIntent.getActivity(
                c, 41001, openIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Intent stopIntent = new Intent(c, MobileWatcherService.class).setAction(ACTION_STOP);
        PendingIntent stopPi = PendingIntent.getService(
                c, 41002, stopIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification.Builder nb = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(c, CHANNEL_STATUS)
                : new Notification.Builder(c);
        nb.setSmallIcon(resolveAppIcon(c))
                .setContentTitle("Speed trap watcher")
                .setContentText(sub)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setVisibility(Notification.VISIBILITY_SECRET)
                .setContentIntent(openPi)
                .addAction(new Notification.Action.Builder(null, "Stop", stopPi).build());
        if (Build.VERSION.SDK_INT < 26) {
            nb.setPriority(Notification.PRIORITY_MIN);
        }
        return nb.build();
    }

    @Override
    public void onCreate() {
        super.onCreate();
        activeInstance = this;
        handler = new Handler(Looper.getMainLooper());
        watchdog = new WatchdogRunnable(this);
        ensureSilentChannel(this);

        screenReceiver = new ScreenReceiver();
        IntentFilter f = new IntentFilter();
        f.addAction(Intent.ACTION_SCREEN_ON);
        f.addAction(Intent.ACTION_SCREEN_OFF);
        try {
            if (Build.VERSION.SDK_INT >= 33) {
                registerReceiver(screenReceiver, f, Context.RECEIVER_NOT_EXPORTED);
            } else {
                registerReceiver(screenReceiver, f);
            }
        } catch (Throwable ignored) {}
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            running = false;
            MobileSpeedCameras.setWatcher(this, false);
            stopForegroundCompat();
            stopSelf();
            return START_NOT_STICKY;
        }

        if (!MobileSpeedCameras.ON || !MobileSpeedCameras.WATCHER) {
            running = false;
            stopForegroundCompat();
            stopSelf();
            return START_NOT_STICKY;
        }

        String sub = currentStatusSubtitle();
        try {
            Notification notif = buildStatusNotification(this, sub);
            if (Build.VERSION.SDK_INT >= 29) {
                startForeground(NOTIF_STATUS_ID, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION);
            } else {
                startForeground(NOTIF_STATUS_ID, notif);
            }
        } catch (Throwable t) {
            android.util.Log.w("UA", "watcher startForeground failed", t);
            running = false;
            stopSelf();
            return START_NOT_STICKY;
        }

        running = true;
        lastNotifUpdateElapsed = SystemClock.elapsedRealtime();
        lastNotifSubtitle = sub;
        MobileSpeedCameras.onWatcherServiceTick(this);

        if (handler != null && watchdog != null) {
            handler.removeCallbacks(watchdog);
            long nextDelay = MobileSpeedCameras.isWatcherSleeping() ? WATCHDOG_SLEEP_MS : WATCHDOG_ACTIVE_MS;
            handler.postDelayed(watchdog, nextDelay);
        }
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        running = false;
        if (activeInstance == this) {
            activeInstance = null;
        }
        if (handler != null && watchdog != null) {
            handler.removeCallbacks(watchdog);
        }
        if (screenReceiver != null) {
            try { unregisterReceiver(screenReceiver); } catch (Throwable ignored) {}
            screenReceiver = null;
        }
        MobileSpeedCameras.listenFromExternal();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void stopForegroundCompat() {
        try {
            if (Build.VERSION.SDK_INT >= 24) {
                stopForeground(Service.STOP_FOREGROUND_REMOVE);
            } else {
                stopForeground(true);
            }
        } catch (Throwable ignored) {}
    }

    private static final class WatchdogRunnable implements Runnable {
        private final MobileWatcherService service;

        WatchdogRunnable(MobileWatcherService service) {
            this.service = service;
        }

        @Override
        public void run() {
            if (!running || activeInstance != service) return;
            if (!MobileSpeedCameras.ON || !MobileSpeedCameras.WATCHER) {
                running = false;
                service.stopForegroundCompat();
                service.stopSelf();
                return;
            }
            MobileSpeedCameras.onWatcherServiceTick(service);
            refreshNotificationIfRunning();
            if (service.handler != null) {
                long nextDelay = MobileSpeedCameras.isWatcherSleeping() ? WATCHDOG_SLEEP_MS : WATCHDOG_ACTIVE_MS;
                service.handler.postDelayed(this, nextDelay);
            }
        }
    }

    private static final class ScreenReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            MobileSpeedCameras.onScreenPowerChanged();
        }
    }
}
