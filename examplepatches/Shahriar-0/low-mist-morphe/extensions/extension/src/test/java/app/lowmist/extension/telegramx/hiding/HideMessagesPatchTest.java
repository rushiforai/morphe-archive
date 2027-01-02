package app.lowmist.extension.telegramx.hiding;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.drinkless.tdlib.Client;
import org.drinkless.tdlib.TdApi;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import app.lowmist.extension.telegramx.TestContext;
import app.lowmist.extension.telegramx.settings.Settings;
import app.lowmist.extension.telegramx.tdlib.TdlibHook;
import app.lowmist.extension.telegramx.tdlib.TdlibInterceptor;

/**
 * Sends updates and results through {@link TdlibHook}, and checks what the app gets.
 */
public class HideMessagesPatchTest {

    private static final long GROUP = -1001234567890L;
    private static final long VISIBLE = 10;
    private static final long HIDDEN = 20;
    private static final long BLOCKED = 30;
    private static final long BOT = 40;
    private static final long ME = 50;

    private static final AtomicInteger lastClient = new AtomicInteger(100);

    /**
     * Each test is another account.
     */
    private final int client = lastClient.incrementAndGet();
    private long lastRequest = 1;

    /**
     * What the app got for updates.
     */
    private final List<TdApi.Object> updates = new ArrayList<>();
    private TdApi.Object result;

    @Before
    public void setUp() throws Exception {
        TestContext.install();
        Client.reset();
        Settings.HIDDEN_WORDS.resetToDefault();
        HiddenWords.set("");
        for (long id : HiddenPeople.list.getAll().keySet()) HiddenPeople.list.remove(id);
        HiddenPeople.list.put(HIDDEN, "Hidden");

        Field field = TdlibHook.class.getDeclaredField("interceptors");
        field.setAccessible(true);
        TdlibInterceptor[] interceptors = (TdlibInterceptor[]) field.get(null);
        // The last one is the message store.
        TdlibInterceptor store = interceptors[interceptors.length - 1];
        TdlibInterceptor patch = new HideMessagesPatch();
        interceptors[0] = new TdlibInterceptor() {
            @Override
            public boolean onUpdate(int clientId, TdApi.Object update) {
                store.onUpdate(clientId, update);
                return patch.onUpdate(clientId, update);
            }

            @Override
            public void onResult(int clientId, TdApi.Function<?> request, TdApi.Object result) {
                store.onResult(clientId, request, result);
                patch.onResult(clientId, request, result);
            }

            @Override
            public TdApi.Function<?> getNextRequest(int clientId, TdApi.Function<?> request, TdApi.Object result) {
                return patch.getNextRequest(clientId, request, result);
            }
        };

        TdApi.User bot = new TdApi.User();
        bot.id = BOT;
        bot.firstName = "Bot";
        bot.lastName = "";
        bot.type = new TdApi.UserTypeBot();
        update(new TdApi.UpdateUser(bot));
        update(new TdApi.UpdateOption("my_id", new TdApi.OptionValueInteger(ME)));
        updates.clear();
    }

    private void receiveAll() {
        int[] clients = new int[10];
        long[] ids = new long[10];
        TdApi.Object[] events = new TdApi.Object[10];
        int count;
        while ((count = TdlibHook.receive(clients, ids, events, 0)) > 0) {
            for (int i = 0; i < count; i++) {
                if (clients[i] != client) continue;
                if (ids[i] == 0) updates.add(events[i]);
                if (ids[i] == lastRequest) result = events[i];
            }
        }
    }

    private void update(TdApi.Object update) {
        Client.events.add(new Client.Event(client, 0, update));
        receiveAll();
    }

    private TdApi.Object request(TdApi.Function<?> request) {
        result = null;
        TdlibHook.send(client, ++lastRequest, request);
        receiveAll();
        assertNotNull(result);
        return result;
    }

    private <T> List<T> take(Class<T> updateClass) {
        List<T> found = new ArrayList<>();
        for (TdApi.Object update : updates) {
            if (updateClass.isInstance(update)) found.add(updateClass.cast(update));
        }
        updates.clear();
        return found;
    }

    private static TdApi.Message message(long chatId, long id, long senderId, String text) {
        TdApi.Message message = new TdApi.Message();
        message.chatId = chatId;
        message.id = id;
        message.senderId = new TdApi.MessageSenderUser(senderId);
        message.isOutgoing = senderId == ME;
        message.content = new TdApi.MessageText(
                new TdApi.FormattedText(text, new TdApi.TextEntity[0]), null, null);
        return message;
    }

    private static TdApi.Message message(long id, long senderId) {
        return message(GROUP, id, senderId, "Text");
    }

    private static TdApi.ChatPosition position(long order) {
        return new TdApi.ChatPosition(new TdApi.ChatListMain(), order, false, null);
    }

    private static TdApi.Chat chat(long id, TdApi.Message lastMessage) {
        TdApi.Chat chat = new TdApi.Chat();
        chat.id = id;
        chat.title = "Chat";
        chat.type = id > 0 ? new TdApi.ChatTypePrivate(id) : new TdApi.ChatTypeSupergroup(1234567890L, false);
        chat.lastMessage = lastMessage;
        chat.positions = new TdApi.ChatPosition[]{position(5)};
        return chat;
    }

    /**
     * A chat with these messages on the server, from new to old.
     */
    private static void answerHistory(TdApi.Message... messages) {
        Client.answers = function -> {
            if (!(function instanceof TdApi.GetChatHistory history)) return new TdApi.Ok();

            long from = history.fromMessageId == 0 ? Long.MAX_VALUE : history.fromMessageId;
            int start = 0;
            while (start < messages.length && messages[start].id >= from) start++;
            int first = Math.max(0, start + history.offset);
            int end = Math.min(messages.length, start + history.offset + history.limit);
            return new TdApi.Messages(messages.length, Arrays.copyOfRange(messages, first, Math.max(first, end)));
        };
    }

    private long[] load(long fromMessageId, int offset, int limit) {
        TdApi.Messages messages = (TdApi.Messages) request(
                new TdApi.GetChatHistory(GROUP, fromMessageId, offset, limit, false));
        return Arrays.stream(messages.messages).mapToLong(message -> message.id).toArray();
    }

    @Test
    public void newMessagesOfHiddenPeopleAreRemovedInGroupsOnly() {
        update(new TdApi.UpdateNewMessage(message(1, HIDDEN)));
        assertTrue(take(TdApi.UpdateNewMessage.class).isEmpty());

        update(new TdApi.UpdateNewMessage(message(2, VISIBLE)));
        update(new TdApi.UpdateNewMessage(message(HIDDEN, 3, HIDDEN, "Text")));
        assertEquals(2, take(TdApi.UpdateNewMessage.class).size());
    }

    @Test
    public void blockedPeopleAreHiddenButNotBots() {
        request(new TdApi.SetMessageSenderBlockList(new TdApi.MessageSenderUser(BLOCKED), new TdApi.BlockListMain()));
        request(new TdApi.SetMessageSenderBlockList(new TdApi.MessageSenderUser(BOT), new TdApi.BlockListMain()));
        update(new TdApi.UpdateNewMessage(message(1, BLOCKED)));
        assertTrue(take(TdApi.UpdateNewMessage.class).isEmpty());
        update(new TdApi.UpdateNewMessage(message(2, BOT)));
        assertEquals(1, take(TdApi.UpdateNewMessage.class).size());

        request(new TdApi.SetMessageSenderBlockList(new TdApi.MessageSenderUser(BLOCKED), null));
        update(new TdApi.UpdateNewMessage(message(3, BLOCKED)));
        assertEquals(1, take(TdApi.UpdateNewMessage.class).size());
    }

    @Test
    public void allPagesOfBlockedPeopleAreLoaded() {
        Client.answers = function -> {
            if (!(function instanceof TdApi.GetBlockedMessageSenders blocked)) return new TdApi.Ok();
            long id = blocked.offset == 0 ? 31 : BLOCKED;
            return blocked.offset > 1
                    ? new TdApi.MessageSenders(2, new TdApi.MessageSender[0])
                    : new TdApi.MessageSenders(2, new TdApi.MessageSender[]{new TdApi.MessageSenderUser(id)});
        };
        update(new TdApi.UpdateAuthorizationState(new TdApi.AuthorizationStateReady()));

        assertTrue(HiddenPeople.isHidden(client, 31));
        assertTrue(HiddenPeople.isHidden(client, BLOCKED));
        assertFalse(HiddenPeople.isHidden(client, VISIBLE));
    }

    @Test
    public void historySkipsPagesThatAreCompletelyHidden() {
        answerHistory(
                message(9, VISIBLE), message(8, HIDDEN), message(7, HIDDEN), message(6, HIDDEN), message(5, HIDDEN),
                message(4, VISIBLE), message(3, HIDDEN), message(2, HIDDEN)
        );
        update(new TdApi.UpdateNewChat(chat(GROUP, message(9, VISIBLE))));

        assertArrayEquals(new long[]{9}, load(0, 0, 2));
        assertArrayEquals(new long[]{4}, load(9, 0, 2));
        // Only hidden ones are left, so this is the start of the chat.
        assertArrayEquals(new long[0], load(4, 0, 2));
        // The same in the other direction, where the app also gets the message it starts from.
        assertArrayEquals(new long[]{9}, load(4, -2, 3));
        assertArrayEquals(new long[]{9}, load(9, -2, 3));
    }

    @Test
    public void searchForAHiddenPersonStillFindsThem() {
        Client.answers = function -> new TdApi.FoundChatMessages(
                1, new TdApi.Message[]{message(1, HIDDEN)}, 0);
        TdApi.SearchChatMessages search = new TdApi.SearchChatMessages();
        search.chatId = GROUP;
        assertEquals(0, ((TdApi.FoundChatMessages) request(search)).messages.length);

        search.senderId = new TdApi.MessageSenderUser(HIDDEN);
        assertEquals(1, ((TdApi.FoundChatMessages) request(search)).messages.length);
    }

    @Test
    public void chatListShowsTheLastVisibleMessage() {
        TdApi.Message visible = message(1, VISIBLE);
        update(new TdApi.UpdateNewChat(chat(GROUP, visible)));
        take(TdApi.Object.class);

        update(new TdApi.UpdateChatLastMessage(
                GROUP, message(2, HIDDEN), new TdApi.ChatPosition[]{position(6)}));
        List<TdApi.UpdateChatLastMessage> changes = take(TdApi.UpdateChatLastMessage.class);
        assertEquals(1, changes.size());
        assertSame(visible, changes.get(0).lastMessage);
        assertEquals(6, changes.get(0).positions[0].order);
    }

    @Test
    public void lastVisibleMessageIsFoundAfterTheAppStarts() {
        TdApi.Message visible = message(1, VISIBLE);
        answerHistory(message(3, HIDDEN), message(2, HIDDEN), visible);
        update(new TdApi.UpdateNewChat(chat(GROUP, message(3, HIDDEN))));

        // A placeholder, until the answer arrives.
        TdApi.Message shown = ((TdApi.UpdateNewChat) updates.get(0)).chat.lastMessage;
        assertFalse(HiddenPeople.isHidden(client, shown.senderId));

        List<TdApi.UpdateChatLastMessage> changes = take(TdApi.UpdateChatLastMessage.class);
        assertEquals(1, changes.size());
        assertSame(visible, changes.get(0).lastMessage);
    }

    @Test
    public void hidingAndShowingAPersonUpdatesTheApp() {
        TdApi.Message last = message(5, VISIBLE);
        update(new TdApi.UpdateNewChat(chat(GROUP, last)));
        update(new TdApi.UpdateNewChat(chat(VISIBLE, null)));
        update(new TdApi.UpdateUnreadChatCount(new TdApi.ChatListMain(), 2, 0, 0, 0, 0));
        take(TdApi.Object.class);

        HiddenPeople.setHidden(VISIBLE, true);
        receiveAll();
        List<TdApi.Object> changes = take(TdApi.Object.class);
        TdApi.UpdateChatPosition removed = (TdApi.UpdateChatPosition) find(changes, TdApi.UpdateChatPosition.class);
        assertEquals(VISIBLE, removed.chatId);
        assertEquals(0, removed.position.order);
        TdApi.UpdateDeleteMessages deleted = (TdApi.UpdateDeleteMessages) find(changes, TdApi.UpdateDeleteMessages.class);
        assertArrayEquals(new long[]{5}, deleted.messageIds);
        TdApi.UpdateChatLastMessage preview = (TdApi.UpdateChatLastMessage) find(changes, TdApi.UpdateChatLastMessage.class);
        assertEquals(5, preview.lastMessage.id);
        assertFalse(HiddenPeople.isHidden(client, preview.lastMessage.senderId));
        assertEquals(1, ((TdApi.UpdateUnreadChatCount) find(changes, TdApi.UpdateUnreadChatCount.class)).totalCount);

        HiddenPeople.setHidden(VISIBLE, false);
        receiveAll();
        changes = take(TdApi.Object.class);
        assertEquals(5, ((TdApi.UpdateChatPosition) find(changes, TdApi.UpdateChatPosition.class)).position.order);
        assertSame(last, ((TdApi.UpdateChatLastMessage) find(changes, TdApi.UpdateChatLastMessage.class)).lastMessage);
        assertEquals(2, ((TdApi.UpdateUnreadChatCount) find(changes, TdApi.UpdateUnreadChatCount.class)).totalCount);
    }

    private static TdApi.Object find(List<TdApi.Object> changes, Class<?> updateClass) {
        for (TdApi.Object change : changes) {
            if (updateClass.isInstance(change)) return change;
        }
        throw new AssertionError("No " + updateClass.getSimpleName());
    }

    @Test
    public void hiddenChatStaysHiddenAndIsNotCounted() {
        TdApi.Chat chat = chat(HIDDEN, null);
        chat.unreadCount = 3;
        update(new TdApi.UpdateNewChat(chat));
        assertEquals(0, chat.positions.length);

        TdApi.UpdateUnreadMessageCount count = new TdApi.UpdateUnreadMessageCount(new TdApi.ChatListMain(), 10, 10);
        update(count);
        assertEquals(7, count.unreadCount);

        TdApi.UpdateChatPosition moved = new TdApi.UpdateChatPosition(HIDDEN, position(9));
        update(moved);
        assertEquals(0, moved.position.order);

        take(TdApi.Object.class);
        update(new TdApi.UpdateChatReadInbox(HIDDEN, 1, 4));
        assertEquals(6, take(TdApi.UpdateUnreadMessageCount.class).get(0).unreadCount);
    }

    private static long getReadMessage() {
        long messageId = 0;
        for (TdApi.Function<?> function : Client.sent) {
            if (function instanceof TdApi.ViewMessages view) messageId = view.messageIds[0];
        }
        return messageId;
    }

    @Test
    public void hiddenMessagesAreMarkedAsReadOnceEverythingBeforeIs() {
        TdApi.Chat chat = chat(GROUP, message(1, VISIBLE));
        chat.lastReadInboxMessageId = 1;
        update(new TdApi.UpdateNewChat(chat));
        update(new TdApi.UpdateNewMessage(message(2, HIDDEN)));
        // Not while the chat is closed, as others could see it.
        assertEquals(0, getReadMessage());

        request(new TdApi.OpenChat(GROUP));
        assertEquals(2, getReadMessage());

        update(new TdApi.UpdateNewMessage(message(3, VISIBLE)));
        update(new TdApi.UpdateNewMessage(message(4, HIDDEN)));
        assertEquals(2, getReadMessage());
        update(new TdApi.UpdateChatReadInbox(GROUP, 3, 1));
        assertEquals(4, getReadMessage());
    }

    @Test
    public void onlyHiddenMessagesAreMarkedAsRead() {
        answerHistory(message(4, HIDDEN), message(3, ME), message(2, HIDDEN), message(1, VISIBLE));
        TdApi.Chat chat = chat(GROUP, message(1, VISIBLE));
        chat.lastReadInboxMessageId = 1;
        update(new TdApi.UpdateNewChat(chat));
        request(new TdApi.OpenChat(GROUP));
        update(new TdApi.UpdateNewMessage(message(2, ME)));
        assertEquals(0, getReadMessage());

        load(0, 0, 10);
        assertEquals(4, getReadMessage());
    }

    @Test
    public void hiddenMessagesAreNotReadIfReceiptsAreHidden() {
        Settings.HIDE_READ_RECEIPTS.save(true);
        try {
            TdApi.Chat chat = chat(GROUP, message(1, VISIBLE));
            chat.lastReadInboxMessageId = 1;
            update(new TdApi.UpdateNewChat(chat));
            request(new TdApi.OpenChat(GROUP));
            update(new TdApi.UpdateNewMessage(message(2, HIDDEN)));
            assertEquals(0, getReadMessage());
        } finally {
            Settings.HIDE_READ_RECEIPTS.resetToDefault();
        }
    }

    @Test
    public void wordsHideTheWholeAlbum() {
        HiddenWords.set("spam");
        receiveAll();
        TdApi.Message text = message(GROUP, 3, VISIBLE, "Some spam");
        TdApi.Message photo = message(4, VISIBLE);
        text.mediaAlbumId = photo.mediaAlbumId = 77;
        answerHistory(message(5, VISIBLE), photo, text, message(GROUP, 2, ME, "My spam"));

        assertArrayEquals(new long[]{5, 2}, load(0, 0, 10));
    }

    private static TdApi.Notification notification(int id, TdApi.Message message) {
        return new TdApi.Notification(id, 0, false, new TdApi.NotificationTypeNewMessage(message, true));
    }

    @Test
    public void notificationsOfHiddenPeopleAreRemoved() {
        update(new TdApi.UpdateNotificationGroup(1, null, GROUP, GROUP, 0, 1, new TdApi.Notification[]{
                notification(1, message(1, HIDDEN))}, new int[0]));
        assertTrue(take(TdApi.UpdateNotificationGroup.class).isEmpty());

        update(new TdApi.UpdateNotificationGroup(1, null, GROUP, GROUP, 0, 2, new TdApi.Notification[]{
                notification(2, message(2, VISIBLE))}, new int[0]));
        TdApi.UpdateNotificationGroup group = take(TdApi.UpdateNotificationGroup.class).get(0);
        assertEquals(1, group.totalCount);
        assertEquals(1, group.addedNotifications.length);

        // The private chat is hidden too.
        update(new TdApi.UpdateNotificationGroup(2, null, HIDDEN, HIDDEN, 0, 1, new TdApi.Notification[]{
                notification(3, message(HIDDEN, 1, HIDDEN, "Text"))}, new int[0]));
        assertTrue(take(TdApi.UpdateNotificationGroup.class).isEmpty());

        update(new TdApi.UpdateNotificationGroup(1, null, GROUP, GROUP, 0, 0, new TdApi.Notification[0], new int[]{1, 2}));
        assertArrayEquals(new int[]{2}, take(TdApi.UpdateNotificationGroup.class).get(0).removedNotificationIds);
    }

    @Test
    public void emptyChatHasNoPlaceholder() {
        TdApi.Chat chat = chat(GROUP, null);
        update(new TdApi.UpdateNewChat(chat));
        assertNull(chat.lastMessage);
    }
}
