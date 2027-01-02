package app.lowmist.extension.telegramx.messages;

import androidx.annotation.Nullable;

import org.drinkless.tdlib.TdApi;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

import app.lowmist.extension.telegramx.settings.Settings;
import app.lowmist.extension.telegramx.tdlib.MessageStore;
import app.lowmist.extension.telegramx.tdlib.MessageStore.StoredMessage;
import app.lowmist.extension.telegramx.tdlib.TdlibHook;
import app.lowmist.extension.telegramx.tdlib.TdlibInterceptor;
import app.lowmist.extension.telegramx.tdlib.TdlibRequest;
import app.morphe.extension.shared.Utils;

/**
 * Keeps messages in an open chat after somebody else deletes them, and marks them as deleted.
 * <p>
 * Only the app keeps them. TDLib does delete the message, so it is gone once the app loads the chat again.
 */
public final class KeepDeletedMessagesPatch implements TdlibInterceptor {

    static final String DELETED_MARK = "🗑 ";

    /**
     * Messages on the server have ids that are a multiple of this. Others are not sent yet, or are scheduled.
     */
    private static final long SERVER_MESSAGE_ID_FACTOR = 1L << 20;

    /**
     * How long after the user clears or leaves a chat its messages are not kept.
     */
    private static final long CLEARED_CHAT_MILLISECONDS = 60_000;

    private static final int MAXIMUM_DELETED_BY_USER = 1000;

    private final Set<String> deletedByUser = Collections.newSetFromMap(
            Collections.synchronizedMap(Utils.createSizeRestrictedMap(MAXIMUM_DELETED_BY_USER)));
    private final Map<String, Long> clearedChats = Collections.synchronizedMap(Utils.createSizeRestrictedMap(100));

    @Override
    public void onRequest(TdlibRequest request) {
        int clientId = request.clientId;
        if (request.function instanceof TdApi.DeleteMessages delete) {
            for (long messageId : delete.messageIds) {
                deletedByUser.add(messageKey(clientId, delete.chatId, messageId));
            }
        } else if (request.function instanceof TdApi.DeleteChatHistory delete) {
            onChatCleared(clientId, delete.chatId);
        } else if (request.function instanceof TdApi.DeleteChat delete) {
            onChatCleared(clientId, delete.chatId);
        } else if (request.function instanceof TdApi.DeleteChatMessagesBySender delete) {
            onChatCleared(clientId, delete.chatId);
        } else if (request.function instanceof TdApi.DeleteChatMessagesByDate delete) {
            onChatCleared(clientId, delete.chatId);
        } else if (request.function instanceof TdApi.LeaveChat leave) {
            onChatCleared(clientId, leave.chatId);
        }
    }

    @Override
    public boolean onUpdate(int clientId, TdApi.Object update) {
        if (!(update instanceof TdApi.UpdateDeleteMessages deleted) || !Settings.KEEP_DELETED_MESSAGES.get()) {
            return true;
        }
        // Not permanent means that the message is only removed from memory.
        if (!deleted.isPermanent || deleted.fromCache || wasCleared(clientId, deleted.chatId)) return true;

        long[] remaining = new long[deleted.messageIds.length];
        int count = 0;
        for (long messageId : deleted.messageIds) {
            StoredMessage stored = MessageStore.get(clientId, deleted.chatId, messageId);
            if (stored != null && canKeep(stored.message)
                    && !deletedByUser.remove(messageKey(clientId, deleted.chatId, messageId))) {
                TdApi.MessageContent marked = markAsDeleted(stored.content);
                if (marked != null) {
                    TdlibHook.injectUpdate(clientId, new TdApi.UpdateMessageContent(deleted.chatId, messageId, marked));
                    continue;
                }
            }
            remaining[count++] = messageId;
        }

        deleted.messageIds = Arrays.copyOf(remaining, count);
        return count > 0;
    }

    private static boolean canKeep(TdApi.Message message) {
        return !message.isOutgoing
                && message.id % SERVER_MESSAGE_ID_FACTOR == 0
                && message.schedulingState == null
                // The sender and the user both know that these are deleted after some time.
                && message.selfDestructType == null
                && message.autoDeleteIn == 0;
    }

    private void onChatCleared(int clientId, long chatId) {
        clearedChats.put(chatKey(clientId, chatId), System.currentTimeMillis());
    }

    private boolean wasCleared(int clientId, long chatId) {
        Long time = clearedChats.get(chatKey(clientId, chatId));
        return time != null && System.currentTimeMillis() - time < CLEARED_CHAT_MILLISECONDS;
    }

    private static String chatKey(int clientId, long chatId) {
        return clientId + ":" + chatId;
    }

    private static String messageKey(int clientId, long chatId, long messageId) {
        return chatKey(clientId, chatId) + ":" + messageId;
    }

    /**
     * @return A copy of the content with a mark, or null if there is no text to add it to. Without a mark nobody could
     * know that the message was deleted, so these messages are not kept.
     */
    @Nullable
    static TdApi.MessageContent markAsDeleted(TdApi.MessageContent content) {
        if (content instanceof TdApi.MessageText text) {
            return new TdApi.MessageText(mark(text.text), text.linkPreview, text.linkPreviewOptions);
        }
        if (content instanceof TdApi.MessagePhoto message) {
            return new TdApi.MessagePhoto(
                    message.photo, message.video, mark(message.caption), message.showCaptionAboveMedia,
                    message.hasSpoiler, message.isSecret
            );
        }
        if (content instanceof TdApi.MessageVideo message) {
            return new TdApi.MessageVideo(
                    message.video, message.alternativeVideos, message.storyboards, message.cover, message.startTimestamp,
                    mark(message.caption), message.showCaptionAboveMedia, message.hasSpoiler, message.isSecret
            );
        }
        if (content instanceof TdApi.MessageAnimation message) {
            return new TdApi.MessageAnimation(
                    message.animation, mark(message.caption), message.showCaptionAboveMedia, message.hasSpoiler,
                    message.isSecret
            );
        }
        if (content instanceof TdApi.MessageAudio message) {
            return new TdApi.MessageAudio(message.audio, mark(message.caption));
        }
        if (content instanceof TdApi.MessageDocument message) {
            return new TdApi.MessageDocument(message.document, mark(message.caption));
        }
        if (content instanceof TdApi.MessageVoiceNote message) {
            return new TdApi.MessageVoiceNote(message.voiceNote, mark(message.caption), message.isListened);
        }
        return null;
    }

    private static TdApi.FormattedText mark(TdApi.FormattedText text) {
        TdApi.TextEntity[] entities = new TdApi.TextEntity[text.entities.length];
        for (int i = 0; i < entities.length; i++) {
            TdApi.TextEntity entity = text.entities[i];
            entities[i] = new TdApi.TextEntity(entity.offset + DELETED_MARK.length(), entity.length, entity.type);
        }
        return new TdApi.FormattedText(DELETED_MARK + text.text, entities);
    }
}
