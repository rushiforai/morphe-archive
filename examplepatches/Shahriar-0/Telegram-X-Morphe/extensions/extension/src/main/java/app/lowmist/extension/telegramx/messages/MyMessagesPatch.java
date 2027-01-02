package app.lowmist.extension.telegramx.messages;

import android.app.Activity;

import androidx.annotation.Nullable;

import org.drinkless.tdlib.TdApi;

import app.lowmist.extension.telegramx.menu.MenuItem;
import app.lowmist.extension.telegramx.tdlib.ChatIds;
import app.lowmist.extension.telegramx.tdlib.ChatStore;
import app.lowmist.extension.telegramx.tdlib.UserStore;
import app.morphe.extension.shared.ResourceUtils;

/**
 * The app can show only the messages of one person, but only from the menu of one of their messages. This opens the
 * same for the user from the menu of the group.
 */
@SuppressWarnings("unused")
public final class MyMessagesPatch implements MenuItem {

    @Override
    public String getIdName() {
        return "lowmist_my_messages";
    }

    @Nullable
    @Override
    public String getTitle(long chatId) {
        return getOwnId(chatId) == 0 ? null : ResourceUtils.getString("lowmist_my_messages");
    }

    @Override
    public void onPressed(Activity activity, Object screen, long chatId) {
        showMessagesOf(screen, new TdApi.MessageSenderUser(getOwnId(chatId)));
    }

    /**
     * @return The id of the user in this group, or 0 if it's no group.
     */
    static long getOwnId(long chatId) {
        Integer clientId = ChatStore.getClientOfOpenChat(chatId);
        if (clientId == null || !ChatIds.isGroupOrChannel(chatId) || ChatStore.isChannel(clientId, chatId)) return 0;
        return UserStore.getOwnId(clientId);
    }

    /**
     * @param screen The object of the app for the open chat.
     */
    private static void showMessagesOf(Object screen, TdApi.MessageSender sender) {
        // Modified during patching.
    }
}
