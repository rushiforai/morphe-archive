package app.lowmist.extension.telegramx.messages;

import androidx.annotation.Nullable;

import org.drinkless.tdlib.TdApi;

import app.lowmist.extension.telegramx.settings.Settings;
import app.lowmist.extension.telegramx.tdlib.TdlibInterceptor;
import app.lowmist.extension.telegramx.tdlib.UserStore;

/**
 * Some groups let you write as one of your channels. The app shows a button for it if Telegram sends who you write as.
 * This is only removed if it's you, so the button is still there if your messages are sent as a channel.
 */
public final class HideSendAsPatch implements TdlibInterceptor {

    @Override
    public boolean onUpdate(int clientId, TdApi.Object update) {
        if (!Settings.HIDE_SEND_AS.get()) return true;

        if (update instanceof TdApi.UpdateNewChat newChat) {
            newChat.chat.messageSenderId = removeOwn(clientId, newChat.chat.messageSenderId);
        } else if (update instanceof TdApi.UpdateChatMessageSender changed) {
            changed.messageSenderId = removeOwn(clientId, changed.messageSenderId);
        }
        return true;
    }

    @Nullable
    private static TdApi.MessageSender removeOwn(int clientId, @Nullable TdApi.MessageSender sender) {
        return sender instanceof TdApi.MessageSenderUser user && user.userId == UserStore.getOwnId(clientId)
                ? null
                : sender;
    }
}
