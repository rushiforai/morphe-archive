package oto.playback;

import android.app.Notification;
import android.app.NotificationManager;
import android.content.Context;
import android.service.notification.StatusBarNotification;

public final class PausedNotification {
    private PausedNotification() {}

    public static boolean isResumable(Context context, long trackId) {
        if (trackId == -1) return false;
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager == null) return false;
        for (StatusBarNotification active : manager.getActiveNotifications()) {
            Notification notification = active.getNotification();
            if (active.getId() == 1 && "playing_notification".equals(notification.getChannelId())
                    && notification.deleteIntent != null) {
                return true;
            }
        }
        return false;
    }
}
