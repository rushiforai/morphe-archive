package app.lowmist.extension.telegramx.restrictions;

import androidx.annotation.Nullable;

import org.drinkless.tdlib.TdApi;

import app.lowmist.extension.telegramx.settings.Settings;
import app.lowmist.extension.telegramx.tdlib.ChatIds;
import app.lowmist.extension.telegramx.tdlib.MessageStore;
import app.lowmist.extension.telegramx.tdlib.MessageStore.StoredMessage;
import app.lowmist.extension.telegramx.tdlib.TdlibInterceptor;
import app.lowmist.extension.telegramx.tdlib.TdlibRequest;

/**
 * Allows saving, copying, forwarding and taking screenshots in groups and channels that restrict it.
 * <p>
 * The restriction is a flag that Telegram adds to chats and messages, and the app then hides its buttons and blocks
 * screenshots. Telegram also rejects forwarding such messages, see {@link RestrictedForwarder}.
 * <p>
 * Chats with a single person, secret chats, disappearing messages and paid media are never changed. The screenshot
 * protection of these and of the passcode screen stays as it is.
 */
public final class RestrictedContentPatch implements TdlibInterceptor {

    @Override
    public boolean onUpdate(int clientId, TdApi.Object update) {
        if (!Settings.UNLOCK_RESTRICTED_CONTENT.get()) return true;

        if (update instanceof TdApi.UpdateNewChat newChat) {
            unlock(newChat.chat);
        } else if (update instanceof TdApi.UpdateChatHasProtectedContent changed) {
            if (ChatIds.isGroupOrChannel(changed.chatId)) changed.hasProtectedContent = false;
        }
        MessageStore.forEachMessage(update, RestrictedContentPatch::unlock);
        return true;
    }

    @Override
    public void onResult(int clientId, TdApi.Function<?> request, TdApi.Object result) {
        if (!Settings.UNLOCK_RESTRICTED_CONTENT.get()) return;

        if (result instanceof TdApi.MessageProperties properties) {
            if (request instanceof TdApi.GetMessageProperties function) {
                unlock(properties, MessageStore.get(clientId, function.chatId, function.messageId));
            }
            return;
        }

        if (result instanceof TdApi.Chat chat) unlock(chat);
        MessageStore.forEachMessage(result, RestrictedContentPatch::unlock);
    }

    @Override
    public void onRequest(TdlibRequest request) {
        if (request.function instanceof TdApi.ForwardMessages forward
                // The app asks if it could forward the messages, and not to do it.
                && !(forward.options != null && forward.options.onlyPreview)
                && Settings.UNLOCK_RESTRICTED_CONTENT.get()
                && hasUnlockedMessage(request.clientId, forward)) {
            // The new messages are sent later, and then appear like any other message.
            request.answer(new TdApi.Messages(0, new TdApi.Message[0]));
            RestrictedForwarder.forward(request.clientId, forward);
        }
    }

    private static boolean hasUnlockedMessage(int clientId, TdApi.ForwardMessages forward) {
        for (long messageId : forward.messageIds) {
            StoredMessage stored = MessageStore.get(clientId, forward.fromChatId, messageId);
            if (stored != null && stored.isRestricted && canUnlock(stored.message)) return true;
        }
        return false;
    }

    private static void unlock(TdApi.Chat chat) {
        if (ChatIds.isGroupOrChannel(chat.id)) chat.hasProtectedContent = false;
    }

    private static void unlock(TdApi.Message message) {
        if (!message.canBeSaved && canUnlock(message)) message.canBeSaved = true;
    }

    private static void unlock(TdApi.MessageProperties properties, @Nullable StoredMessage stored) {
        if (stored == null || !stored.isRestricted || !canUnlock(stored.message)) return;

        properties.canBeSaved = true;
        if (MessageCopier.canCopy(stored.content)) {
            properties.canBeCopied = true;
            properties.canBeForwarded = true;
        }
    }

    static boolean canUnlock(TdApi.Message message) {
        return ChatIds.isGroupOrChannel(message.chatId)
                && message.selfDestructType == null
                && !(message.content instanceof TdApi.MessagePaidMedia);
    }
}
