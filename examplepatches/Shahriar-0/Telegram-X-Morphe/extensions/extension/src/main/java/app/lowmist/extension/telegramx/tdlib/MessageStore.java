package app.lowmist.extension.telegramx.tdlib;

import androidx.annotation.Nullable;

import org.drinkless.tdlib.TdApi;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import app.morphe.extension.shared.Utils;

/**
 * Remembers the messages that the app was sent most recently. It is only kept in memory.
 */
public final class MessageStore implements TdlibInterceptor {

    private static final int MAXIMUM_MESSAGES = 5000;

    public interface MessageVisitor {
        void visit(TdApi.Message message);
    }

    public static final class StoredMessage {
        public final TdApi.Message message;
        /**
         * The channel, group or sender does not allow saving the message. Later code can change
         * {@link TdApi.Message#canBeSaved}, but not this.
         */
        public final boolean isRestricted;
        /**
         * The newest content, also if the message was edited.
         */
        public volatile TdApi.MessageContent content;

        StoredMessage(TdApi.Message message) {
            this.message = message;
            this.isRestricted = !message.canBeSaved;
            this.content = message.content;
        }
    }

    private static final class Key {
        final int clientId;
        final long chatId;
        final long messageId;

        Key(int clientId, long chatId, long messageId) {
            this.clientId = clientId;
            this.chatId = chatId;
            this.messageId = messageId;
        }

        @Override
        public boolean equals(@Nullable Object object) {
            return object instanceof Key key
                    && key.clientId == clientId && key.chatId == chatId && key.messageId == messageId;
        }

        @Override
        public int hashCode() {
            // Called several times for each message, so without the array that Objects.hash() needs.
            int hash = 31 * clientId + (int) (chatId ^ chatId >>> 32);
            return 31 * hash + (int) (messageId ^ messageId >>> 32);
        }
    }

    private static final Map<Key, StoredMessage> messages = Utils.createSizeRestrictedMap(MAXIMUM_MESSAGES);

    @Nullable
    public static StoredMessage get(int clientId, long chatId, long messageId) {
        synchronized (messages) {
            return messages.get(new Key(clientId, chatId, messageId));
        }
    }

    /**
     * @return The remembered messages of an account.
     */
    public static List<TdApi.Message> getAll(int clientId) {
        List<TdApi.Message> result = new ArrayList<>();
        synchronized (messages) {
            for (Map.Entry<Key, StoredMessage> entry : messages.entrySet()) {
                if (entry.getKey().clientId == clientId) result.add(entry.getValue().message);
            }
        }
        return result;
    }

    private static void add(int clientId, TdApi.Message message) {
        StoredMessage stored = new StoredMessage(message);
        synchronized (messages) {
            messages.put(new Key(clientId, message.chatId, message.id), stored);
        }
    }

    @Override
    public boolean onUpdate(int clientId, TdApi.Object update) {
        if (update instanceof TdApi.UpdateMessageContent newContent) {
            StoredMessage stored = get(clientId, newContent.chatId, newContent.messageId);
            if (stored != null) stored.content = newContent.newContent;
        } else {
            forEachMessage(update, message -> add(clientId, message));
        }
        return true;
    }

    @Override
    public void onResult(int clientId, TdApi.Function<?> request, TdApi.Object result) {
        forEachMessage(result, message -> add(clientId, message));
    }

    /**
     * Finds the messages in an update or result.
     */
    public static void forEachMessage(TdApi.Object object, MessageVisitor visitor) {
        // Updates.
        if (object instanceof TdApi.UpdateNewMessage update) {
            visit(visitor, update.message);
        } else if (object instanceof TdApi.UpdateChatLastMessage update) {
            visit(visitor, update.lastMessage);
        } else if (object instanceof TdApi.UpdateNewChat update) {
            visit(visitor, update.chat.lastMessage);
        } else if (object instanceof TdApi.UpdateMessageSendSucceeded update) {
            visit(visitor, update.message);
        } else if (object instanceof TdApi.UpdateMessageSendFailed update) {
            visit(visitor, update.message);
        }
        // Results.
        else if (object instanceof TdApi.Message message) {
            visit(visitor, message);
        } else if (object instanceof TdApi.Messages result) {
            visitAll(visitor, result.messages);
        } else if (object instanceof TdApi.FoundMessages result) {
            visitAll(visitor, result.messages);
        } else if (object instanceof TdApi.FoundChatMessages result) {
            visitAll(visitor, result.messages);
        } else if (object instanceof TdApi.MessageThreadInfo result) {
            visitAll(visitor, result.messages);
        } else if (object instanceof TdApi.Chat chat) {
            visit(visitor, chat.lastMessage);
        }
    }

    private static void visit(MessageVisitor visitor, @Nullable TdApi.Message message) {
        // TDLib returns null for messages that do not exist.
        if (message != null) visitor.visit(message);
    }

    private static void visitAll(MessageVisitor visitor, @Nullable TdApi.Message[] messages) {
        if (messages == null) return;
        for (TdApi.Message message : messages) visit(visitor, message);
    }
}
