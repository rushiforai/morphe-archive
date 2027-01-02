package app.lowmist.extension.telegramx.hiding;

import androidx.annotation.Nullable;

import org.drinkless.tdlib.TdApi;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import app.lowmist.extension.telegramx.tdlib.TdlibHook;

/**
 * Removes the chats that are not in the chat list from the unread badges, as the user could not find what is unread.
 * One for each account. Only used by the TDLib thread.
 */
final class UnreadCounts {

    private final Map<String, TdApi.UpdateUnreadMessageCount> messages = new HashMap<>();
    private final Map<String, TdApi.UpdateUnreadChatCount> chats = new HashMap<>();
    /**
     * What was removed from the counts that the app has.
     */
    private final Map<String, TdApi.UpdateUnreadChatCount> removedChats = new HashMap<>();
    private final Map<String, TdApi.UpdateUnreadMessageCount> removedMessages = new HashMap<>();

    boolean arePrivateChatsMuted;

    static String getKey(@Nullable TdApi.ChatList list) {
        if (list instanceof TdApi.ChatListFolder folder) return "folder" + folder.chatFolderId;
        return list instanceof TdApi.ChatListArchive ? "archive" : "main";
    }

    /**
     * Saves the counts and changes the update.
     */
    void onUpdate(TdApi.UpdateUnreadMessageCount update, Collection<ChatState> hiddenChats) {
        String key = getKey(update.chatList);
        messages.put(key, copy(update));

        TdApi.UpdateUnreadMessageCount removed = countMessages(update.chatList, hiddenChats);
        removedMessages.put(key, removed);
        subtract(update, removed);
    }

    void onUpdate(TdApi.UpdateUnreadChatCount update, Collection<ChatState> hiddenChats) {
        String key = getKey(update.chatList);
        chats.put(key, copy(update));

        TdApi.UpdateUnreadChatCount removed = countChats(update.chatList, hiddenChats);
        removedChats.put(key, removed);
        subtract(update, removed);
    }

    /**
     * Updates the badges of the app after something about a hidden chat changed.
     */
    void refresh(int clientId, Collection<ChatState> hiddenChats) {
        for (Map.Entry<String, TdApi.UpdateUnreadMessageCount> entry : messages.entrySet()) {
            TdApi.UpdateUnreadMessageCount before = removedMessages.get(entry.getKey());
            TdApi.UpdateUnreadMessageCount update = copy(entry.getValue());
            TdApi.UpdateUnreadMessageCount removed = countMessages(update.chatList, hiddenChats);
            if (before.unreadCount != removed.unreadCount || before.unreadUnmutedCount != removed.unreadUnmutedCount) {
                removedMessages.put(entry.getKey(), removed);
                subtract(update, removed);
                TdlibHook.injectUpdate(clientId, update);
            }
        }
        for (Map.Entry<String, TdApi.UpdateUnreadChatCount> entry : chats.entrySet()) {
            TdApi.UpdateUnreadChatCount before = removedChats.get(entry.getKey());
            TdApi.UpdateUnreadChatCount update = copy(entry.getValue());
            TdApi.UpdateUnreadChatCount removed = countChats(update.chatList, hiddenChats);
            if (before.totalCount != removed.totalCount
                    || before.unreadCount != removed.unreadCount
                    || before.unreadUnmutedCount != removed.unreadUnmutedCount
                    || before.markedAsUnreadCount != removed.markedAsUnreadCount
                    || before.markedAsUnreadUnmutedCount != removed.markedAsUnreadUnmutedCount) {
                removedChats.put(entry.getKey(), removed);
                subtract(update, removed);
                TdlibHook.injectUpdate(clientId, update);
            }
        }
    }

    private TdApi.UpdateUnreadMessageCount countMessages(TdApi.ChatList list, Collection<ChatState> hiddenChats) {
        TdApi.UpdateUnreadMessageCount count = new TdApi.UpdateUnreadMessageCount(list, 0, 0);
        String key = getKey(list);
        for (ChatState chat : hiddenChats) {
            if (!chat.positions.containsKey(key)) continue;
            count.unreadCount += chat.unreadCount;
            if (!isMuted(chat)) count.unreadUnmutedCount += chat.unreadCount;
        }
        return count;
    }

    private TdApi.UpdateUnreadChatCount countChats(TdApi.ChatList list, Collection<ChatState> hiddenChats) {
        TdApi.UpdateUnreadChatCount count = new TdApi.UpdateUnreadChatCount(list, 0, 0, 0, 0, 0);
        String key = getKey(list);
        for (ChatState chat : hiddenChats) {
            if (!chat.positions.containsKey(key)) continue;
            count.totalCount++;
            if (chat.unreadCount == 0 && !chat.isMarkedAsUnread) continue;

            boolean isUnmuted = !isMuted(chat);
            count.unreadCount++;
            if (isUnmuted) count.unreadUnmutedCount++;
            if (chat.unreadCount == 0) {
                count.markedAsUnreadCount++;
                if (isUnmuted) count.markedAsUnreadUnmutedCount++;
            }
        }
        return count;
    }

    private boolean isMuted(ChatState chat) {
        TdApi.ChatNotificationSettings settings = chat.notificationSettings;
        return settings == null || settings.useDefaultMuteFor ? arePrivateChatsMuted : settings.muteFor > 0;
    }

    private static TdApi.UpdateUnreadMessageCount copy(TdApi.UpdateUnreadMessageCount update) {
        return new TdApi.UpdateUnreadMessageCount(update.chatList, update.unreadCount, update.unreadUnmutedCount);
    }

    private static TdApi.UpdateUnreadChatCount copy(TdApi.UpdateUnreadChatCount update) {
        return new TdApi.UpdateUnreadChatCount(
                update.chatList, update.totalCount, update.unreadCount, update.unreadUnmutedCount,
                update.markedAsUnreadCount, update.markedAsUnreadUnmutedCount
        );
    }

    // TDLib sends the counts and the changes of the chats one after another, so they can differ for a moment.

    private static void subtract(TdApi.UpdateUnreadMessageCount update, TdApi.UpdateUnreadMessageCount removed) {
        update.unreadCount = Math.max(0, update.unreadCount - removed.unreadCount);
        update.unreadUnmutedCount = Math.max(0, update.unreadUnmutedCount - removed.unreadUnmutedCount);
    }

    private static void subtract(TdApi.UpdateUnreadChatCount update, TdApi.UpdateUnreadChatCount removed) {
        update.totalCount = Math.max(0, update.totalCount - removed.totalCount);
        update.unreadCount = Math.max(0, update.unreadCount - removed.unreadCount);
        update.unreadUnmutedCount = Math.max(0, update.unreadUnmutedCount - removed.unreadUnmutedCount);
        update.markedAsUnreadCount = Math.max(0, update.markedAsUnreadCount - removed.markedAsUnreadCount);
        update.markedAsUnreadUnmutedCount =
                Math.max(0, update.markedAsUnreadUnmutedCount - removed.markedAsUnreadUnmutedCount);
    }
}
