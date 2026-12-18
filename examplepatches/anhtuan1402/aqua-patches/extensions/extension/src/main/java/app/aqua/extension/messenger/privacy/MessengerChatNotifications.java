package app.aqua.extension.messenger.privacy;

import android.app.Notification;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Bundle;
import android.os.Parcelable;
import android.service.notification.StatusBarNotification;

/**
 * Reads active Messenger chat notifications so unsent-message handling can salvage
 * the text and timestamp of a message before Messenger recalls its notification.
 */
final class MessengerChatNotifications {
    private MessengerChatNotifications() { }

    static final class Line {
        final String text;
        final long time;

        Line(String text, long time) {
            this.text = text;
            this.time = time;
        }
    }

    @SuppressWarnings("deprecation")
    static Line line(Context context, String id) {
        if (context == null || id == null || id.isEmpty()) return null;
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager == null) return null;
        for (StatusBarNotification shown : manager.getActiveNotifications()) {
            Bundle extras = shown.getNotification().extras;
            if (extras == null || shown.getTag() == null) continue;
            Parcelable[] messages = extras.getParcelableArray(Notification.EXTRA_MESSAGES);
            Bundle found = null;
            Bundle newest = null;
            if (messages != null) {
                for (Parcelable item : messages) {
                    if (!(item instanceof Bundle)) continue;
                    newest = (Bundle) item;
                    Bundle lineExtras = newest.getBundle("extras");
                    Object lineId = lineExtras == null ? null : lineExtras.get("msgId");
                    if (lineId != null && id.equals(String.valueOf(lineId))) {
                        found = newest;
                    }
                }
            }
            Object notificationId = extras.get("msgId");
            if (found == null && notificationId != null && id.equals(String.valueOf(notificationId))) {
                if (newest == null) {
                    CharSequence text = extras.getCharSequence(Notification.EXTRA_TEXT);
                    if (text != null) return new Line(text.toString(), 0L);
                    continue;
                }
                found = newest;
            }
            if (found == null) continue;
            CharSequence text = found.getCharSequence("text");
            return new Line(text == null ? null : text.toString(), found.getLong("time"));
        }
        return null;
    }
}
