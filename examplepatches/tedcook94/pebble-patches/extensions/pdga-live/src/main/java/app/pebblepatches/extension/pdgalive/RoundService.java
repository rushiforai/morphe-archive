package app.pebblepatches.extension.pdgalive;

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
import android.util.Log;

/**
 * Keeps PDGA Live running while a scorecard is open. Android otherwise pauses the app soon after the phone
 * is locked, which stops watch scores and the tournament director's messages.
 */
public final class RoundService extends Service {
    private static final String CHANNEL = "pebble_round";
    private static final int NOTIFICATION_ID = 0x5EBB1E;

    private static boolean running;

    static void start(Context context) {
        if (running) return;
        Intent intent = new Intent(context, RoundService.class);
        try {
            if (Build.VERSION.SDK_INT >= 26) context.startForegroundService(intent);
            else context.startService(intent);
            running = true;
        } catch (RuntimeException e) {
            // Android 12+ doesn't allow this from the background. The next state change tries again.
            Log.w(PdgaBridge.TAG, "Could not start the round service", e);
        }
    }

    static void stop(Context context) {
        if (!running) return;
        running = false;
        context.stopService(new Intent(context, RoundService.class));
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        try {
            Notification notification = createNotification();
            if (Build.VERSION.SDK_INT >= 34) {
                startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
            } else {
                startForeground(NOTIFICATION_ID, notification);
            }
            Log.i(PdgaBridge.TAG, "Round service started");
        } catch (RuntimeException e) {
            Log.w(PdgaBridge.TAG, "Could not keep PDGA Live in the foreground", e);
            stopSelf();
        }
        return START_NOT_STICKY;
    }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        stopSelf();
    }

    @Override
    public void onDestroy() {
        running = false;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private Notification createNotification() {
        Notification.Builder builder;
        if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel(
                    CHANNEL, "Pebble scoring", NotificationManager.IMPORTANCE_LOW));
            builder = new Notification.Builder(this, CHANNEL);
        } else {
            builder = new Notification.Builder(this);
        }
        Intent launch = getPackageManager().getLaunchIntentForPackage(getPackageName());
        if (launch != null) {
            builder.setContentIntent(PendingIntent.getActivity(this, 0, launch, PendingIntent.FLAG_IMMUTABLE));
        }
        return builder
                .setSmallIcon(android.R.drawable.ic_menu_edit)
                .setContentTitle("Scoring on your Pebble")
                .setContentText("Keeps PDGA Live connected during the round.")
                .setOngoing(true)
                // Shown on the phone only; forwarding it to the watch would cover the watchapp.
                .setLocalOnly(true)
                .build();
    }
}
