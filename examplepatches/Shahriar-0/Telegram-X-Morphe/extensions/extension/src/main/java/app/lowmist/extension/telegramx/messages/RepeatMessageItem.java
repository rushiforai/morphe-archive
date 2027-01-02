package app.lowmist.extension.telegramx.messages;

import android.app.Activity;

import androidx.annotation.Nullable;

import org.drinkless.tdlib.TdApi;

import app.lowmist.extension.telegramx.menu.MessageMenuItem;
import app.lowmist.extension.telegramx.tdlib.ChatIds;
import app.lowmist.extension.telegramx.tdlib.ChatStore;
import app.lowmist.extension.telegramx.tdlib.MessageStore.StoredMessage;
import app.lowmist.extension.telegramx.tdlib.TdlibHook;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.Utils;

/**
 * Sends a copy of a message to the same chat. Telegram does the copying, so files are not uploaded again.
 */
@SuppressWarnings("unused")
public final class RepeatMessageItem implements MessageMenuItem {

    @Override
    public String getIdName() {
        return "lowmist_repeat_message";
    }

    @Override
    public String getIconName() {
        return "baseline_repeat_24";
    }

    @Nullable
    @Override
    public String getTitle(int clientId, StoredMessage message) {
        return canRepeat(clientId, message) ? ResourceUtils.getString("lowmist_repeat_message") : null;
    }

    static boolean canRepeat(int clientId, StoredMessage stored) {
        TdApi.Message message = stored.message;
        return !stored.isRestricted
                // Not sent yet, or not at all.
                && message.sendingState == null
                && message.schedulingState == null
                && message.selfDestructType == null
                // Telegram cannot copy messages of secret chats, and few people can write in a channel.
                && !ChatIds.isSecret(message.chatId)
                && !ChatStore.isChannel(clientId, message.chatId)
                && canCopy(stored.content);
    }

    private static boolean canCopy(TdApi.MessageContent content) {
        return content instanceof TdApi.MessageText
                || content instanceof TdApi.MessageAnimatedEmoji
                || content instanceof TdApi.MessagePhoto
                || content instanceof TdApi.MessageVideo
                || content instanceof TdApi.MessageAnimation
                || content instanceof TdApi.MessageSticker
                || content instanceof TdApi.MessageAudio
                || content instanceof TdApi.MessageDocument
                || content instanceof TdApi.MessageVoiceNote
                || content instanceof TdApi.MessageVideoNote
                || content instanceof TdApi.MessageLocation
                || content instanceof TdApi.MessageVenue
                || content instanceof TdApi.MessageContact;
    }

    @Override
    public void onPressed(Activity activity, int clientId, StoredMessage stored) {
        TdApi.Message message = stored.message;
        TdApi.ForwardMessages request = new TdApi.ForwardMessages(
                message.chatId, message.topicId, message.chatId, new long[]{message.id}, null, true, false
        );
        TdlibHook.request(clientId, request, result -> {
            // For example if only admins can send messages.
            if (result instanceof TdApi.Error error) {
                Utils.showToastLong(ResourceUtils.getString("lowmist_repeat_failed") + "\n" + error.message);
            }
        });
    }
}
