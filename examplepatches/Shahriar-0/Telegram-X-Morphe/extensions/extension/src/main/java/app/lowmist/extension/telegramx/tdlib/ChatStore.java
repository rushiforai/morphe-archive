package app.lowmist.extension.telegramx.tdlib;

import androidx.annotation.Nullable;

import org.drinkless.tdlib.TdApi;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Remembers the groups and channels of each account. TDLib always sends a chat before anything else mentions it.
 */
public final class ChatStore implements TdlibInterceptor {

    public static final class ChatInfo {
        public final long id;
        public final boolean isChannel;
        /**
         * The name Telegram has, and not the custom name of the user.
         */
        public volatile String title;

        ChatInfo(long id, boolean isChannel, String title) {
            this.id = id;
            this.isChannel = isChannel;
            this.title = title;
        }
    }

    private static final Map<Integer, Map<Long, ChatInfo>> chatsOfClients = new ConcurrentHashMap<>();

    /**
     * Chat with the account that opened it last. More than one account can have the same chat.
     */
    private static final Map<Long, Integer> openedBy = new ConcurrentHashMap<>();

    @Override
    public void onRequest(TdlibRequest request) {
        if (request.function instanceof TdApi.OpenChat open) openedBy.put(open.chatId, request.clientId);
    }

    @Override
    public boolean onUpdate(int clientId, TdApi.Object update) {
        if (update instanceof TdApi.UpdateNewChat newChat) {
            TdApi.Chat chat = newChat.chat;
            if (ChatIds.isGroupOrChannel(chat.id)) {
                boolean isChannel = chat.type instanceof TdApi.ChatTypeSupergroup supergroup && supergroup.isChannel;
                getChats(clientId).put(chat.id, new ChatInfo(chat.id, isChannel, chat.title));
            }
        } else if (update instanceof TdApi.UpdateChatTitle newTitle) {
            ChatInfo chat = getChats(clientId).get(newTitle.chatId);
            if (chat != null) chat.title = newTitle.title;
        }
        return true;
    }

    private static Map<Long, ChatInfo> getChats(int clientId) {
        // Not computeIfAbsent(), which Android versions before 7.0 do not have.
        Map<Long, ChatInfo> chats = chatsOfClients.get(clientId);
        if (chats == null) {
            // Only the TDLib thread adds chats.
            chats = new ConcurrentHashMap<>();
            chatsOfClients.put(clientId, chats);
        }
        return chats;
    }

    /**
     * @return The chat, or null if it's not a group or channel, or the app did not load it yet.
     */
    @Nullable
    public static ChatInfo get(int clientId, long chatId) {
        Map<Long, ChatInfo> chats = chatsOfClients.get(clientId);
        return chats == null ? null : chats.get(chatId);
    }

    public static boolean isChannel(int clientId, long chatId) {
        ChatInfo chat = get(clientId, chatId);
        return chat != null && chat.isChannel;
    }

    /**
     * @return The account that shows the chat, or null if the chat was never opened.
     */
    @Nullable
    public static Integer getClientOfOpenChat(long chatId) {
        return openedBy.get(chatId);
    }

    /**
     * @return The accounts that have the chat.
     */
    public static List<Integer> getClientsWithChat(long chatId) {
        List<Integer> clientIds = new ArrayList<>();
        for (Map.Entry<Integer, Map<Long, ChatInfo>> client : chatsOfClients.entrySet()) {
            if (client.getValue().containsKey(chatId)) clientIds.add(client.getKey());
        }
        return clientIds;
    }

    /**
     * @return The groups and channels of all accounts, without duplicates.
     */
    public static List<ChatInfo> getAll() {
        Map<Long, ChatInfo> all = new ConcurrentHashMap<>();
        for (Map<Long, ChatInfo> chats : chatsOfClients.values()) {
            all.putAll(chats);
        }
        return new ArrayList<>(all.values());
    }
}
