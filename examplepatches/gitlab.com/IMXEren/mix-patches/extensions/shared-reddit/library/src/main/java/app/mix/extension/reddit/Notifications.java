/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.extension.reddit;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;

/** Notification channels exist from Android 8, so older versions post without one. */
public final class Notifications {
    private Notifications() {}

    /** A builder for [channel], created on first use with [name] and [description] (null for none). */
    @SuppressWarnings("deprecation")
    public static Notification.Builder builder(Context context, String channel, String name, String description) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return new Notification.Builder(context);
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager != null && manager.getNotificationChannel(channel) == null) {
            NotificationChannel created = new NotificationChannel(channel, name, NotificationManager.IMPORTANCE_DEFAULT);
            if (description != null) created.setDescription(description);
            manager.createNotificationChannel(created);
        }
        return new Notification.Builder(context, channel);
    }

    /** Whether a notification posted to [channel] is shown, so neither the app nor the channel is blocked. */
    public static boolean shown(NotificationManager manager, String channel) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return true;
        if (!manager.areNotificationsEnabled()) return false;
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return true;
        NotificationChannel created = manager.getNotificationChannel(channel);
        return created == null || created.getImportance() != NotificationManager.IMPORTANCE_NONE;
    }
}
