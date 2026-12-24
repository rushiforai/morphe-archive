package fr.josselinonduty.snapchat.tools;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import fr.josselinonduty.snapchat.Prefs;

/**
 * Holds the process while an Auto Snap / Auto Snap Streak alarm fired with the screen off or
 * locked (so the invisible bootstrap window cannot start yet). The service shows a low-importance
 * ongoing notification, does NOT hold a wake lock and does NOT wake the screen: a runtime receiver
 * waits for the system USER_PRESENT broadcast (device unlocked and interactive), then arms the
 * real AUTO_SNAP_RUN alarm ~1.2 s later and stops itself. AutoSnapReceiver then launches the
 * invisible bootstrap window and performs the configured send.
 */
public final class AutoSnapService extends Service {
    private static final String TAG = "SnapTweaksAutoSnap";
    private static final String CHANNEL_ID = "snaptweaks_auto_snap_pending";
    private static final int NOTIF_ID = 4214;

    private BroadcastReceiver unlockReceiver;
    private boolean triggered;

    public static void start(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        Intent intent = new Intent(app, AutoSnapService.class);
        if (Build.VERSION.SDK_INT >= 26) app.startForegroundService(intent);
        else app.startService(intent);
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        try {
            Prefs.init(getApplicationContext());
            ensureChannel();
            Notification.Builder b = Build.VERSION.SDK_INT >= 26
                    ? new Notification.Builder(this, CHANNEL_ID) : new Notification.Builder(this);
            b.setSmallIcon(android.R.drawable.stat_notify_sync)
                    .setContentTitle("Auto Snap")
                    .setContentText("Waiting for unlock to send the scheduled Snap")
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
            Log.w(TAG, "AutoSnapService foreground start failed: " + t);
            stopSelf();
            return;
        }
        try {
            unlockReceiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    handleTrigger(intent == null ? null : intent.getAction());
                }
            };
            IntentFilter f = new IntentFilter();
            f.addAction(Intent.ACTION_USER_PRESENT);
            f.addAction(Intent.ACTION_SCREEN_ON);
            if (Build.VERSION.SDK_INT >= 33) registerReceiver(unlockReceiver, f, Context.RECEIVER_EXPORTED);
            else registerReceiver(unlockReceiver, f);
        } catch (Throwable t) {
            Log.w(TAG, "AutoSnapService receiver register failed: " + t);
        }
        // If the device was already unlocked and interactive when the service started, run now.
        handleTrigger("start");
    }

    private void ensureChannel() {
        try {
            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null && Build.VERSION.SDK_INT >= 26 && nm.getNotificationChannel(CHANNEL_ID) == null) {
                NotificationChannel ch = new NotificationChannel(CHANNEL_ID, "Auto Snap",
                        NotificationManager.IMPORTANCE_LOW);
                ch.setDescription("Waiting for unlock to send a scheduled Snap");
                ch.setShowBadge(false);
                ch.setSound(null, null);
                nm.createNotificationChannel(ch);
            }
        } catch (Throwable ignored) {
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        try {
            Prefs.init(getApplicationContext());
            if (!Prefs.getBool(Prefs.AUTO_DEFERRED_PENDING, false)) {
                stopSelf();
            }
        } catch (Throwable ignored) {
        }
        return START_NOT_STICKY;
    }

    private void handleTrigger(String action) {
        if (triggered) return;
        try {
            Prefs.init(getApplicationContext());
            if (!Prefs.getBool(Prefs.AUTO_DEFERRED_PENDING, false)) {
                stopSelf();
                return;
            }
            boolean interactive = true;
            boolean locked = false;
            try {
                android.os.PowerManager pm = (android.os.PowerManager) getSystemService(Context.POWER_SERVICE);
                interactive = pm != null && pm.isInteractive();
                android.app.KeyguardManager km = (android.app.KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
                locked = km != null && km.isKeyguardLocked();
            } catch (Throwable ignored) {
            }
            // USER_PRESENT is sent after unlock; "start" may arrive while already unlocked.
            // SCREEN_ON alone is ignored while the keyguard is still showing.
            if (!interactive || locked) return;
            triggered = true;
            Prefs.setBool(Prefs.AUTO_DEFERRED_PENDING, false);
            Prefs.setBool(Prefs.AUTO_DEFERRED_RUN, true);
            AutoSnapScheduler.scheduleTestIn(getApplicationContext(), 1200L);
            Log.i(TAG, "deferred auto run armed after " + action);
        } catch (Throwable t) {
            Log.w(TAG, "AutoSnapService trigger failed: " + t);
        }
        cleanupAndStop();
    }

    private void cleanupAndStop() {
        try {
            if (unlockReceiver != null) unregisterReceiver(unlockReceiver);
        } catch (Throwable ignored) {
        }
        unlockReceiver = null;
        try {
            if (Build.VERSION.SDK_INT >= 24) stopForeground(STOP_FOREGROUND_REMOVE);
            else stopForeground(true);
        } catch (Throwable ignored) {
        }
        stopSelf();
    }

    @Override
    public void onDestroy() {
        try {
            if (unlockReceiver != null) unregisterReceiver(unlockReceiver);
        } catch (Throwable ignored) {
        }
        unlockReceiver = null;
        super.onDestroy();
    }
}
