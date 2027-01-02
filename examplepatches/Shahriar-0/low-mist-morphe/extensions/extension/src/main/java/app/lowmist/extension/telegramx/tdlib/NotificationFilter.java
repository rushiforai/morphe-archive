package app.lowmist.extension.telegramx.tdlib;

import org.drinkless.tdlib.TdApi;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Removes notifications, and changes what the app is told about them afterwards to match. Needs one object for each
 * account, and can only be used by the TDLib thread.
 */
public abstract class NotificationFilter {

    /**
     * The id of each group, with the ids of the notifications that the app does not know of.
     */
    private final Map<Integer, Set<Integer>> hiddenIds = new HashMap<>();

    /**
     * @return If the app should get the update.
     */
    public final boolean onUpdate(TdApi.Object update) {
        if (update instanceof TdApi.UpdateNotificationGroup group) return onGroup(group);
        if (update instanceof TdApi.UpdateNotification changed) {
            Set<Integer> hidden = hiddenIds.get(changed.notificationGroupId);
            return hidden == null || !hidden.contains(changed.notification.id);
        }
        if (update instanceof TdApi.UpdateActiveNotifications active) onActiveNotifications(active);
        return true;
    }

    /**
     * @return If there is something left that the app must know.
     */
    private boolean onGroup(TdApi.UpdateNotificationGroup update) {
        Set<Integer> hidden = hiddenIds.get(update.notificationGroupId);
        if (hidden == null) hidden = new HashSet<>();

        int addedCount = update.addedNotifications.length;
        int removedCount = update.removedNotificationIds.length;

        update.addedNotifications = removeHidden(update.chatId, update.type, update.addedNotifications, hidden);

        List<Integer> removed = new ArrayList<>();
        for (int id : update.removedNotificationIds) {
            if (!hidden.remove(id)) removed.add(id);
        }
        update.removedNotificationIds = new int[removed.size()];
        for (int i = 0; i < removed.size(); i++) update.removedNotificationIds[i] = removed.get(i);

        if (hidden.isEmpty() || update.totalCount == 0) {
            hiddenIds.remove(update.notificationGroupId);
        } else {
            hiddenIds.put(update.notificationGroupId, hidden);
            update.totalCount = Math.max(update.addedNotifications.length, update.totalCount - hidden.size());
        }

        boolean wasChanged = update.addedNotifications.length != addedCount
                || update.removedNotificationIds.length != removedCount;
        return !wasChanged || update.addedNotifications.length > 0 || update.removedNotificationIds.length > 0;
    }

    private void onActiveNotifications(TdApi.UpdateActiveNotifications update) {
        List<TdApi.NotificationGroup> groups = new ArrayList<>();
        for (TdApi.NotificationGroup group : update.groups) {
            Set<Integer> hidden = new HashSet<>();
            group.notifications = removeHidden(group.chatId, group.type, group.notifications, hidden);
            if (!hidden.isEmpty()) {
                hiddenIds.put(group.id, hidden);
                group.totalCount = Math.max(group.notifications.length, group.totalCount - hidden.size());
                if (group.notifications.length == 0) continue;
            }
            groups.add(group);
        }
        update.groups = groups.toArray(new TdApi.NotificationGroup[0]);
    }

    private TdApi.Notification[] removeHidden(
            long chatId, TdApi.NotificationGroupType groupType, TdApi.Notification[] notifications, Set<Integer> hidden) {
        List<TdApi.Notification> visible = new ArrayList<>(notifications.length);
        for (TdApi.Notification notification : notifications) {
            if (isHidden(chatId, groupType, notification.type)) {
                hidden.add(notification.id);
            } else {
                visible.add(notification);
            }
        }
        return visible.toArray(new TdApi.Notification[0]);
    }

    /**
     * @param groupType If these are mentions or normal messages.
     */
    protected abstract boolean isHidden(
            long chatId, TdApi.NotificationGroupType groupType, TdApi.NotificationType notification);
}
