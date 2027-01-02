package app.lowmist.extension.telegramx.messages;

import org.drinkless.tdlib.TdApi;

import java.util.ArrayList;
import java.util.List;

import app.lowmist.extension.telegramx.settings.Settings;
import app.lowmist.extension.telegramx.tdlib.MessageStore;
import app.lowmist.extension.telegramx.tdlib.MessageStore.StoredMessage;
import app.lowmist.extension.telegramx.tdlib.TdlibInterceptor;

/**
 * Shows text and media that the sender marked as a spoiler.
 * <p>
 * Messages of the user are not changed, because editing one would then remove the spoiler for everybody.
 */
public final class RevealSpoilersPatch implements TdlibInterceptor {

    @Override
    public boolean onUpdate(int clientId, TdApi.Object update) {
        if (!Settings.REVEAL_SPOILERS.get()) return true;

        if (update instanceof TdApi.UpdateMessageContent changed) {
            StoredMessage stored = MessageStore.get(clientId, changed.chatId, changed.messageId);
            if (stored != null && !stored.message.isOutgoing) reveal(changed.newContent);
        } else {
            MessageStore.forEachMessage(update, RevealSpoilersPatch::reveal);
        }
        return true;
    }

    @Override
    public void onResult(int clientId, TdApi.Function<?> request, TdApi.Object result) {
        if (Settings.REVEAL_SPOILERS.get()) {
            MessageStore.forEachMessage(result, RevealSpoilersPatch::reveal);
        }
    }

    private static void reveal(TdApi.Message message) {
        if (!message.isOutgoing) reveal(message.content);
    }

    static void reveal(TdApi.MessageContent content) {
        if (content instanceof TdApi.MessageText message) {
            reveal(message.text);
        } else if (content instanceof TdApi.MessagePhoto message) {
            message.hasSpoiler = false;
            reveal(message.caption);
        } else if (content instanceof TdApi.MessageVideo message) {
            message.hasSpoiler = false;
            reveal(message.caption);
        } else if (content instanceof TdApi.MessageAnimation message) {
            message.hasSpoiler = false;
            reveal(message.caption);
        } else if (content instanceof TdApi.MessageAudio message) {
            reveal(message.caption);
        } else if (content instanceof TdApi.MessageDocument message) {
            reveal(message.caption);
        } else if (content instanceof TdApi.MessageVoiceNote message) {
            reveal(message.caption);
        }
    }

    private static void reveal(TdApi.FormattedText text) {
        // Most messages have none, and this is called for every message.
        if (!hasSpoiler(text)) return;

        List<TdApi.TextEntity> remaining = new ArrayList<>(text.entities.length);
        for (TdApi.TextEntity entity : text.entities) {
            if (!(entity.type instanceof TdApi.TextEntityTypeSpoiler)) remaining.add(entity);
        }
        text.entities = remaining.toArray(new TdApi.TextEntity[0]);
    }

    private static boolean hasSpoiler(TdApi.FormattedText text) {
        for (TdApi.TextEntity entity : text.entities) {
            if (entity.type instanceof TdApi.TextEntityTypeSpoiler) return true;
        }
        return false;
    }
}
