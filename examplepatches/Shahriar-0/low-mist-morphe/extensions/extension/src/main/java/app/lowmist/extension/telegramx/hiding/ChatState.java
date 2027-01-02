package app.lowmist.extension.telegramx.hiding;

import androidx.annotation.Nullable;

import org.drinkless.tdlib.TdApi;

import java.util.LinkedHashMap;
import java.util.Map;

import app.morphe.extension.shared.Utils;

/**
 * What Telegram sent about a chat, before anything was hidden. Only used by the TDLib thread.
 */
final class ChatState {

    private static final int MAXIMUM_SKIPPED = 500;

    private static final class SkippedMessage {
        final long id;
        /**
         * Otherwise it was sent by the user.
         */
        final boolean isHidden;

        SkippedMessage(long id, boolean isHidden) {
            this.id = id;
            this.isHidden = isHidden;
        }
    }

    final long id;
    /**
     * The other person in a private or secret chat, or 0.
     */
    final long userId;

    @Nullable
    TdApi.Message lastMessage;
    /**
     * The newest message that is not hidden, if it's known.
     */
    @Nullable
    TdApi.Message lastVisibleMessage;
    /**
     * The last message that the app was given.
     */
    @Nullable
    TdApi.Message shownMessage;
    /**
     * If {@link #shownMessage} only says that there is a hidden message.
     */
    boolean isPlaceholderShown;
    /**
     * The message before this one was already looked for.
     */
    long searchedBeforeMessageId;

    /**
     * If the app was told that the chat is in no list.
     */
    boolean isHidden;
    /**
     * The position in each list. The key is from {@link UnreadCounts#getKey}.
     */
    final Map<String, TdApi.ChatPosition> positions = new LinkedHashMap<>();

    int unreadCount;
    boolean isMarkedAsUnread;
    @Nullable
    TdApi.ChatNotificationSettings notificationSettings;

    boolean isOpen;
    long lastReadMessageId;
    long newestMessageId;
    /**
     * The id of a message, with the one directly after it if that never has to be read.
     */
    private final Map<Long, SkippedMessage> skippedAfter = Utils.createSizeRestrictedMap(MAXIMUM_SKIPPED);

    ChatState(TdApi.Chat chat) {
        id = chat.id;
        if (chat.type instanceof TdApi.ChatTypePrivate type) {
            userId = type.userId;
        } else if (chat.type instanceof TdApi.ChatTypeSecret type) {
            userId = type.userId;
        } else {
            userId = 0;
        }
        setLastMessage(chat.lastMessage);
        setPositions(chat.positions);
        unreadCount = chat.unreadCount;
        isMarkedAsUnread = chat.isMarkedAsUnread;
        notificationSettings = chat.notificationSettings;
        lastReadMessageId = chat.lastReadInboxMessageId;
    }

    void setLastMessage(@Nullable TdApi.Message message) {
        lastMessage = message;
        if (message != null) newestMessageId = message.id;
    }

    void setPosition(TdApi.ChatPosition position) {
        String key = UnreadCounts.getKey(position.list);
        // Only the app gets channels that are not in a list but shown for another reason, such as a proxy.
        if (position.order == 0 || position.source != null) {
            positions.remove(key);
        } else {
            positions.put(key, position);
        }
    }

    void setPositions(@Nullable TdApi.ChatPosition[] newPositions) {
        positions.clear();
        if (newPositions == null) return;
        for (TdApi.ChatPosition position : newPositions) setPosition(position);
    }

    TdApi.ChatPosition[] getShownPositions() {
        return isHidden ? new TdApi.ChatPosition[0] : positions.values().toArray(new TdApi.ChatPosition[0]);
    }

    void addSkipped(long previousMessageId, long messageId, boolean isHidden) {
        skippedAfter.put(previousMessageId, new SkippedMessage(messageId, isHidden));
    }

    void forgetSkipped() {
        skippedAfter.clear();
    }

    /**
     * @return The id of the newest hidden message that only has hidden ones, or ones of the user, between it and the
     * last read message. Or 0 if there is none.
     */
    long getHiddenUnreadMessageId() {
        long messageId = lastReadMessageId;
        long hiddenMessageId = 0;
        for (SkippedMessage next = skippedAfter.get(messageId); next != null && next.id > messageId;
             next = skippedAfter.get(messageId)) {
            messageId = next.id;
            if (next.isHidden) hiddenMessageId = messageId;
        }
        return hiddenMessageId;
    }
}
