package app.lowmist.extension.telegramx.names;

import androidx.annotation.Nullable;

import org.drinkless.tdlib.TdApi;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import app.lowmist.extension.telegramx.tdlib.ChatStore;
import app.lowmist.extension.telegramx.tdlib.TdlibInterceptor;

/**
 * Shows the custom name of a channel or group everywhere, by changing the name before the app sees it.
 */
@SuppressWarnings("unused")
public final class CustomNamesPatch implements TdlibInterceptor {

    @Override
    public boolean onUpdate(int clientId, TdApi.Object update) {
        if (update instanceof TdApi.UpdateNewChat newChat) {
            rename(newChat.chat);
        } else if (update instanceof TdApi.UpdateChatTitle newTitle) {
            String name = CustomNames.get(newTitle.chatId);
            if (name != null) newTitle.title = name;
        }
        return true;
    }

    @Override
    public void onResult(int clientId, TdApi.Function<?> request, TdApi.Object result) {
        if (result instanceof TdApi.Chat chat) {
            rename(chat);
        } else if (result instanceof TdApi.Chats chats && request instanceof TdApi.SearchChats search) {
            addMatchingChats(clientId, search.query, chats);
        }
    }

    private static void rename(TdApi.Chat chat) {
        String name = CustomNames.get(chat.id);
        if (name != null) chat.title = name;
    }

    /**
     * TDLib searches the original names, so add the chats that are found by their custom name.
     */
    private static void addMatchingChats(int clientId, @Nullable String query, TdApi.Chats chats) {
        if (query == null || query.trim().isEmpty()) return;

        String text = query.trim().toLowerCase(Locale.ROOT);
        Set<Long> chatIds = new LinkedHashSet<>();
        for (Map.Entry<Long, String> entry : CustomNames.getAll().entrySet()) {
            long chatId = entry.getKey();
            if (entry.getValue().toLowerCase(Locale.ROOT).contains(text)
                    // The name can be of a chat of another account.
                    && ChatStore.get(clientId, chatId) != null) {
                chatIds.add(chatId);
            }
        }
        if (chatIds.isEmpty()) return;

        for (long chatId : chats.chatIds) chatIds.add(chatId);

        long[] merged = new long[chatIds.size()];
        int index = 0;
        for (long chatId : chatIds) merged[index++] = chatId;

        chats.totalCount += merged.length - chats.chatIds.length;
        chats.chatIds = merged;
    }
}
