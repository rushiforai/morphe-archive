package app.lowmist.extension.telegramx.hiding;

import androidx.annotation.Nullable;

import org.drinkless.tdlib.TdApi;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import app.lowmist.extension.telegramx.tdlib.ChatIds;
import app.morphe.extension.shared.Utils;

/**
 * Decides which messages are hidden. Only messages in groups and channels are, because somebody who opens the chat with
 * a hidden person wants to read it.
 */
final class MessageFilter {

    /**
     * The text of an album belongs to one of its messages, so the others are hidden by the id of the album.
     */
    private static final Set<Long> hiddenAlbums = Collections.newSetFromMap(
            Collections.synchronizedMap(Utils.createSizeRestrictedMap(1000)));

    private MessageFilter() {
    }

    static boolean isHidden(int clientId, @Nullable TdApi.Message message) {
        if (message == null || message.isOutgoing || !ChatIds.isGroupOrChannel(message.chatId)) return false;

        // The app opens the supergroup when it finds this message.
        if (message.content instanceof TdApi.MessageChatUpgradeTo) return false;

        long senderId = HiddenPeople.getId(message.senderId);
        // Posts of the channel itself, or of admins who do not show their name.
        if (senderId != message.chatId && HiddenPeople.isHidden(clientId, senderId)) return true;

        if (HiddenWords.isHidden(message.content)) {
            if (message.mediaAlbumId != 0) hiddenAlbums.add(message.mediaAlbumId);
            return true;
        }
        return message.mediaAlbumId != 0 && hiddenAlbums.contains(message.mediaAlbumId);
    }

    /**
     * Called after the words changed.
     */
    static void forgetAlbums() {
        hiddenAlbums.clear();
    }

    /**
     * @return The same array if nothing is hidden.
     */
    static TdApi.Message[] removeHidden(int clientId, TdApi.Message[] messages) {
        if (HiddenWords.hasWords()) {
            // The message with the text can be after others of the same album.
            for (TdApi.Message message : messages) isHidden(clientId, message);
        }

        List<TdApi.Message> visible = new ArrayList<>(messages.length);
        for (TdApi.Message message : messages) {
            if (!isHidden(clientId, message)) visible.add(message);
        }
        return visible.size() == messages.length ? messages : visible.toArray(new TdApi.Message[0]);
    }
}
