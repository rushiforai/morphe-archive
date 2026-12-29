package app.morphe.extension.newx.misc;

import android.app.Notification;

import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.newx.settings.NewXLogger;

/** Drops the notifications that X sends to bring you back, and keeps the ones about you. */
public final class NotificationFilter {
    private static final String SETTING = "newx.content.quieter_notifications";

    private NotificationFilter() {
    }

    /** Injection point: right before a notification is posted. */
    public static boolean isUnwanted(Notification notification) {
        try {
            return notification != null && isUnwantedChannel(notification.getChannelId())
                    && SettingsRegistry.getBooleanOrDefault(SETTING, true);
        } catch (RuntimeException exception) {
            NewXLogger.printException(() -> "Failed to filter a notification", exception);
            return false;
        }
    }

    /** X names its channels after the account and the kind, for example 12345-topics_high_priority. */
    static boolean isUnwantedChannel(String channel) {
        if (channel == null) return false;
        String kind = channel.substring(channel.indexOf('-') + 1);
        return kind.startsWith("recommendations") || kind.startsWith("topics") || kind.equals("news") || kind.equals("ads");
    }
}
