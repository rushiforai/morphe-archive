package app.morphe.ytmconnect.extension.connect;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;
import android.os.PowerManager;
import android.util.Log;

/**
 * Foreground service that keeps the YouTube Music Connect HTTP API client alive while the app is in
 * the background. Holds a {@link PowerManager#PARTIAL_WAKE_LOCK} so the connection survives doze.
 */
public class ConnectForegroundService extends Service {

    public static final String ACTION_START_CONNECT =
            "app.morphe.ytmconnect.extension.connect.action.START_CONNECT";
    public static final String ACTION_TOGGLE =
            "app.morphe.ytmconnect.extension.connect.action.TOGGLE";
    public static final String ACTION_NEXT =
            "app.morphe.ytmconnect.extension.connect.action.NEXT";
    public static final String ACTION_PREVIOUS =
            "app.morphe.ytmconnect.extension.connect.action.PREVIOUS";
    public static final String ACTION_STOP =
            "app.morphe.ytmconnect.extension.connect.action.STOP";

    private static final String CHANNEL_ID = "connect";
    private static final int NOTIFICATION_ID = 1;

    private ConnectManager manager;
    private PowerManager.WakeLock wakeLock;

    public static void start(Context context) {
        Intent intent = new Intent(context, ConnectForegroundService.class);
        intent.setAction(ACTION_START_CONNECT);
        context.startForegroundService(intent);
    }

    public static void stop(Context context) {
        Intent intent = new Intent(context, ConnectForegroundService.class);
        intent.setAction(ACTION_STOP);
        context.startService(intent);
    }

    public static void togglePlay(Context context) {
        Intent intent = new Intent(context, ConnectForegroundService.class);
        intent.setAction(ACTION_TOGGLE);
        context.startService(intent);
    }

    public static void next(Context context) {
        Intent intent = new Intent(context, ConnectForegroundService.class);
        intent.setAction(ACTION_NEXT);
        context.startService(intent);
    }

    public static void previous(Context context) {
        Intent intent = new Intent(context, ConnectForegroundService.class);
        intent.setAction(ACTION_PREVIOUS);
        context.startService(intent);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        manager = ConnectManager.ConnectManagerHolder.get(getApplicationContext());

        PowerManager powerManager = (PowerManager) getSystemService(Context.POWER_SERVICE);
        if (powerManager != null) {
            wakeLock = powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,
                    "app.morphe.ytmconnect.extension.connect:WakeLock");
            wakeLock.acquire(10 * 60 * 1000);
        }

        Notification notification = new Notification.Builder(this, CHANNEL_ID)
                .setContentTitle("YouTube Music Connect")
                .setContentText("Disconnected")
                .setSmallIcon(android.R.drawable.ic_media_play)
                .setOngoing(true)
                .build();
        startForeground(NOTIFICATION_ID, notification);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            String action = intent.getAction();
            if (ACTION_START_CONNECT.equals(action)) {
                if (manager != null && manager.hasLastDevice()) {
                    manager.connectLastDevice();
                }
            } else if (ACTION_TOGGLE.equals(action)) {
                if (manager != null) manager.sendTogglePlay();
            } else if (ACTION_NEXT.equals(action)) {
                if (manager != null) manager.sendNext();
            } else if (ACTION_PREVIOUS.equals(action)) {
                if (manager != null) manager.sendPrevious();
            } else if (ACTION_STOP.equals(action)) {
                stopSelf();
            }
        }
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (wakeLock != null) {
            wakeLock.release();
            wakeLock = null;
        }
        if (manager != null) {
            manager.disconnect();
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void createNotificationChannel() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "YouTube Music Connect",
                    NotificationManager.IMPORTANCE_LOW);
            channel.setDescription("Controls YouTube Music playback via Pear Desktop");
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }
}