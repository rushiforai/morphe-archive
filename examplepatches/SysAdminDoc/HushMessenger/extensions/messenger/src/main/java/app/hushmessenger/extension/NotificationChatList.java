package app.hushmessenger.extension;

import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

/**
 * Open the chat list from notifications (#400). Tapping a message notification opens Messenger on its chat list instead
 * of the chat, so the chat isn't opened, and isn't marked Seen, until it's picked from the list. The tap gets Messenger's
 * own launcher intent in a fresh task: its main screen is singleTop and keeps an open chat inside it, so bringing the old
 * task forward would show whatever chat was left open. Calls run in a task of their own and stay up. The notification's
 * buttons keep the intents Messenger gave them.
 *
 * It has no hook of its own. Quiet mode's call at the top of the messaging notification poster hands every message
 * notification here first.
 */
final class NotificationChatList {
    static final String KEY = "notification_chat_list";
    /** One request code for every swapped tap, since they all open the same thing. */
    private static final int REQUEST = 400;
    private static volatile boolean logged;

    private NotificationChatList() {}

    static void resetForTests() {
        logged = false;
    }

    /** The notification with its tap pointed at the chat list, or the same one when the switch is off. */
    static Notification apply(Notification notification) {
        if (notification == null || notification.contentIntent == null) return notification;
        try {
            if (!Settings.wouldUse(KEY)) return notification;
            Context context = Settings.appContext;
            PendingIntent list = context == null ? null : chatList(context);
            if (list == null) return notification;
            // A copy, so the notification Messenger keeps still opens its chat if it posts it again with the switch off.
            Notification swapped = notification.clone();
            swapped.contentIntent = list;
            if (swapped.publicVersion != null) swapped.publicVersion.contentIntent = list;
            Settings.enabled(KEY);
            if (!logged) {
                logged = true;
                android.util.Log.i("HushMessenger", "notification_chat_list: a message notification's tap opens the chat list");
            }
            return swapped;
        } catch (RuntimeException error) {
            Settings.hookFailed(KEY, "Couldn't point the notification at the chat list", error);
            return notification;
        }
    }

    /** Messenger's launcher entry, whichever icon is picked, starting a fresh task on the chat list. */
    static PendingIntent chatList(Context context) {
        Intent open = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        if (open == null) return null;
        open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        return PendingIntent.getActivity(context, REQUEST, open, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }
}
