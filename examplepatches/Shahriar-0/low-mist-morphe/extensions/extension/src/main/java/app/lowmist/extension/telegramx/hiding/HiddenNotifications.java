package app.lowmist.extension.telegramx.hiding;

import org.drinkless.tdlib.TdApi;

import app.lowmist.extension.telegramx.tdlib.ChatIds;
import app.lowmist.extension.telegramx.tdlib.NotificationFilter;

/**
 * Removes the notifications of hidden people and messages.
 */
final class HiddenNotifications extends NotificationFilter {

    private final int clientId;

    HiddenNotifications(int clientId) {
        this.clientId = clientId;
    }

    @Override
    protected boolean isHidden(
            long chatId, TdApi.NotificationGroupType groupType, TdApi.NotificationType notification) {
        if (notification instanceof TdApi.NotificationTypeNewMessage newMessage) {
            TdApi.Message message = newMessage.message;
            return MessageFilter.isHidden(clientId, message)
                    // The chat with a hidden person is not in the chat list.
                    || !message.isOutgoing && !ChatIds.isGroupOrChannel(chatId)
                    && HiddenPeople.isHidden(clientId, message.senderId);
        }
        // The message is not loaded yet.
        return notification instanceof TdApi.NotificationTypeNewPushMessage push
                && !push.isOutgoing && HiddenPeople.isHidden(clientId, push.senderId);
    }
}
