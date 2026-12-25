package org.ungoogled.ui;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Person;
import android.app.RemoteInput;
import android.app.Service;
import android.app.UiModeManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;

/**
 * Battery-conscious foreground location service for Watcher Mode.
 * Keeps intelligent road-matched speed-trap monitoring alive when Google Maps is backgrounded or
 * the screen is off. On approach, wakes the display and brings Maps to the front on phone, or
 * posts silent Android Auto MessagingStyle/CarExtender alert cards when connected to a head unit.
 *
 * Uses named static classes exclusively (zero lambdas / anonymous classes) for D8 safety.
 */
public final class MobileWatcherService extends Service {
    static final String ACTION_START = "org.ungoogled.ui.watcher.START";
    static final String ACTION_STOP = "org.ungoogled.ui.watcher.STOP";
    static final String ACTION_DISMISS_AA_ALERT = "org.ungoogled.ui.watcher.DISMISS_AA_ALERT";
    static final String EXTRA_TRAP_ID = "org.ungoogled.ui.watcher.TRAP_ID";
    private static final String EXTRA_AA_REPLY = "org.ungoogled.ui.watcher.AA_REPLY";

    private static final String MAPS_ACTIVITY = "com.google.android.maps.MapsActivity";
    private static final String CHANNEL_STATUS = "ua_watcher_fg";
    private static final String CHANNEL_AA_ALERTS = "ua_aa_alerts";
    private static final int NOTIF_STATUS_ID = 41007;
    private static final int NOTIF_AA_ALERT_ID = 41008;
    private static final long AA_ALERT_TIMEOUT_MS = 20_000L;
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
            return I18n.tr("Standing by (stationary)", "Bereitschaft (station\u00E4r)");
        }
        int cachedCount = MobileSpeedCameras.cachedCount();
        if (cachedCount > 0) {
            return I18n.isGerman()
                    ? ("Stra\u00DFenbezogener Schutz aktiv \u00B7 " + cachedCount + " Blitzer geladen")
                    : ("Road-matched guard active \u00B7 " + cachedCount + " traps loaded");
        }
        return I18n.tr("Road-matched guard active", "Stra\u00DFenbezogener Schutz aktiv");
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

    static boolean isCarMode(Context c) {
        if (c == null) return false;
        try {
            UiModeManager um = (UiModeManager) c.getSystemService(Context.UI_MODE_SERVICE);
            return um != null && um.getCurrentModeType() == Configuration.UI_MODE_TYPE_CAR;
        } catch (Throwable t) {
            return false;
        }
    }

    static boolean hasPostNotificationPermission(Context c) {
        if (c == null) return false;
        if (Build.VERSION.SDK_INT < 33) return true;
        try {
            return c.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * Posts a silent, Android Auto compatible MessagingStyle + CarExtender alert card.
     * Audio stays owned by Chime (USAGE_ASSISTANCE_NAVIGATION_GUIDANCE) so there is no double-ding.
     */
    static boolean postAaAlert(Context c, MobileSpeedCameras.MobileCamera cam, double distM, String reason) {
        if (c == null || cam == null) return false;
        Context app = c.getApplicationContext();
        if (app == null) app = c;
        if (!hasPostNotificationPermission(app)) {
            return false;
        }
        try {
            ensureChannels(app);
            NotificationManager nm = (NotificationManager) app.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return false;

            long nowWall = System.currentTimeMillis();
            int roundedDist = (int) Math.max(0L, Math.round(distM / 10.0) * 10L);
            String speedNum = (!cam.vmax.isEmpty() && !"?".equals(cam.vmax))
                    ? cam.vmax.replace(" km/h", "").trim()
                    : "";
            String trapName = trapTypeTitle(cam.kind);
            String senderTitle = !speedNum.isEmpty()
                    ? (trapName + " \u00B7 " + speedNum + " km/h")
                    : trapName;

            StringBuilder body = new StringBuilder();
            if (roundedDist > 0) {
                body.append(roundedDist).append(I18n.tr(" m ahead", " m voraus"));
            } else {
                body.append(I18n.tr("Ahead now", "Jetzt voraus"));
            }
            if (!cam.street.isEmpty()) {
                body.append(" \u00B7 ").append(cam.street);
            } else if (reason != null && !reason.isEmpty()) {
                body.append(" \u00B7 ").append(reason);
            }
            String bodyText = body.toString();

            int accentColor = MobileSpeedCameras.badgeRingColor(cam.kind);
            Icon badgeIcon = Icon.createWithBitmap(renderAaBadgeBitmap(speedNum, cam.kind, accentColor));

            Intent openIntent = new Intent();
            openIntent.setClassName(app.getPackageName(), MAPS_ACTIVITY);
            openIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                    | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            openIntent.putExtra(EXTRA_TRAP_ID, cam.id);
            PendingIntent openPi = PendingIntent.getActivity(
                    app, 41010, openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

            Intent dismissIntent = new Intent(app, MobileWatcherService.class)
                    .setAction(ACTION_DISMISS_AA_ALERT);
            PendingIntent markReadPi = PendingIntent.getService(
                    app, 41011, dismissIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

            int replyFlags = PendingIntent.FLAG_UPDATE_CURRENT
                    | (Build.VERSION.SDK_INT >= 31 ? PendingIntent.FLAG_MUTABLE : 0);
            Intent replyIntent = new Intent(app, MobileWatcherService.class)
                    .setAction(ACTION_DISMISS_AA_ALERT);
            PendingIntent replyPi = PendingIntent.getService(
                    app, 41012, replyIntent, replyFlags);

            RemoteInput remoteInput = new RemoteInput.Builder(EXTRA_AA_REPLY)
                    .setLabel("OK")
                    .build();

            Bundle noUiExtras = new Bundle();
            noUiExtras.putBoolean("android.support.action.showsUserInterface", false);

            Notification.Action markReadAction = new Notification.Action.Builder(
                    null, I18n.tr("Dismiss", "Verwerfen"), markReadPi)
                    .setSemanticAction(Notification.Action.SEMANTIC_ACTION_MARK_AS_READ)
                    .addExtras(noUiExtras)
                    .build();

            Notification.Action replyAction = new Notification.Action.Builder(
                    null, "OK", replyPi)
                    .addRemoteInput(remoteInput)
                    .setSemanticAction(Notification.Action.SEMANTIC_ACTION_REPLY)
                    .addExtras(noUiExtras)
                    .build();

            Person me = new Person.Builder()
                    .setName(I18n.tr("Driver", "Fahrer"))
                    .setKey("ua_driver")
                    .build();
            Person trapSender = new Person.Builder()
                    .setName(senderTitle)
                    .setIcon(badgeIcon)
                    .setKey("ua_trap_" + cam.kind)
                    .build();

            Notification.MessagingStyle style = new Notification.MessagingStyle(me)
                    .setGroupConversation(false)
                    .addMessage(bodyText, nowWall, trapSender);

            Bundle conv = new Bundle();
            conv.putStringArray("messages", new String[]{bodyText});
            conv.putString("author", senderTitle);
            conv.putStringArray("participants", new String[]{senderTitle});
            conv.putParcelable("on_read", markReadPi);
            conv.putParcelable("on_reply", replyPi);
            conv.putParcelable("remote_input", remoteInput);
            conv.putLong("timestamp", nowWall);

            Bundle carExt = new Bundle();
            carExt.putInt("app_color", accentColor);
            carExt.putBundle("car_conversation", conv);

            Bundle extras = new Bundle();
            extras.putBundle("android.car.EXTENSIONS", carExt);

            Notification.Builder nb = Build.VERSION.SDK_INT >= 26
                    ? new Notification.Builder(app, CHANNEL_AA_ALERTS)
                    : new Notification.Builder(app);
            nb.setSmallIcon(resolveAppIcon(app))
                    .setLargeIcon(badgeIcon)
                    .setColor(accentColor)
                    .setContentTitle(senderTitle)
                    .setContentText(bodyText)
                    .setStyle(style)
                    .setCategory(Notification.CATEGORY_MESSAGE)
                    .setVisibility(Notification.VISIBILITY_PUBLIC)
                    .setWhen(nowWall)
                    .setShowWhen(true)
                    .setAutoCancel(true)
                    .setOngoing(false)
                    .setOnlyAlertOnce(false)
                    .setTimeoutAfter(AA_ALERT_TIMEOUT_MS)
                    .setContentIntent(openPi)
                    .addAction(markReadAction)
                    .addAction(replyAction)
                    .addExtras(extras);
            if (Build.VERSION.SDK_INT < 26) {
                nb.setPriority(Notification.PRIORITY_HIGH);
            }

            nm.cancel(NOTIF_AA_ALERT_ID);
            nm.notify(NOTIF_AA_ALERT_ID, nb.build());
            return true;
        } catch (Throwable t) {
            android.util.Log.w("UA", "aa alert notify error", t);
            return false;
        }
    }

    static void cancelAaAlert(Context c) {
        if (c == null) return;
        try {
            NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) {
                nm.cancel(NOTIF_AA_ALERT_ID);
            }
        } catch (Throwable ignored) {}
    }

    private static String trapTypeTitle(int kind) {
        switch (kind) {
            case MobileSpeedCameras.KIND_TRAILER:
                return I18n.tr("Enforcement trailer", "Blitzer-Anh\u00E4nger");
            case MobileSpeedCameras.KIND_MOBILE_REDLIGHT:
                return I18n.tr("Red-light camera", "Ampelblitzer");
            case MobileSpeedCameras.KIND_MOBILE_DISTANCE:
                return I18n.tr("Distance check", "Abstandsmessung");
            case MobileSpeedCameras.KIND_POLICE:
                return I18n.tr("Police checkpoint", "Polizeikontrolle");
            case MobileSpeedCameras.KIND_FIXED_SPEED:
                return I18n.tr("Fixed speed camera", "Fester Blitzer");
            default:
                return I18n.tr("Mobile speed trap", "Mobiler Blitzer");
        }
    }

    private static Bitmap renderAaBadgeBitmap(String speedNum, int kind, int ringColor) {
        int size = 192;
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(bmp);
        float cx = size * 0.5f;
        float cy = size * 0.5f;
        float r = size * 0.46f;

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.FILL);
        p.setColor(Color.WHITE);
        cv.drawCircle(cx, cy, r, p);

        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(22f);
        p.setColor(ringColor);
        cv.drawCircle(cx, cy, r - 11f, p);

        p.setStyle(Paint.Style.FILL);
        p.setColor(Color.rgb(20, 20, 20));
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

        String text;
        if (!speedNum.isEmpty()) {
            text = speedNum;
            p.setTextSize(text.length() >= 3 ? 68f : 82f);
        } else {
            switch (kind) {
                case MobileSpeedCameras.KIND_TRAILER: text = "TR"; break;
                case MobileSpeedCameras.KIND_MOBILE_REDLIGHT: text = "RL"; break;
                case MobileSpeedCameras.KIND_MOBILE_DISTANCE: text = "DS"; break;
                case MobileSpeedCameras.KIND_POLICE: text = "POL"; break;
                default: text = "!"; break;
            }
            p.setTextSize(text.length() >= 3 ? 52f : (text.length() == 2 ? 64f : 88f));
        }
        Paint.FontMetrics fm = p.getFontMetrics();
        float baseline = cy - (fm.ascent + fm.descent) * 0.5f;
        cv.drawText(text, cx, baseline, p);
        return bmp;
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

    private static void ensureChannels(Context c) {
        if (Build.VERSION.SDK_INT < 26) return;
        try {
            NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            NotificationChannel status = new NotificationChannel(
                    CHANNEL_STATUS,
                    I18n.tr("Background watcher service", "Hintergrund-W\u00E4chterdienst"),
                    NotificationManager.IMPORTANCE_MIN);
            status.setDescription(I18n.tr(
                    "Silent foreground location anchor for road-matched Watcher mode",
                    "Stiller Vordergrund-Standortdienst f\u00FCr den stra\u00DFenbezogenen W\u00E4chter-Modus"));
            status.setShowBadge(false);
            status.setSound(null, null);
            status.enableVibration(false);
            status.enableLights(false);
            nm.createNotificationChannel(status);

            NotificationChannel aaAlerts = new NotificationChannel(
                    CHANNEL_AA_ALERTS,
                    I18n.tr("Android Auto speed trap alerts", "Android-Auto-Blitzerwarnungen"),
                    NotificationManager.IMPORTANCE_HIGH);
            aaAlerts.setDescription(I18n.tr(
                    "Visual speed trap alert cards shown on Android Auto (audio comes from Alert sound)",
                    "Visuelle Blitzerwarnkarten f\u00FCr Android Auto (Ton kommt \u00FCber Warnton)"));
            aaAlerts.setShowBadge(true);
            aaAlerts.setSound(null, null);
            aaAlerts.enableVibration(false);
            aaAlerts.enableLights(true);
            nm.createNotificationChannel(aaAlerts);
        } catch (Throwable ignored) {}
    }

    private static Notification buildStatusNotification(Context c, String sub) {
        ensureChannels(c);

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
                .setContentTitle(I18n.tr("Speed trap watcher", "Blitzer-W\u00E4chter"))
                .setContentText(sub)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setVisibility(Notification.VISIBILITY_SECRET)
                .setContentIntent(openPi)
                .addAction(new Notification.Action.Builder(null, I18n.tr("Stop", "Stopp"), stopPi).build());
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
        ensureChannels(this);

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
        if (intent != null && ACTION_DISMISS_AA_ALERT.equals(intent.getAction())) {
            cancelAaAlert(this);
            if (!running) {
                stopSelf();
            }
            return running ? START_STICKY : START_NOT_STICKY;
        }
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            running = false;
            cancelAaAlert(this);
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
        cancelAaAlert(this);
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
