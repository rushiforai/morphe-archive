package app.bin0culars.extension.reddit;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.IBinder;

public final class VideoBackgroundService extends Service {

    static final String ACTION_PAUSE = "app.bin0culars.VIDEO_BACKGROUND_PAUSE";
    private static final String CHANNEL_ID = "morphe_video_background";
    private static final int NOTIFICATION_ID = 0x4D564247;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_PAUSE.equals(intent.getAction())) {
            VideoPipPatch.stopBackground();
            stopSelf();
            return START_NOT_STICKY;
        }

        try {
            Notification notification = buildNotification();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                        NOTIFICATION_ID,
                        notification,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
            } else {
                startForeground(NOTIFICATION_ID, notification);
            }
        } catch (Exception ignored) {
            VideoPipPatch.stopBackground();
            stopSelf();
        }
        return START_NOT_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private Notification buildNotification() {
        ensureNotificationChannel();

        int smallIcon = getDrawableId("exo_notification_small_icon", android.R.drawable.ic_media_play);
        int pauseIcon = getDrawableId("exo_notification_pause", android.R.drawable.ic_media_pause);
        String title = getStringResource("morphe_video_background_title", "Playing in the background");
        String text = getStringResource("morphe_video_background_text", "Tap to go back to the video");
        String pauseLabel = getStringResource("morphe_video_background_pause", "Pause");

        Intent launchIntent = getPackageManager().getLaunchIntentForPackage(getPackageName());
        PendingIntent contentIntent = launchIntent != null
                ? PendingIntent.getActivity(
                        this,
                        0,
                        launchIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE)
                : null;

        Intent pauseIntent = new Intent(this, VideoBackgroundService.class).setAction(ACTION_PAUSE);
        PendingIntent pausePendingIntent = PendingIntent.getService(
                this,
                0,
                pauseIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification.Action pauseAction = new Notification.Action.Builder(
                        Icon.createWithResource(this, pauseIcon),
                        pauseLabel,
                        pausePendingIntent)
                .build();

        Notification.Builder builder = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? new Notification.Builder(this, CHANNEL_ID)
                : new Notification.Builder(this);

        builder.setSmallIcon(smallIcon)
                .setContentTitle(title)
                .setContentText(text)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .addAction(pauseAction);

        if (contentIntent != null) {
            builder.setContentIntent(contentIntent);
        }

        return builder.build();
    }

    private void ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null && manager.getNotificationChannel(CHANNEL_ID) == null) {
            String channelName = getStringResource("morphe_video_background_channel", "Background video");
            NotificationChannel channel =
                    new NotificationChannel(CHANNEL_ID, channelName, NotificationManager.IMPORTANCE_LOW);
            manager.createNotificationChannel(channel);
        }
    }

    private String getStringResource(String name, String fallback) {
        int resId = getResources().getIdentifier(name, "string", getPackageName());
        return resId != 0 ? getString(resId) : fallback;
    }

    private int getDrawableId(String name, int fallback) {
        int resId = getResources().getIdentifier(name, "drawable", getPackageName());
        return resId != 0 ? resId : fallback;
    }
}
