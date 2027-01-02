package app.lowmist.extension.telegramx.names;

import androidx.annotation.Nullable;

import org.drinkless.tdlib.TdApi;

import java.util.Map;

import app.lowmist.extension.telegramx.settings.SavedNames;
import app.lowmist.extension.telegramx.settings.Settings;
import app.lowmist.extension.telegramx.tdlib.ChatStore;
import app.lowmist.extension.telegramx.tdlib.ChatStore.ChatInfo;
import app.lowmist.extension.telegramx.tdlib.TdlibHook;

/**
 * The names that the user gave to channels and groups. They are only saved on this device.
 */
public final class CustomNames {

    private static final SavedNames names = new SavedNames(Settings.CUSTOM_NAMES);

    private CustomNames() {
    }

    @Nullable
    public static String get(long chatId) {
        return names.get(chatId);
    }

    static Map<Long, String> getAll() {
        return names.getAll();
    }

    /**
     * @param name The new name, or an empty string to use the original name again.
     */
    public static void set(long chatId, String name) {
        String trimmed = name.trim();
        if (trimmed.isEmpty()) {
            names.remove(chatId);
        } else {
            names.put(chatId, trimmed);
        }

        // The same as if the name was changed in Telegram, so everything that shows it is updated.
        for (int clientId : ChatStore.getClientsWithChat(chatId)) {
            ChatInfo chat = ChatStore.get(clientId, chatId);
            if (chat != null) {
                String title = trimmed.isEmpty() ? chat.title : trimmed;
                TdlibHook.injectUpdate(clientId, new TdApi.UpdateChatTitle(chatId, title));
            }
        }
    }
}
