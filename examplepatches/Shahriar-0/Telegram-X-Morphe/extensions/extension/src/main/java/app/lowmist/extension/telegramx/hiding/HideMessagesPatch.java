package app.lowmist.extension.telegramx.hiding;

import androidx.annotation.Nullable;

import org.drinkless.tdlib.TdApi;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import app.lowmist.extension.telegramx.settings.Settings;
import app.lowmist.extension.telegramx.tdlib.ChatIds;
import app.lowmist.extension.telegramx.tdlib.ChatStore;
import app.lowmist.extension.telegramx.tdlib.MessageStore;
import app.lowmist.extension.telegramx.tdlib.TdlibHook;
import app.lowmist.extension.telegramx.tdlib.TdlibInterceptor;
import app.morphe.extension.shared.ResourceUtils;

/**
 * Hides people, and messages with certain words, by removing them before the app sees them.
 * <p>
 * {@link MessageFilter} has what is hidden. Everything here runs on the TDLib thread, except {@link #refresh}.
 */
public final class HideMessagesPatch implements TdlibInterceptor {

    /**
     * How many messages are searched for one that the chat list can show.
     */
    private static final int PREVIEW_SEARCH_LIMIT = 50;

    /**
     * What is known of an account.
     */
    private static final class Account {
        final int clientId;
        final Map<Long, ChatState> chats = new HashMap<>();
        /**
         * Only the ones that are hidden. There are few of them, but the unread badges change all the time.
         */
        private final Map<Long, ChatState> hiddenChats = new HashMap<>();
        final UnreadCounts unreadCounts = new UnreadCounts();
        final HiddenNotifications notifications;

        Account(int clientId) {
            this.clientId = clientId;
            this.notifications = new HiddenNotifications(clientId);
        }

        void setHidden(ChatState chat, boolean isHidden) {
            chat.isHidden = isHidden;
            if (isHidden) {
                hiddenChats.put(chat.id, chat);
            } else {
                hiddenChats.remove(chat.id);
            }
        }

        void refreshUnreadCounts() {
            unreadCounts.refresh(clientId, hiddenChats.values());
        }
    }

    /**
     * Only changed by the TDLib thread, but {@link #refresh} reads the keys.
     */
    private static final Map<Integer, Account> accounts = new ConcurrentHashMap<>();

    @Nullable
    private TdApi.Function<?> nextRequest;

    private static Account getAccount(int clientId) {
        Account account = accounts.get(clientId);
        if (account == null) {
            account = new Account(clientId);
            accounts.put(clientId, account);
        }
        return account;
    }

    // region Updates

    @Override
    public boolean onUpdate(int clientId, TdApi.Object update) {
        Account account = getAccount(clientId);

        if (update instanceof TdApi.UpdateNewMessage newMessage) {
            return onNewMessage(account, newMessage.message);
        } else if (update instanceof TdApi.UpdateChatAction action) {
            return action.chatId == HiddenPeople.getId(action.senderId)
                    || !HiddenPeople.isHidden(clientId, action.senderId);
        } else if (update instanceof TdApi.UpdateNewChat newChat) {
            onNewChat(account, newChat.chat);
        } else if (update instanceof TdApi.UpdateChatLastMessage changed) {
            ChatState chat = account.chats.get(changed.chatId);
            if (chat != null) {
                chat.setLastMessage(changed.lastMessage);
                chat.setPositions(changed.positions);
                changed.lastMessage = getShownMessage(account, chat);
                if (chat.isHidden) changed.positions = chat.getShownPositions();
                markHiddenAsRead(account, chat);
            }
        } else if (update instanceof TdApi.UpdateChatPosition changed) {
            ChatState chat = account.chats.get(changed.chatId);
            if (chat != null) {
                chat.setPosition(changed.position);
                if (chat.isHidden) {
                    // The original is kept for when the chat is shown again.
                    changed.position = new TdApi.ChatPosition(changed.position.list, 0, false, null);
                    account.refreshUnreadCounts();
                }
            }
        } else if (update instanceof TdApi.UpdateChatDraftMessage changed) {
            ChatState chat = account.chats.get(changed.chatId);
            if (chat != null) {
                chat.setPositions(changed.positions);
                if (chat.isHidden) changed.positions = chat.getShownPositions();
            }
        } else if (update instanceof TdApi.UpdateChatReadInbox read) {
            ChatState chat = account.chats.get(read.chatId);
            if (chat != null) {
                chat.lastReadMessageId = read.lastReadInboxMessageId;
                chat.unreadCount = read.unreadCount;
                if (chat.isHidden) account.refreshUnreadCounts();
                markHiddenAsRead(account, chat);
            }
        } else if (update instanceof TdApi.UpdateDeleteMessages deleted) {
            if (deleted.isPermanent) onMessagesDeleted(account, deleted);
        } else if (update instanceof TdApi.UpdateUnreadMessageCount count) {
            account.unreadCounts.onUpdate(count, account.hiddenChats.values());
        } else if (update instanceof TdApi.UpdateUnreadChatCount count) {
            account.unreadCounts.onUpdate(count, account.hiddenChats.values());
        } else if (update instanceof TdApi.UpdateChatIsMarkedAsUnread marked) {
            ChatState chat = account.chats.get(marked.chatId);
            if (chat != null) {
                chat.isMarkedAsUnread = marked.isMarkedAsUnread;
                if (chat.isHidden) account.refreshUnreadCounts();
            }
        } else if (update instanceof TdApi.UpdateChatNotificationSettings changed) {
            ChatState chat = account.chats.get(changed.chatId);
            if (chat != null) {
                chat.notificationSettings = changed.notificationSettings;
                if (chat.isHidden) account.refreshUnreadCounts();
            }
        } else if (update instanceof TdApi.UpdateScopeNotificationSettings changed) {
            if (changed.scope instanceof TdApi.NotificationSettingsScopePrivateChats) {
                account.unreadCounts.arePrivateChatsMuted = changed.notificationSettings.muteFor > 0;
                account.refreshUnreadCounts();
            }
        } else if (update instanceof TdApi.UpdateChatBlockList changed) {
            ChatState chat = account.chats.get(changed.chatId);
            long senderId = chat != null && chat.userId != 0 ? chat.userId : changed.chatId;
            onBlocked(account, senderId, changed.blockList);
        } else if (update instanceof TdApi.UpdateOption option) {
            if ("my_id".equals(option.name)) BlockedPeople.restore(clientId);
        } else if (update instanceof TdApi.UpdateAuthorizationState changed) {
            if (changed.authorizationState instanceof TdApi.AuthorizationStateReady) {
                BlockedPeople.load(clientId, () -> refresh(account));
            } else if (changed.authorizationState instanceof TdApi.AuthorizationStateClosed) {
                // Another user can log in with the same client id.
                accounts.remove(clientId);
                BlockedPeople.clear(clientId);
            }
        }
        return account.notifications.onUpdate(update);
    }

    private static void onNewChat(Account account, TdApi.Chat chat) {
        ChatState state = new ChatState(chat);
        account.chats.put(chat.id, state);

        long senderId = state.userId != 0 ? state.userId : chat.id;
        // Before the app is given anything of the chat, so there is nothing to refresh.
        BlockedPeople.set(account.clientId, senderId, chat.blockList instanceof TdApi.BlockListMain);

        account.setHidden(state, state.userId != 0 && HiddenPeople.isHidden(account.clientId, state.userId));
        if (state.isHidden) chat.positions = state.getShownPositions();
        chat.lastMessage = getShownMessage(account, state);
    }

    private static boolean onNewMessage(Account account, TdApi.Message message) {
        boolean isHidden = MessageFilter.isHidden(account.clientId, message);

        ChatState chat = account.chats.get(message.chatId);
        if (chat != null && message.id > chat.newestMessageId) {
            if ((isHidden || message.isOutgoing) && chat.newestMessageId != 0) {
                chat.addSkipped(chat.newestMessageId, message.id, isHidden);
            }
            chat.newestMessageId = message.id;
            if (isHidden) markHiddenAsRead(account, chat);
        }
        return !isHidden;
    }

    private static void onMessagesDeleted(Account account, TdApi.UpdateDeleteMessages deleted) {
        ChatState chat = account.chats.get(deleted.chatId);
        if (chat == null || chat.lastVisibleMessage == null) return;

        for (long messageId : deleted.messageIds) {
            if (messageId != chat.lastVisibleMessage.id) continue;

            chat.lastVisibleMessage = null;
            chat.searchedBeforeMessageId = 0;
            // Otherwise Telegram sends the new last message by itself.
            if (chat.lastMessage != null && chat.lastMessage.id != messageId) refreshLastMessage(account, chat);
            return;
        }
    }

    // endregion

    // region Results

    @Override
    public void onResult(int clientId, TdApi.Function<?> request, TdApi.Object result) {
        nextRequest = null;
        Account account = getAccount(clientId);

        if (result instanceof TdApi.Messages messages) {
            HistoryPage page = HistoryPage.of(request);
            if (page == null || messages.messages == null) return;

            TdApi.Message[] all = messages.messages;
            messages.messages = MessageFilter.removeHidden(clientId, all);

            ChatState chat = account.chats.get(page.chatId);
            if (chat != null && request instanceof TdApi.GetChatHistory) onHistoryLoaded(account, chat, page, all);

            if (messages.messages.length != all.length) {
                long next = page.getNextMessageId(all, messages.messages);
                if (next != 0) nextRequest = HistoryPage.continueFrom(request, next);
            }
        } else if (result instanceof TdApi.FoundChatMessages found) {
            // Who searches for the messages of a hidden person wants to see them.
            if (!(request instanceof TdApi.SearchChatMessages search) || search.senderId != null) return;

            TdApi.Message[] all = found.messages;
            found.messages = MessageFilter.removeHidden(clientId, all);
            if (all.length > 0 && found.messages.length == 0 && search.offset == 0 && found.nextFromMessageId != 0) {
                nextRequest = new TdApi.SearchChatMessages(
                        search.chatId, search.topicId, search.query, null, found.nextFromMessageId, 0, search.limit,
                        search.filter
                );
            }
        } else if (result instanceof TdApi.FoundMessages found) {
            TdApi.Message[] all = found.messages;
            found.messages = MessageFilter.removeHidden(clientId, all);
            if (all.length > 0 && found.messages.length == 0 && request instanceof TdApi.SearchMessages search
                    && found.nextOffset != null && !found.nextOffset.isEmpty()) {
                nextRequest = new TdApi.SearchMessages(
                        search.chatList, search.query, found.nextOffset, search.limit, search.filter,
                        search.chatTypeFilter, search.minDate, search.maxDate
                );
            }
        } else if (result instanceof TdApi.Ok) {
            if (request instanceof TdApi.OpenChat open) {
                ChatState chat = account.chats.get(open.chatId);
                if (chat != null) {
                    chat.isOpen = true;
                    markHiddenAsRead(account, chat);
                }
            } else if (request instanceof TdApi.CloseChat close) {
                ChatState chat = account.chats.get(close.chatId);
                if (chat != null) chat.isOpen = false;
            } else if (request instanceof TdApi.SetMessageSenderBlockList block) {
                // There is no update if there is no chat with the person.
                onBlocked(account, HiddenPeople.getId(block.senderId), block.blockList);
            }
        }
    }

    @Nullable
    @Override
    public TdApi.Function<?> getNextRequest(int clientId, TdApi.Function<?> request, TdApi.Object result) {
        TdApi.Function<?> next = nextRequest;
        nextRequest = null;
        return next;
    }

    /**
     * Learns which messages follow each other.
     */
    private static void onHistoryLoaded(Account account, ChatState chat, HistoryPage page, TdApi.Message[] messages) {
        TdApi.Message newer = null;
        if (page.offset == 0 && messages.length > 0) {
            // Continuing behind a page where everything was hidden.
            MessageStore.StoredMessage stored = MessageStore.get(account.clientId, chat.id, page.fromMessageId);
            if (stored != null) newer = stored.message;
        }

        for (TdApi.Message message : messages) {
            if (message != null && newer != null && message.id < newer.id) {
                boolean isHidden = MessageFilter.isHidden(account.clientId, newer);
                if (isHidden || newer.isOutgoing) chat.addSkipped(message.id, newer.id, isHidden);
            }
            newer = message;
        }
        markHiddenAsRead(account, chat);
    }

    // endregion

    /**
     * The app marks a message as read when it is on the screen, which a hidden message never is. Without this a chat
     * stays unread forever if the newest message is hidden.
     */
    private static void markHiddenAsRead(Account account, ChatState chat) {
        if (!chat.isOpen || !ChatIds.isGroupOrChannel(chat.id)) return;
        if (Settings.HIDE_READ_RECEIPTS.get() && !ChatStore.isChannel(account.clientId, chat.id)) return;

        long messageId = chat.getHiddenUnreadMessageId();
        if (messageId == 0) return;

        // Before the answer arrives, so it's not requested twice.
        chat.lastReadMessageId = messageId;
        TdlibHook.request(
                account.clientId,
                new TdApi.ViewMessages(chat.id, new long[]{messageId}, new TdApi.MessageSourceChatHistory(), true),
                result -> {
                }
        );
    }

    /**
     * @return The message for the chat list. Instead of a hidden message it's the newest one that is not hidden.
     */
    @Nullable
    private static TdApi.Message getShownMessage(Account account, ChatState chat) {
        TdApi.Message last = chat.lastMessage;
        if (!MessageFilter.isHidden(account.clientId, last)) {
            chat.lastVisibleMessage = last;
        } else if (chat.lastVisibleMessage == null
                || chat.lastVisibleMessage.id > last.id
                || MessageFilter.isHidden(account.clientId, chat.lastVisibleMessage)) {
            chat.lastVisibleMessage = null;
            findLastVisibleMessage(account, chat, last);
        }

        chat.isPlaceholderShown = last != null && chat.lastVisibleMessage == null;
        chat.shownMessage = chat.isPlaceholderShown ? createPlaceholder(last) : chat.lastVisibleMessage;
        return chat.shownMessage;
    }

    /**
     * Looks for an older message on the device. This does not use the network.
     */
    private static void findLastVisibleMessage(Account account, ChatState chat, TdApi.Message last) {
        if (chat.searchedBeforeMessageId == last.id) return;
        chat.searchedBeforeMessageId = last.id;

        TdlibHook.request(
                account.clientId,
                new TdApi.GetChatHistory(chat.id, last.id, 0, PREVIEW_SEARCH_LIMIT, true),
                result -> {
                    if (!(result instanceof TdApi.Messages messages) || messages.messages == null) return;
                    // Something newer arrived while this was searched.
                    if (chat.lastMessage != last || chat.lastVisibleMessage != null) return;

                    for (TdApi.Message message : messages.messages) {
                        if (message == null || message.id >= last.id
                                || MessageFilter.isHidden(account.clientId, message)) continue;
                        chat.lastVisibleMessage = message;
                        refreshLastMessage(account, chat);
                        return;
                    }
                }
        );
    }

    /**
     * Shown if no other message is known. Without a message the app would think that the chat is empty.
     */
    private static TdApi.Message createPlaceholder(TdApi.Message hidden) {
        TdApi.Message message = new TdApi.Message();
        message.id = hidden.id;
        message.chatId = hidden.chatId;
        message.senderId = new TdApi.MessageSenderChat(hidden.chatId);
        message.isChannelPost = hidden.isChannelPost;
        message.date = hidden.date;
        message.topicId = hidden.topicId;
        message.unreadReactions = new TdApi.UnreadReaction[0];
        message.senderTag = "";
        message.authorSignature = "";
        message.summaryLanguageCode = "";
        message.content = new TdApi.MessageText(
                new TdApi.FormattedText(ResourceUtils.getString("lowmist_hidden_message"), new TdApi.TextEntity[0]),
                null, null
        );
        return message;
    }

    private static void refreshLastMessage(Account account, ChatState chat) {
        TdApi.Message before = chat.shownMessage;
        boolean wasPlaceholder = chat.isPlaceholderShown;
        TdApi.Message shown = getShownMessage(account, chat);
        // A placeholder is a new object each time, but looks the same.
        if (shown == before || wasPlaceholder && chat.isPlaceholderShown && shown.id == before.id) return;

        TdlibHook.injectUpdate(
                account.clientId, new TdApi.UpdateChatLastMessage(chat.id, shown, chat.getShownPositions()));
    }

    // region Changes of who is hidden

    private static void onBlocked(Account account, long senderId, @Nullable TdApi.BlockList blockList) {
        if (BlockedPeople.set(account.clientId, senderId, blockList instanceof TdApi.BlockListMain)) {
            refresh(account);
        }
    }

    /**
     * Applies a change of who or what is hidden to everything that the app already shows. Can be called by any thread.
     */
    static void refresh() {
        for (int clientId : accounts.keySet()) {
            TdlibHook.post(clientId, () -> refresh(getAccount(clientId)));
        }
    }

    private static void refresh(Account account) {
        MessageFilter.forgetAlbums();

        for (ChatState chat : new ArrayList<>(account.chats.values())) {
            refreshPositions(account, chat);
            chat.searchedBeforeMessageId = 0;
            chat.forgetSkipped();
            refreshLastMessage(account, chat);
        }
        account.refreshUnreadCounts();
        removeHiddenMessages(account);
    }

    private static void refreshPositions(Account account, ChatState chat) {
        boolean isHidden = chat.userId != 0 && HiddenPeople.isHidden(account.clientId, chat.userId);
        if (chat.isHidden == isHidden) return;

        account.setHidden(chat, isHidden);
        for (TdApi.ChatPosition position : chat.positions.values()) {
            TdlibHook.injectUpdate(account.clientId, new TdApi.UpdateChatPosition(
                    chat.id, isHidden ? new TdApi.ChatPosition(position.list, 0, false, null) : position));
        }
    }

    /**
     * Removes messages from the chat that is open, as if they were deleted. There is no opposite of this, so messages
     * that are not hidden anymore only appear when the chat is opened again.
     */
    private static void removeHiddenMessages(Account account) {
        Map<Long, List<Long>> hiddenOfChats = new HashMap<>();
        for (TdApi.Message message : MessageStore.getAll(account.clientId)) {
            if (!MessageFilter.isHidden(account.clientId, message)) continue;

            List<Long> hidden = hiddenOfChats.get(message.chatId);
            if (hidden == null) {
                hidden = new ArrayList<>();
                hiddenOfChats.put(message.chatId, hidden);
            }
            hidden.add(message.id);
        }
        for (Map.Entry<Long, List<Long>> entry : hiddenOfChats.entrySet()) {
            TdlibHook.injectUpdate(account.clientId, new TdApi.UpdateDeleteMessages(
                    entry.getKey(), toArray(entry.getValue()), true, false));
        }
    }

    private static long[] toArray(Collection<Long> values) {
        long[] array = new long[values.size()];
        int index = 0;
        for (long value : values) array[index++] = value;
        return array;
    }

    // endregion
}
