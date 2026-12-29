package dev.materialtidal.extension.tidal.jam;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.net.Uri;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;
import android.util.Log;

import java.util.Locale;

/**
 * Foreground service ({@code foregroundServiceType="mediaPlayback"}) keeping MaterialTidal Jam
 * alive while TIDAL is minimized or the device screen is off / sleeping.
 *
 * <p>Holds {@link PowerManager#PARTIAL_WAKE_LOCK}, {@link WifiManager.WifiLock}, and
 * {@link WifiManager.MulticastLock} for the active session and exposes a silent ongoing
 * notification with tap-to-open and one-tap End/Leave actions.
 */
public final class JamForegroundService extends Service {

    private static final String TAG = "MaterialTidalJam";
    private static final String CHANNEL_ID = "materialtidal_jam_live";
    private static final int NOTIFICATION_ID = 41985;

    public static final String ACTION_START_OR_UPDATE = "dev.materialtidal.jam.ACTION_START_OR_UPDATE";
    public static final String ACTION_STOP = "dev.materialtidal.jam.ACTION_STOP";

    private static final String EXTRA_IS_HOST = "is_host";
    private static final String EXTRA_HOST_NAME = "host_name";
    private static final String EXTRA_SESSION_CODE = "session_code";
    private static final String EXTRA_PARTICIPANT_COUNT = "participant_count";

    private static volatile boolean running;
    private static volatile String lastNotifSignature = "";

    private PowerManager.WakeLock wakeLock;
    private WifiManager.WifiLock wifiLock;
    private WifiManager.MulticastLock multicastLock;

    public static void startOrUpdate(
            Context context,
            boolean isHost,
            String hostName,
            String sessionCode,
            int participantCount
    ) {
        if (context == null) {
            return;
        }
        String safeHost = hostName != null ? hostName.trim() : "";
        String safeCode = sessionCode != null ? sessionCode.trim() : "";
        int safeCount = Math.max(1, participantCount);
        String sig = (isHost ? "H|" : "G|") + safeHost + "|" + safeCode + "|" + safeCount;
        if (running && sig.equals(lastNotifSignature)) {
            return;
        }
        lastNotifSignature = sig;

        Context appCtx = context.getApplicationContext();
        Intent intent = new Intent(appCtx, JamForegroundService.class);
        intent.setAction(ACTION_START_OR_UPDATE);
        intent.putExtra(EXTRA_IS_HOST, isHost);
        intent.putExtra(EXTRA_HOST_NAME, safeHost);
        intent.putExtra(EXTRA_SESSION_CODE, safeCode);
        intent.putExtra(EXTRA_PARTICIPANT_COUNT, safeCount);

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                appCtx.startForegroundService(intent);
            } else {
                appCtx.startService(intent);
            }
        } catch (Throwable t) {
            Log.w(TAG, "Failed starting JamForegroundService", t);
        }
    }

    public static void stop(Context context) {
        running = false;
        lastNotifSignature = "";
        if (context == null) {
            return;
        }
        try {
            Context appCtx = context.getApplicationContext();
            appCtx.stopService(new Intent(appCtx, JamForegroundService.class));
        } catch (Throwable t) {
            Log.w(TAG, "Failed stopping JamForegroundService", t);
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        ensureChannel();
        acquireLocks();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            running = false;
            lastNotifSignature = "";
            try {
                JamSessionManager.stopSession();
            } catch (Throwable ignored) {
            }
            stopForegroundCompat();
            stopSelf();
            return START_NOT_STICKY;
        }

        if (intent == null && !JamSessionManager.isSessionActive()) {
            running = false;
            lastNotifSignature = "";
            stopForegroundCompat();
            stopSelf();
            return START_NOT_STICKY;
        }

        boolean isHost = intent != null ? intent.getBooleanExtra(EXTRA_IS_HOST, JamSessionManager.isHosting()) : JamSessionManager.isHosting();
        String hostName = intent != null ? intent.getStringExtra(EXTRA_HOST_NAME) : "";
        String sessionCode = intent != null ? intent.getStringExtra(EXTRA_SESSION_CODE) : "";
        int count = intent != null ? intent.getIntExtra(EXTRA_PARTICIPANT_COUNT, Math.max(1, JamSessionManager.getParticipantCount())) : Math.max(1, JamSessionManager.getParticipantCount());

        Notification notification = buildNotification(isHost, hostName, sessionCode, count);
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
            } else {
                startForeground(NOTIFICATION_ID, notification);
            }
            running = true;
        } catch (Throwable t) {
            Log.w(TAG, "startForeground failed in JamForegroundService", t);
            running = false;
            stopSelf();
        }
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        running = false;
        lastNotifSignature = "";
        releaseLocks();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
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

    private void ensureChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        try {
            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) {
                return;
            }
            boolean de = "de".equals(Locale.getDefault().getLanguage());
            NotificationChannel ch = new NotificationChannel(
                    CHANNEL_ID,
                    de ? "Jam-Sitzung" : "Jam Session",
                    NotificationManager.IMPORTANCE_LOW
            );
            ch.setDescription(de
                    ? "Hält aktive Jam-Sitzungen im Hintergrund und im Standby am Laufen."
                    : "Keeps active Jam sessions running in the background and while sleeping.");
            ch.setShowBadge(false);
            ch.enableLights(false);
            ch.enableVibration(false);
            ch.setSound(null, null);
            nm.createNotificationChannel(ch);
        } catch (Throwable ignored) {
        }
    }

    private Notification buildNotification(boolean isHost, String hostName, String sessionCode, int count) {
        boolean de = "de".equals(Locale.getDefault().getLanguage());
        String cleanHost = (hostName != null && !hostName.trim().isEmpty()) ? hostName.trim() : "TIDAL Jam";
        String cleanCode = (sessionCode != null && !sessionCode.trim().isEmpty()) ? sessionCode.trim() : "";

        String title = isHost
                ? ("Jam · Live (" + Math.max(1, count) + ")")
                : ("Jam · " + cleanHost);
        String text;
        if (!cleanCode.isEmpty()) {
            text = "Code " + cleanCode + (isHost
                    ? (de ? " · Aktiv im Hintergrund" : " · Active in background")
                    : (de ? " · Verbunden" : " · Connected"));
        } else {
            text = isHost
                    ? (de ? "Aktiv im Hintergrund" : "Active in background")
                    : (de ? "Mit Jam verbunden" : "Connected to Jam");
        }

        Intent openIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("materialtidal://jam?open=1"));
        openIntent.setPackage(getPackageName());
        openIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        int piFlags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        PendingIntent contentPi = PendingIntent.getActivity(this, 1001, openIntent, piFlags);

        Intent stopIntent = new Intent(this, JamForegroundService.class);
        stopIntent.setAction(ACTION_STOP);
        PendingIntent stopPi = PendingIntent.getService(this, 1002, stopIntent, piFlags);

        String stopLabel = isHost
                ? (de ? "Beenden" : "End Jam")
                : (de ? "Verlassen" : "Leave");

        Notification.Builder b = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? new Notification.Builder(this, CHANNEL_ID)
                : new Notification.Builder(this);

        b.setSmallIcon(resolveSmallIcon())
                .setContentTitle(title)
                .setContentText(text)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setCategory(Notification.CATEGORY_SERVICE)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setContentIntent(contentPi)
                .addAction(new Notification.Action.Builder(null, stopLabel, stopPi).build());

        return b.build();
    }

    private int resolveSmallIcon() {
        try {
            int id = getResources().getIdentifier("ic_broadcast_audio", "drawable", getPackageName());
            if (id != 0) {
                return id;
            }
        } catch (Throwable ignored) {
        }
        return android.R.drawable.ic_media_play;
    }

    private void acquireLocks() {
        try {
            PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
            if (pm != null && (wakeLock == null || !wakeLock.isHeld())) {
                wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "MaterialTidal:JamCpu");
                wakeLock.setReferenceCounted(false);
                wakeLock.acquire();
            }
        } catch (Throwable ignored) {
        }

        try {
            WifiManager wm = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            if (wm != null) {
                if (wifiLock == null || !wifiLock.isHeld()) {
                    int lockMode = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                            ? WifiManager.WIFI_MODE_FULL_LOW_LATENCY
                            : WifiManager.WIFI_MODE_FULL_HIGH_PERF;
                    wifiLock = wm.createWifiLock(lockMode, "MaterialTidal:JamWifiSvc");
                    wifiLock.setReferenceCounted(false);
                    wifiLock.acquire();
                }
                if (multicastLock == null || !multicastLock.isHeld()) {
                    multicastLock = wm.createMulticastLock("MaterialTidal:JamMcastSvc");
                    multicastLock.setReferenceCounted(false);
                    multicastLock.acquire();
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private void releaseLocks() {
        try {
            if (wakeLock != null && wakeLock.isHeld()) {
                wakeLock.release();
            }
        } catch (Throwable ignored) {
        }
        wakeLock = null;

        try {
            if (wifiLock != null && wifiLock.isHeld()) {
                wifiLock.release();
            }
        } catch (Throwable ignored) {
        }
        wifiLock = null;

        try {
            if (multicastLock != null && multicastLock.isHeld()) {
                multicastLock.release();
            }
        } catch (Throwable ignored) {
        }
        multicastLock = null;
    }
}
