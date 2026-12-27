package app.hushmessenger.extension;

import android.app.Notification;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import android.service.notification.StatusBarNotification;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Group chat notifications (#317). Messenger posts each chat's notification on its own, so a few people writing at once
 * fill the shade. With the switch on, every message notification joins one group, and once two chats are in it a
 * summary goes up with them, so Android shows one Messenger notification that expands to each chat. Each chat still
 * rings the way Messenger set it up: the group alerts for its children, never for the summary, and the summary only
 * counts the chats and lists their last lines.
 *
 * <p>It has no hook of its own. Quiet mode's call at the top of the messaging notification poster hands every message
 * notification here last, so a quiet copy is grouped too. Messenger takes a chat's notification down itself once you
 * read it, and Android's shade stops showing a summary whose group has one chat or none left. The summary's count and
 * lines catch up with the next message.
 */
final class ChatGroups {
    static final String KEY = "chat_groups";
    static final String GROUP = "hush_chats";
    static final String SUMMARY_TAG = "hush_chat_group";
    static final int SUMMARY_ID = 317;
    /** A group gets its summary once it has this many chats. */
    static final int SUMMARY_FROM = 2;
    /** The most lines the summary lists, newest first. */
    static final int LINES = 6;
    private static volatile boolean logged;

    private ChatGroups() {}

    static void resetForTests() {
        logged = false;
    }

    /** The notification in the chats' group, or the same one when the switch is off or it isn't a message. */
    static Notification apply(Notification notification) {
        if (notification == null) return notification;
        try {
            if (!Settings.wouldUse(KEY) || !isMessage(notification)) return notification;
            Context context = Settings.appContext;
            if (context == null) return notification;
            // A copy: Messenger keeps the one it built, so a post with the switch off later comes up ungrouped.
            Notification grouped = Notification.Builder.recoverBuilder(context, notification.clone())
                .setGroup(GROUP).setGroupAlertBehavior(Notification.GROUP_ALERT_CHILDREN).build();
            summary(context, grouped);
            Settings.enabled(KEY);
            if (!logged) {
                logged = true;
                android.util.Log.i("HushMessenger", "chat_groups: message notifications go up in one group");
            }
            return grouped;
        } catch (RuntimeException error) {
            Settings.hookFailed(KEY, "Couldn't group the notification", error);
            return notification;
        }
    }

    /** A chat's message, the kind the poster also hands up for reactions and calls it missed. */
    static boolean isMessage(Notification notification) {
        if (Notification.CATEGORY_MESSAGE.equals(notification.category)) return true;
        return notification.extras != null && notification.extras.containsKey(Notification.EXTRA_MESSAGES);
    }

    /** Which chat a notification is for: its conversation shortcut, else its title. */
    static String chat(Notification notification) {
        if (Build.VERSION.SDK_INT >= 26 && notification.getShortcutId() != null) return notification.getShortcutId();
        CharSequence title = notification.extras == null ? null : notification.extras.getCharSequence(Notification.EXTRA_TITLE);
        return title == null ? "" : title.toString();
    }

    /** The summary's line for one chat: who it is and what they wrote last. */
    static CharSequence line(Notification notification) {
        CharSequence title = notification.extras.getCharSequence(Notification.EXTRA_TITLE);
        CharSequence text = notification.extras.getCharSequence(Notification.EXTRA_TEXT);
        if (title == null) return text == null ? "" : text;
        return text == null ? title : title + ": " + text;
    }

    /** Puts the summary up, or refreshes it, once the group holds two chats with the one on its way. */
    // Lint reads the extension's own manifest; the summary groups notifications Messenger already showed, so the grant is there.
    @android.annotation.SuppressLint("NotificationPermission")
    static void summary(Context context, Notification newest) {
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager == null) return;
        Map<String, CharSequence> chats = new LinkedHashMap<>();
        for (StatusBarNotification shown : manager.getActiveNotifications()) {
            Notification child = shown.getNotification();
            if (!GROUP.equals(child.getGroup()) || (child.flags & Notification.FLAG_GROUP_SUMMARY) != 0) continue;
            chats.put(chat(child), line(child));
        }
        String key = chat(newest);
        chats.remove(key);
        chats.put(key, line(newest));
        if (chats.size() < SUMMARY_FROM) return;
        SettingsText text = new SettingsText(context);
        Notification.InboxStyle inbox = new Notification.InboxStyle();
        List<CharSequence> lines = new ArrayList<>(chats.values());
        for (int at = lines.size() - 1, shown = 0; at >= 0 && shown < LINES; at--, shown++) inbox.addLine(lines.get(at));
        String count = text.get("chat_groups_count", chats.size());
        inbox.setBigContentTitle(count);
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(context, newest.getChannelId()) : new Notification.Builder(context);
        builder.setSmallIcon(newest.getSmallIcon()).setColor(newest.color).setContentTitle(count).setContentText(line(newest))
            .setStyle(inbox).setGroup(GROUP).setGroupSummary(true).setGroupAlertBehavior(Notification.GROUP_ALERT_CHILDREN)
            .setOnlyAlertOnce(true).setAutoCancel(true).setCategory(Notification.CATEGORY_MESSAGE).setContentIntent(newest.contentIntent);
        manager.notify(SUMMARY_TAG, SUMMARY_ID, builder.build());
    }
}
