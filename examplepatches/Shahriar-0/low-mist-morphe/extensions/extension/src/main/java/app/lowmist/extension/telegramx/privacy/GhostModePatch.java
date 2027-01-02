package app.lowmist.extension.telegramx.privacy;

import org.drinkless.tdlib.TdApi;

import app.lowmist.extension.telegramx.settings.Settings;
import app.lowmist.extension.telegramx.tdlib.ChatStore;
import app.lowmist.extension.telegramx.tdlib.MessageStore;
import app.lowmist.extension.telegramx.tdlib.MessageStore.StoredMessage;
import app.lowmist.extension.telegramx.tdlib.TdlibInterceptor;
import app.lowmist.extension.telegramx.tdlib.TdlibRequest;

/**
 * Does not tell others what the user is doing.
 */
public final class GhostModePatch implements TdlibInterceptor {

    @Override
    public void onRequest(TdlibRequest request) {
        TdApi.Function<?> function = request.function;

        if (function instanceof TdApi.SendChatAction) {
            if (Settings.HIDE_TYPING.get()) request.answer(new TdApi.Ok());
        } else if (function instanceof TdApi.ViewMessages view) {
            if (view.source instanceof TdApi.MessageSourceScreenshot) {
                if (Settings.HIDE_SCREENSHOT_NOTICE.get()) request.answer(new TdApi.Ok());
            } else if (Settings.HIDE_READ_RECEIPTS.get() && isReadReceipt(request.clientId, view)) {
                request.answer(new TdApi.Ok());
            }
        } else if (function instanceof TdApi.OpenMessageContent open) {
            if (Settings.HIDE_READ_RECEIPTS.get() && canOpenSecretly(request.clientId, open)) {
                request.answer(new TdApi.Ok());
            }
        } else if (function instanceof TdApi.GetLinkPreview) {
            // The app takes this as a link without a preview.
            if (Settings.HIDE_LINK_LOOKUPS.get()) request.answer(new TdApi.Error(404, "Not Found"));
        } else if (function instanceof TdApi.SetOption option) {
            if ("online".equals(option.name) && Settings.STAY_OFFLINE.get()) {
                option.value = new TdApi.OptionValueBoolean(false);
            }
        }
    }

    /**
     * @return If others could see that the user read the messages.
     */
    private static boolean isReadReceipt(int clientId, TdApi.ViewMessages view) {
        // Nobody can see who read a post of a channel.
        if (ChatStore.isChannel(clientId, view.chatId)) return false;

        // Only these mark messages as read because they are on the screen. Marking a chat as read in the
        // chat list still works, and is how the user can send a read receipt after all.
        return view.source instanceof TdApi.MessageSourceChatHistory
                || view.source instanceof TdApi.MessageSourceMessageThreadHistory
                || view.source instanceof TdApi.MessageSourceForumTopicHistory
                || view.source instanceof TdApi.MessageSourceDirectMessagesChatTopicHistory;
    }

    /**
     * Others can see that a voice message was played.
     */
    private static boolean canOpenSecretly(int clientId, TdApi.OpenMessageContent open) {
        StoredMessage stored = MessageStore.get(clientId, open.chatId, open.messageId);
        // Media that can be viewed once must be opened normally, or it could be viewed again and again.
        return stored != null && stored.message.selfDestructType == null;
    }
}
