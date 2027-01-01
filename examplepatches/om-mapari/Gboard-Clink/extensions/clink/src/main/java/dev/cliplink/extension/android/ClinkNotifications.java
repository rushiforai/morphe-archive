package dev.cliplink.extension.android;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

/** Builds the notification of the foreground service. IDs are unique to this patch. */
final class ClinkNotifications {
    static final String CHANNEL_ID = "dev.cliplink.service";
    static final int NOTIFICATION_ID = 0x434C4B; // "CLK"

    private ClinkNotifications() {
    }

    static void ensureChannel(Context context) {
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager == null || manager.getNotificationChannel(CHANNEL_ID) != null) {
            return;
        }
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID, "Clink", NotificationManager.IMPORTANCE_LOW);
        channel.setDescription("Shows that Clink is running.");
        channel.setShowBadge(false);
        manager.createNotificationChannel(channel);
    }

    static Notification build(Context context, String text) {
        ensureChannel(context);
        Intent open = new Intent(context, dev.cliplink.extension.ClinkSettingsActivity.class)
                .setAction(dev.cliplink.extension.ClinkSettingsActivity.ACTION_OPEN_SETTINGS);
        PendingIntent pending = PendingIntent.getActivity(
                context, 0, open, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        return new Notification.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.stat_notify_sync)
                .setContentTitle("Clink")
                .setContentText(text)
                .setContentIntent(pending)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .build();
    }
}
