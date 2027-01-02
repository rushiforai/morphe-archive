package app.lowmist.extension.telegramx.hiding;

import androidx.annotation.Nullable;

import org.drinkless.tdlib.TdApi;

/**
 * A request for a part of the messages of a chat. Messages are sorted from new to old.
 */
final class HistoryPage {
    final long chatId;
    final long fromMessageId;
    final int offset;
    final int limit;

    HistoryPage(long chatId, long fromMessageId, int offset, int limit) {
        this.chatId = chatId;
        this.fromMessageId = fromMessageId;
        this.offset = offset;
        this.limit = limit;
    }

    @Nullable
    static HistoryPage of(TdApi.Function<?> request) {
        if (request instanceof TdApi.GetChatHistory history) {
            return new HistoryPage(history.chatId, history.fromMessageId, history.offset, history.limit);
        }
        if (request instanceof TdApi.GetMessageThreadHistory history) {
            return new HistoryPage(history.chatId, history.fromMessageId, history.offset, history.limit);
        }
        if (request instanceof TdApi.GetForumTopicHistory history) {
            return new HistoryPage(history.chatId, history.fromMessageId, history.offset, history.limit);
        }
        return null;
    }

    /**
     * The app continues from the last message it got, and stops if it gets no other. So when everything that is new in
     * a page is hidden, continue behind it.
     *
     * @param all     All messages of the page.
     * @param visible The ones that are not hidden.
     * @return The message to continue from, or 0 if the app can use the page or there is nothing left.
     */
    long getNextMessageId(TdApi.Message[] all, TdApi.Message[] visible) {
        // The app asks for the message it has and the ones after it.
        boolean isNewer = offset < 0 && limit + offset <= 1;

        for (TdApi.Message message : visible) {
            if (message == null) continue;
            if (isNewer ? message.id > fromMessageId : offset < 0 || message.id != fromMessageId) return 0;
        }

        long next = fromMessageId;
        for (TdApi.Message message : all) {
            if (message == null) continue;
            if (isNewer ? message.id > next : next == 0 || message.id < next) next = message.id;
        }
        return next == fromMessageId ? 0 : next;
    }

    static TdApi.Function<?> continueFrom(TdApi.Function<?> request, long messageId) {
        if (request instanceof TdApi.GetChatHistory history) {
            return new TdApi.GetChatHistory(
                    history.chatId, messageId, history.offset, history.limit, history.onlyLocal);
        }
        if (request instanceof TdApi.GetMessageThreadHistory history) {
            return new TdApi.GetMessageThreadHistory(
                    history.chatId, history.messageId, messageId, history.offset, history.limit);
        }
        if (request instanceof TdApi.GetForumTopicHistory history) {
            return new TdApi.GetForumTopicHistory(
                    history.chatId, history.forumTopicId, messageId, history.offset, history.limit);
        }
        throw new IllegalArgumentException(request.getClass().getName());
    }
}
